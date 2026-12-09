package com.alumno.reto1_decasport;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.LruCache;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Carga imágenes de internet SIN bloquear la pantalla: la descarga va en un hilo aparte
// y, cuando termina, se pone la imagen. Mientras tanto se ve el hueco gris con su texto.
final class ImagenCargador {
    // Memoria de imágenes ya descargadas (guarda las 30 últimas) para no repetir descargas
    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(30);
    // Two thread pool for downloads
    private static final ExecutorService HILOS = Executors.newFixedThreadPool(2);

    // vista = la ImageView; hueco = el texto "Imagen" que se oculta al llegar la foto
    static void cargar(ImageView vista, TextView hueco, String url) {
        vista.setTag(url);                 // apuntamos qué URL espera esta vista
        vista.setImageDrawable(null);      // limpiamos lo que hubiera (las filas se reutilizan)
        hueco.setVisibility(View.VISIBLE);
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) return;

        Bitmap guardada = CACHE.get(url);
        if (guardada != null) {            // ya la teníamos: se pone al momento
            vista.setImageBitmap(guardada);
            hueco.setVisibility(View.GONE);
            return;
        }
        HILOS.execute(() -> {
            Bitmap bitmap = descargar(url);
            if (bitmap == null) return;    // si falla, se queda el hueco gris
            CACHE.put(url, bitmap);
            // Volvemos al hilo principal para tocar la pantalla
            vista.post(() -> {
                // Comprobamos que la fila no se haya reutilizado para otro producto
                if (url.equals(vista.getTag())) {
                    vista.setImageBitmap(bitmap);
                    hueco.setVisibility(View.GONE);
                }
            });
        });
    }

    // Descarga los bytes y los reduce a un máximo de ~600 px para gastar poca memoria
    private static Bitmap descargar(String direccion) {
        HttpURLConnection conexion = null;
        try {
            conexion = (HttpURLConnection) new URL(direccion).openConnection();
            conexion.setConnectTimeout(3500);
            conexion.setReadTimeout(5000);
            if (conexion.getResponseCode() != HttpURLConnection.HTTP_OK) return null;
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            try (InputStream entrada = conexion.getInputStream()) {
                byte[] buffer = new byte[4096];
                int leidos;
                while ((leidos = entrada.read(buffer)) != -1) {
                    if (salida.size() + leidos > 3_000_000) return null; // imagen demasiado grande
                    salida.write(buffer, 0, leidos);
                }
            }
            byte[] datos = salida.toByteArray();
            // 1ª pasada: solo mide la imagen. 2ª pasada: la decodifica reducida.
            BitmapFactory.Options medidas = new BitmapFactory.Options();
            medidas.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(datos, 0, datos.length, medidas);
            BitmapFactory.Options opciones = new BitmapFactory.Options();
            while (medidas.outWidth / (opciones.inSampleSize + 1) > 600) opciones.inSampleSize++;
            return BitmapFactory.decodeByteArray(datos, 0, datos.length, opciones);
        } catch (Exception e) {
            return null;
        } finally {
            if (conexion != null) conexion.disconnect();
        }
    }

    private ImagenCargador() {}
}
