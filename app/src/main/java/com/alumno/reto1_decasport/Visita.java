package com.alumno.reto1_decasport;

// Una visita de la agenda: a qué partner, qué día, a qué hora, de qué tipo y con qué notas.
// Es una fila de la tabla visitas (con el nombre del partner ya buscado en la tabla partners).
final class Visita {
    // Valores que se guardan en la columna "tipo". Son fijos (no salen de strings.xml)
    // para que la base de datos no cambie aunque se traduzca la app.
    static final String FIDELIZADO = "Fidelizado"; // ya es partner y compra
    static final String POTENCIAL = "Potencial";   // todavía no compra: hay que captarlo

    final long id;               // id de la visita en SQLite
    final long idPartner;        // a qué partner se va (sirve para abrir su ficha)
    final String nombrePartner;  // Club Deportivo Txori
    final String fecha;          // 2026-12-02 (formato ISO, así se puede comparar y ordenar)
    final String hora;           // 10:00 (HH:mm, así ORDER BY hora sale en orden)
    final String tipo;           // FIDELIZADO o POTENCIAL
    final String notas;          // "Enseñar equipación nueva" (puede estar vacío)

    Visita(long id, long idPartner, String nombrePartner, String fecha, String hora,
           String tipo, String notas) {
        this.id = id;
        this.idPartner = idPartner;
        this.nombrePartner = nombrePartner;
        this.fecha = fecha;
        this.hora = hora;
        this.tipo = tipo;
        this.notas = notas;
    }
}
