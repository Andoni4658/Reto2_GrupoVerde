package com.alumno.reto1_decasport;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

// Cliente HTTP del catálogo: GET /productos y GET /categorias.
// IMPORTANTE: llamarlo siempre desde un hilo de trabajo, nunca desde el hilo principal.
final class CatalogoApi {

    // base = URL del servidor; recurso = "productos" o "categorias";
    // clave = nombre de la lista si la respuesta viene envuelta ({"productos": [...]}).
    static JSONArray descargar(String base, String recurso, String clave) throws IOException, JSONException {
        if (base.trim().isEmpty()) throw new IOException("No hay URL de la API configurada");
        // Quitamos las barras finales de la base y añadimos el recurso
        URL url = new URL(base.replaceAll("/+$", "") + "/" + recurso);
        HttpURLConnection conexion = (HttpURLConnection) url.openConnection();
        conexion.setRequestMethod("GET");
        conexion.setConnectTimeout(3500);   // máximo 3,5 s para conectar
        conexion.setReadTimeout(5000);      // máximo 5 s esperando datos
        conexion.setInstanceFollowRedirects(false);
        conexion.setRequestProperty("Accept", "application/json");
        try {
            int codigo = conexion.getResponseCode();
            if (codigo != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + codigo);
            try (InputStream entrada = conexion.getInputStream();
                 ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
                // Leemos la respuesta por trozos de 4 KB y cortamos si es absurdamente grande
                byte[] buffer = new byte[4096];
                int leidos;
                while ((leidos = entrada.read(buffer)) != -1) {
                    if (salida.size() + leidos > 2_000_000) throw new IOException("Respuesta demasiado grande");
                    salida.write(buffer, 0, leidos);
                }
                // Aceptamos una lista directa [...] o un objeto con la lista dentro {"clave": [...]}
                Object respuesta = new JSONTokener(new String(salida.toByteArray(), StandardCharsets.UTF_8)).nextValue();
                if (respuesta instanceof JSONArray) return (JSONArray) respuesta;
                if (respuesta instanceof JSONObject) return ((JSONObject) respuesta).getJSONArray(clave);
                throw new JSONException("Se esperaba una lista de " + recurso);
            }
        } finally {
            conexion.disconnect(); // siempre cerramos la conexión
        }
    }

    private CatalogoApi() {}
}
