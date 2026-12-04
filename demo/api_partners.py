"""Servidor local de prueba: devuelve los ejemplos del PDF en GET /partners."""
import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

# Datos ficticios del mockup; no se consulta ni se publica información real.
CLUBES = [
    ("Club Deportivo Txori", "Calle Ejemplo 12", "Donostia", "943 000 001", "info@cdtxori.example"),
    ("Ikastola Zurriola", "Zurriola Pasealekua 5", "Donostia", "943 000 002", "ikastola@zurriola.example"),
    ("Hondarribia Futbol Taldea", "", "Hondarribia", "943 000 003", ""),
    ("Club Atletismo Bidasoa", "", "Irun", "943 000 004", ""),
    ("Colegio San Ignacio", "", "Donostia", "943 000 005", ""),
]
PARTNERS = []
for i, (nombre, calle, municipio, telefono, email) in enumerate(CLUBES, 1):
    PARTNERS.append({
        "id": i, "nombre": nombre,
        "direccion": f"{calle}, {municipio}" if calle else municipio,
        "municipio": municipio, "telefono": telefono, "email": email,
        "comercial": "Marko (nº 3)", "nuevo": i == 2,
        "fecha_alta": "2026-12-04" if i == 2 else "",
        "pedidos": [
            {"numero": "1001", "fecha": "2026-12-02", "estado": "Pendiente", "importe_centimos": 47375},
            {"numero": "0987", "fecha": "2026-11-18", "estado": "Enviado", "importe_centimos": 125000},
        ] if i == 1 else [],
    })


class Api(BaseHTTPRequestHandler):
    def do_GET(self):
        # El móvil solo consume este recurso. Las altas y ediciones van a SQLite.
        if self.path.split("?", 1)[0] != "/partners":
            self.send_error(404)
            return
        respuesta = json.dumps(PARTNERS, ensure_ascii=False).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(respuesta)))
        self.end_headers()
        self.wfile.write(respuesta)


if __name__ == "__main__":
    # Se escucha en loopback: no se expone el servicio a la red local.
    with ThreadingHTTPServer(("127.0.0.1", 8765), Api) as servidor:
        print("API de prueba: http://127.0.0.1:8765/partners", flush=True)
        try:
            servidor.serve_forever()
        except KeyboardInterrupt:
            pass
