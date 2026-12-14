package com.alumno.reto1_decasport;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

// Base de datos SQLite del catálogo: aquí se guarda lo que devuelve la API para poder
// consultarlo en local (rápido y sin conexión). Se descarga una vez al empezar la semana.
final class CatalogoDb extends SQLiteOpenHelper {
    private static CatalogoDb instancia;

    // Columnas de un producto, siempre en este orden (leer() las usa por posición)
    private static final String SELECT_PRODUCTO =
            "SELECT p.codigo, p.nombre, p.categoria, p.precio_centimos, p.existencias, p.imagen_url "
                    + "FROM productos p LEFT JOIN categorias c ON c.nombre = p.categoria ";

    // Un único helper para toda la app (si hubiera varios, podrían pisarse al escribir)
    static synchronized CatalogoDb obtener(Context context) {
        if (instancia == null) instancia = new CatalogoDb(context.getApplicationContext());
        return instancia;
    }

    private CatalogoDb(Context context) {
        super(context, "decasport_catalogo.db", null, 1);
    }

    // Se ejecuta la primera vez que se abre la base: crea las tablas y mete datos de ejemplo
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categorias (nombre TEXT PRIMARY KEY, orden INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE productos (codigo TEXT PRIMARY KEY, nombre TEXT NOT NULL, "
                + "categoria TEXT NOT NULL, precio_centimos INTEGER NOT NULL, "
                + "existencias INTEGER NOT NULL, imagen_url TEXT NOT NULL)");
        // Una sola fila (id = 1) con la fecha de la última descarga correcta
        db.execSQL("CREATE TABLE estado_sync (id INTEGER PRIMARY KEY, fecha INTEGER NOT NULL)");
        sembrarDemo(db);
    }

    // Si algún día cambia la estructura, el catálogo se puede volver a descargar sin problema
    @Override public void onUpgrade(SQLiteDatabase db, int anterior, int nueva) {
        db.execSQL("DROP TABLE IF EXISTS categorias");
        db.execSQL("DROP TABLE IF EXISTS productos");
        db.execSQL("DROP TABLE IF EXISTS estado_sync");
        onCreate(db);
    }

    // Datos de ejemplo de las capturas: así la app se ve igual aunque la API esté apagada.
    // Cuando la API responde, estos datos se sustituyen por los reales.
    private void sembrarDemo(SQLiteDatabase db) {
        insertarCategoria(db, "Camisetas", 0);
        insertarCategoria(db, "Pantalones", 1);
        insertarCategoria(db, "Balones", 2);
        insertarProducto(db, "CAM-001", "Camiseta equipación", "Camisetas", 2495, 200, "");
        insertarProducto(db, "CAM-004", "Camiseta entreno", "Camisetas", 1450, 85, "");
        insertarProducto(db, "BAL-003", "Balón fútbol talla 5", "Balones", 1990, 64, "");
        insertarProducto(db, "BAL-007", "Balón baloncesto", "Balones", 2200, 8, "");
    }

    private void insertarCategoria(SQLiteDatabase db, String nombre, int orden) {
        ContentValues v = new ContentValues();
        v.put("nombre", nombre);
        v.put("orden", orden);
        // IGNORE: si la categoría ya existe, no hace nada ni da error
        db.insertWithOnConflict("categorias", null, v, SQLiteDatabase.CONFLICT_IGNORE);
    }

    private void insertarProducto(SQLiteDatabase db, String codigo, String nombre, String categoria,
                                  long precioCentimos, int existencias, String imagen) {
        ContentValues v = new ContentValues();
        v.put("codigo", codigo);
        v.put("nombre", nombre);
        v.put("categoria", categoria);
        v.put("precio_centimos", precioCentimos);
        v.put("existencias", existencias);
        v.put("imagen_url", imagen);
        db.insertOrThrow("productos", null, v);
    }

    // Nombres de las categorías en el orden en que se muestran los chips
    List<String> categorias() {
        List<String> lista = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT nombre FROM categorias ORDER BY orden", null)) {
            while (c.moveToNext()) lista.add(c.getString(0));
        }
        return lista;
    }

    // Todos los productos, agrupados por categoría (en el orden de las categorías)
    List<ProductoCatalogo> productos() {
        List<ProductoCatalogo> lista = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                SELECT_PRODUCTO + "ORDER BY IFNULL(c.orden, 999), p.codigo", null)) {
            while (c.moveToNext()) lista.add(leer(c));
        }
        return lista;
    }

    // Un producto por su código (lo usa la ficha del artículo); null si no existe
    ProductoCatalogo buscar(String codigo) {
        try (Cursor c = getReadableDatabase().rawQuery(
                SELECT_PRODUCTO + "WHERE p.codigo = ?", new String[]{codigo})) {
            return c.moveToFirst() ? leer(c) : null;
        }
    }

    private ProductoCatalogo leer(Cursor c) {
        return new ProductoCatalogo(c.getString(0), c.getString(1), c.getString(2),
                c.getLong(3), c.getInt(4), c.getString(5));
    }

    // Fecha (en milisegundos) de la última descarga correcta; 0 si nunca hubo ninguna
    long ultimaSync() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT fecha FROM estado_sync WHERE id = 1", null)) {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        }
    }

    // El catálogo se descarga una vez por semana: toca descargar si la última vez fue
    // antes del lunes de esta semana.
    boolean necesitaSync() {
        long lunes = LocalDate.now()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        return ultimaSync() < lunes;
    }

    // Sustituye el catálogo guardado por el que llega de la API.
    // Va todo en una transacción: o se guarda entero o no se toca nada.
    void guardarDesdeApi(JSONArray categorias, JSONArray productos) throws JSONException {
        if (productos.length() == 0) throw new JSONException("La API devolvió un catálogo vacío");
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("productos", null, null);
            db.delete("categorias", null, null);
            // Categorías: pueden venir como texto suelto o como objeto {"nombre": "..."}
            // La API de PSP las manda como objeto con id: {"id": 1, "codigo": "CAT001", "nombre": "Camisetas"}.
            // Guardamos en un mapa "id -> nombre" para poder traducir después el categoriaId
            // de cada producto (la API de PSP no manda el nombre de la categoría en el producto,
            // solo su número). Si la categoría viene sin id (formato antiguo), no se apunta.
            java.util.Map<Long, String> nombrePorId = new java.util.HashMap<>();
            for (int i = 0; i < categorias.length(); i++) {
                Object item = categorias.get(i);
                String nombre = item instanceof JSONObject ? ((JSONObject) item).getString("nombre") : item.toString();
                insertarCategoria(db, nombre.trim(), i);
                if (item instanceof JSONObject && ((JSONObject) item).has("id"))
                    nombrePorId.put(((JSONObject) item).getLong("id"), nombre.trim());
            }
            // Productos: el precio puede venir en euros ("precio") o en céntimos ("precio_centimos")
            for (int i = 0; i < productos.length(); i++) {
                JSONObject p = productos.getJSONObject(i);
                // La categoría puede venir por nombre ("categoria" o "tipo") o, en la API de PSP,
                // por número ("categoriaId"), que traducimos con el mapa de arriba.
                // Si no llega nada reconocible, el producto va a "Otros".
                String categoria = p.optString("categoria", p.optString("tipo", "")).trim();
                if (categoria.isEmpty() && p.has("categoriaId"))
                    categoria = nombrePorId.getOrDefault(p.getLong("categoriaId"), "");
                if (categoria.isEmpty()) categoria = "Otros";
                insertarCategoria(db, categoria, 100 + i); // si la categoría no estaba, se añade al final
                long precio = p.has("precio_centimos") ? p.getLong("precio_centimos")
                        : Math.round(p.getDouble("precio") * 100);
                insertarProducto(db, p.getString("codigo").trim(), p.getString("nombre").trim(), categoria,
                        precio, p.optInt("existencias", p.optInt("stock", 0)), p.optString("imagen", ""));
            }
            // Apuntamos cuándo se hizo la descarga
            ContentValues estado = new ContentValues();
            estado.put("id", 1);
            estado.put("fecha", System.currentTimeMillis());
            db.insertWithOnConflict("estado_sync", null, estado, SQLiteDatabase.CONFLICT_REPLACE);
            db.setTransactionSuccessful(); // confirma la transacción
        } finally {
            db.endTransaction(); // si no se confirmó, deshace todo
        }
    }
}
