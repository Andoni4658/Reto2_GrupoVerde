package com.alumno.reto1_decasport;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Locale;

// PANTALLA 13 (parte de datos): prepara los ficheros que se mandan a la delegación.
//
// Qué hace, en dos pasos:
//   1) leer(): pide a SQLite (PartnersDb) los pedidos de hoy del comercial y los partners
//      que ha dado de alta hoy. Se guarda todo en dos JSONArray.
//   2) escribir(): con esos datos crea DOS ficheros, en JSON o en CSV según elija el comercial:
//        pedidos_AAAA-MM-DD.json / .csv
//        partners_nuevos_AAAA-MM-DD.json / .csv
//
// Por qué una clase aparte y no todo en EnviarActivity: la Activity solo se ocupa de la
// pantalla (botones, textos, abrir el correo). Así, si mañana el formato cambia, solo se
// toca este fichero. Es "final" porque no hace falta heredar de ella.
//
// Dónde se guardan: en getExternalFilesDir("exportaciones"), la carpeta privada de la app.
// No hace falta pedir permisos de almacenamiento y otras apps no pueden leerla... salvo que
// nosotros les demos permiso con el FileProvider (lo hace EnviarActivity al abrir el correo).
final class Exportador {
    static final String CARPETA = "exportaciones"; // subcarpeta (la misma que en rutas_exportacion.xml)
    private static final Locale ES = new Locale("es", "ES"); // decimales con coma para el CSV

    final LocalDate fecha;        // día que se exporta (hoy)
    final String delegacion;      // "Gipuzkoa": va dentro de cada pedido
    private final JSONArray pedidos;  // pedidos de hoy, tal cual salen de SQLite
    private final JSONArray partners; // partners nuevos de hoy

    private Exportador(LocalDate fecha, String delegacion, JSONArray pedidos, JSONArray partners) {
        this.fecha = fecha;
        this.delegacion = delegacion;
        this.pedidos = pedidos;
        this.partners = partners;
    }

    // ---------- 1) LEER DE SQLITE ----------

    // OJO: hace consultas a SQLite, así que hay que llamarlo desde un hilo de fondo,
    // nunca desde el hilo principal (si no, la pantalla se congela mientras lee).
    // idComercial va en minúsculas ("marko"), que es como lo comparan las consultas.
    // El constructor es privado: la única forma de crear un Exportador es con este método.
    static Exportador leer(Context ctx, String idComercial, LocalDate fecha) throws JSONException {
        PartnersDb db = PartnersDb.obtener(ctx);
        return new Exportador(fecha, ctx.getString(R.string.res_delegacion),
                db.pedidosDelDia(idComercial, fecha), db.partnersNuevosDelDia(idComercial, fecha));
    }

    // ---------- Números para la pantalla (vista previa antes de enviar) ----------

    // Cuántos pedidos y cuántos partners nuevos hay. Si los dos son 0, no hay nada que
    // enviar y la pantalla desactiva el botón (así no se manda un correo vacío).
    int numPedidos() { return pedidos.length(); }
    int numPartners() { return partners.length(); }
    boolean hayDatos() { return numPedidos() + numPartners() > 0; }

    // Total de líneas de todos los pedidos (para el texto "2 pedidos · 3 líneas").
    // optJSONObject / optJSONArray devuelven null en vez de lanzar excepción si falta algo.
    int numLineas() {
        int total = 0;
        for (int i = 0; i < pedidos.length(); i++) {
            JSONObject p = pedidos.optJSONObject(i);
            JSONArray lineas = p == null ? null : p.optJSONArray("lineas");
            total += lineas == null ? 0 : lineas.length();
        }
        return total;
    }

    // Suma de todos los pedidos en céntimos. Se trabaja en céntimos (números enteros) para
    // no tener errores de redondeo de los decimales: 0,1 + 0,2 en double no da 0,3 exacto.
    long totalCentimos() {
        long total = 0;
        for (int i = 0; i < pedidos.length(); i++) {
            JSONObject p = pedidos.optJSONObject(i);
            if (p != null) total += p.optLong("totalCentimos");
        }
        return total;
    }

    // Nombres de los ficheros. La fecha va en formato ISO (2026-12-09) para que en la
    // delegación se ordenen solos por día. La extensión depende del formato elegido.
    String nombrePedidos(boolean json) { return "pedidos_" + fecha + (json ? ".json" : ".csv"); }
    String nombrePartners(boolean json) { return "partners_nuevos_" + fecha + (json ? ".json" : ".csv"); }

    // ---------- 2) ESCRIBIR LOS FICHEROS ----------

    // Crea los dos ficheros y los devuelve (pedidos primero, partners después).
    // También va en un hilo de fondo, porque escribir en disco puede tardar.
    // Si ya existían de antes (por ejemplo, se pulsa Enviar dos veces el mismo día),
    // se sobrescriben con los datos actualizados: siempre se manda lo último.
    File[] escribir(Context ctx, boolean json) throws IOException, JSONException {
        File carpeta = carpeta(ctx);
        File fPedidos = new File(carpeta, nombrePedidos(json));
        File fPartners = new File(carpeta, nombrePartners(json));
        guardar(fPedidos, json ? pedidosJson() : pedidosCsv());
        guardar(fPartners, json ? partnersJson() : partnersCsv());
        return new File[]{fPedidos, fPartners};
    }

    // Carpeta donde se guardan. getExternalFilesDir() es la carpeta privada de la app en el
    // almacenamiento del móvil; puede devolver null si no está disponible, y entonces se usa
    // la carpeta interna. Las DOS están declaradas en rutas_exportacion.xml (FileProvider).
    private static File carpeta(Context ctx) throws IOException {
        File base = ctx.getExternalFilesDir(CARPETA);
        if (base == null) base = new File(ctx.getFilesDir(), CARPETA);
        if (!base.exists() && !base.mkdirs()) throw new IOException("No se pudo crear " + base);
        return base;
    }

    // Escribe el texto en el fichero en UTF-8 (para que las tildes y la ñ se vean bien).
    // En los CSV se añade al principio el "BOM" (﻿): es una marca invisible que le
    // dice a Excel que el fichero es UTF-8; sin ella, Excel enseña "DelegaciÃ³n".
    // try-with-resources: el Writer se cierra solo al acabar, aunque haya un error.
    private static void guardar(File fichero, String contenido) throws IOException {
        try (Writer w = new OutputStreamWriter(new FileOutputStream(fichero, false), StandardCharsets.UTF_8)) {
            if (fichero.getName().endsWith(".csv")) w.write('﻿');
            w.write(contenido);
        }
    }

    // ---------- Formato JSON ----------

    // Fichero de pedidos en JSON. Estructura:
    //   { "tipo": "pedidos", "fecha": "...", "delegacion": "...", "pedidos": [ {...}, ... ] }
    // A cada pedido se le añade la delegación y los importes en euros (además de en céntimos),
    // para que en la sede se puedan leer sin hacer cuentas.
    private String pedidosJson() throws JSONException {
        JSONArray salida = new JSONArray();
        for (int i = 0; i < pedidos.length(); i++) {
            // Copia del pedido: así no se modifican los datos originales leídos de SQLite
            JSONObject origen = pedidos.getJSONObject(i);
            JSONObject pedido = new JSONObject(origen.toString());
            pedido.put("delegacion", delegacion);
            pedido.put("total", origen.getLong("totalCentimos") / 100.0);

            // A cada línea se le añade el precio unitario y el importe (precio x cantidad) en euros
            JSONArray lineas = pedido.getJSONArray("lineas");
            for (int j = 0; j < lineas.length(); j++) {
                JSONObject linea = lineas.getJSONObject(j);
                long precio = linea.getLong("precioCentimos");
                linea.put("precio", precio / 100.0);
                linea.put("importe", precio * linea.getInt("cantidad") / 100.0);
            }
            salida.put(pedido);
        }
        return envolver("pedidos", "pedidos", salida);
    }

    // Fichero de partners nuevos en JSON: misma idea, con la lista "partners".
    private String partnersJson() throws JSONException {
        return envolver("partners_nuevos", "partners", partners);
    }

    // Pone la cabecera común (tipo, fecha y delegación) alrededor de la lista.
    // toString(2) = JSON con sangría de 2 espacios: más fácil de leer si se abre a mano.
    private String envolver(String tipo, String clave, JSONArray lista) throws JSONException {
        JSONObject raiz = new JSONObject();
        raiz.put("tipo", tipo);
        raiz.put("fecha", fecha.toString());
        raiz.put("delegacion", delegacion);
        raiz.put(clave, lista);
        return raiz.toString(2);
    }

    // ---------- Formato CSV ----------

    // Fichero de pedidos en CSV: UNA FILA POR LÍNEA DE PEDIDO (no por pedido), porque un CSV
    // es una tabla plana y no puede tener listas dentro. Por eso los datos de la cabecera
    // (número, fecha, partner...) se repiten en cada línea del mismo pedido.
    // Separador ";" y decimales con coma: es lo que espera Excel en España.
    private String pedidosCsv() throws JSONException {
        StringBuilder sb = new StringBuilder();
        fila(sb, "numero", "fecha", "fecha_pago", "fecha_envio", "comercial", "delegacion",
                "id_partner", "partner", "codigo", "articulo", "cantidad", "precio", "importe",
                "total_pedido", "jugadores");
        for (int i = 0; i < pedidos.length(); i++) {
            JSONObject p = pedidos.getJSONObject(i);
            JSONArray lineas = p.getJSONArray("lineas");

            // Recorremos las líneas del pedido: cada una es una fila del CSV
            for (int j = 0; j < lineas.length(); j++) {
                JSONObject l = lineas.getJSONObject(j);
                int cantidad = l.getInt("cantidad");
                long precio = l.getLong("precioCentimos");

                // Las fechas de pago y envío van vacías (las pone la delegación).
                // Los jugadores van en una sola celda: "Aitor/M/7|Jon/L/9"
                fila(sb, p.getString("numero"), p.getString("fecha"), texto(p, "fechaPago"),
                        texto(p, "fechaEnvio"), p.getString("comercial"), delegacion,
                        String.valueOf(p.getLong("idPartner")), p.getString("partner"),
                        l.getString("codigo"), l.getString("nombre"), String.valueOf(cantidad),
                        euros(precio), euros(precio * cantidad), euros(p.getLong("totalCentimos")),
                        jugadores(l.getJSONArray("jugadores")));
            }
        }
        return sb.toString();
    }

    // Fichero de partners nuevos en CSV: una fila por partner.
    private String partnersCsv() throws JSONException {
        StringBuilder sb = new StringBuilder();
        fila(sb, "id", "nombre", "direccion", "municipio", "telefono", "email", "comercial", "fecha_alta");
        for (int i = 0; i < partners.length(); i++) {
            JSONObject p = partners.getJSONObject(i);
            fila(sb, String.valueOf(p.getLong("id")), p.getString("nombre"), p.getString("direccion"),
                    p.getString("municipio"), p.getString("telefono"), p.getString("email"),
                    p.getString("comercial"), p.getString("fechaAlta"));
        }
        return sb.toString();
    }

    // Añade una fila al CSV: las celdas separadas por ";" y al final un salto de línea.
    // "String... campos" = el método acepta tantos textos como se quiera (varargs).
    // "\r\n" es el salto de línea estándar de los CSV (el que usa Excel en Windows).
    private static void fila(StringBuilder sb, String... campos) {
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) sb.append(';');
            sb.append(celda(campos[i]));
        }
        sb.append("\r\n");
    }

    // Si un texto lleva ";", comillas o saltos de línea, rompería las columnas del CSV.
    // La regla del formato CSV: se mete entre comillas y las comillas de dentro se duplican.
    // Ejemplo: Club "Txori"; Irun  ->  "Club ""Txori""; Irun"
    private static String celda(String valor) {
        if (valor == null) return "";
        boolean especial = valor.contains(";") || valor.contains("\"")
                || valor.contains("\n") || valor.contains("\r");
        return especial ? "\"" + valor.replace("\"", "\"\"") + "\"" : valor;
    }

    // Céntimos -> euros con dos decimales y coma: 2495 -> "24,95"
    private static String euros(long centimos) {
        return String.format(ES, "%.2f", centimos / 100.0);
    }

    // Texto de un campo que puede ser null (fecha_pago, fecha_envio): null -> celda vacía
    private static String texto(JSONObject o, String clave) {
        return o.isNull(clave) ? "" : o.optString(clave);
    }

    // Lista de jugadores en una sola celda: nombre/talla/dorsal separados por "|"
    private static String jugadores(JSONArray lista) throws JSONException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lista.length(); i++) {
            JSONObject j = lista.getJSONObject(i);
            if (i > 0) sb.append('|');
            sb.append(j.getString("nombre")).append('/').append(j.getString("talla"))
                    .append('/').append(j.getInt("dorsal"));
        }
        return sb.toString();
    }
}
