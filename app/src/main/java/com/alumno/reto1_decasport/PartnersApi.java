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

// Cliente HTTP para GET /partners. Lo debe llamar siempre un hilo de trabajo.
final class PartnersApi {
    // Acepta una lista JSON directa o envuelta en la clave partners.
    static JSONArray descargar(String base) throws IOException, JSONException {
        if (base.trim().isEmpty()) throw new IOException("No hay URL de la API configurada");
        URL url = new URL(base.replaceAll("/+$", "") + "/partners");
        HttpURLConnection conexion = (HttpURLConnection) url.openConnection();
        conexion.setRequestMethod("GET");
        conexion.setConnectTimeout(3500);
        conexion.setReadTimeout(5000);
        conexion.setInstanceFollowRedirects(false);
        conexion.setRequestProperty("Accept", "application/json");
        try {
            int codigo = conexion.getResponseCode();
            if (codigo != HttpURLConnection.HTTP_OK) throw new IOException("HTTP " + codigo);
            try (InputStream entrada = conexion.getInputStream();
                 ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int leidos;
                while ((leidos = entrada.read(buffer)) != -1) {
                    if (salida.size() + leidos > 2_000_000) throw new IOException("Respuesta demasiado grande");
                    salida.write(buffer, 0, leidos);
                }
                Object respuesta = new JSONTokener(new String(salida.toByteArray(), StandardCharsets.UTF_8)).nextValue();
                if (respuesta instanceof JSONArray) return (JSONArray) respuesta;
                if (respuesta instanceof JSONObject) return ((JSONObject) respuesta).getJSONArray("partners");
                throw new JSONException("Se esperaba un listado de partners");
            }
        } finally {
            conexion.disconnect();
        }
    }

    private PartnersApi() {}
}
