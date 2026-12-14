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
import java.util.Locale;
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
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
            // La API de PSP no manda una dirección de internet, sino solo el nombre del fichero
            // (por ejemplo "camiseta.png"). Esas imágenes van DENTRO de la app, en res/drawable,
            // con el mismo nombre sin la extensión (camiseta.xml). Si existe, se pone al momento,
            // sin descargar nada; si no existe, se queda el hueco gris con el texto "Imagen".
            int local = imagenLocal(vista, url);
            if (local != 0) {
                // Los dibujos de la app son cuadrados: se muestran enteros (FIT_CENTER) en vez de
                // recortados (centerCrop del layout), para que en la ficha no se corte la camiseta.
                vista.setScaleType(ImageView.ScaleType.FIT_CENTER);
                vista.setImageResource(local);
                hueco.setVisibility(View.GONE);
            }
            return;
        }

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
                    vista.setScaleType(ImageView.ScaleType.CENTER_CROP); // las fotos de internet, recortadas como en el layout
                    vista.setImageBitmap(bitmap);
                    hueco.setVisibility(View.GONE);
                }
            });
        });
    }

    // Busca en res/drawable una imagen con el mismo nombre que el fichero que manda la API.
    // "balon_futbol.png" -> "balon_futbol". Los nombres de recursos solo admiten minúsculas,
    // números y "_", así que cualquier otro carácter se cambia por "_".
    // Devuelve el identificador del recurso (R.drawable.xxx) o 0 si no existe.
    private static int imagenLocal(ImageView vista, String fichero) {
        if (fichero == null || fichero.trim().isEmpty()) return 0;
        String nombre = fichero.trim().toLowerCase(Locale.ROOT);
        int punto = nombre.lastIndexOf('.');
        if (punto > 0) nombre = nombre.substring(0, punto);     // quitamos ".png", ".jpg"...
        nombre = nombre.replaceAll("[^a-z0-9_]", "_");
        return vista.getResources().getIdentifier(nombre, "drawable", vista.getContext().getPackageName());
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
