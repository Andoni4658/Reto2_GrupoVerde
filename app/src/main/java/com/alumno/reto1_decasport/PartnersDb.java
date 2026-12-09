package com.alumno.reto1_decasport;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Gestiona la caché SQLite de Partners sin modificar las listas del Reto 1.
final class PartnersDb extends SQLiteOpenHelper {
    private static PartnersDb instancia;
    private static final String ACTIVOS = "eliminado = 0";
    private static final String[] CAMPOS = {"id", "nombre", "direccion", "municipio",
            "telefono", "email", "comercial", "nuevo", "fecha_alta"};

    // Se reutiliza un único helper con el contexto de la app.
    static synchronized PartnersDb obtener(Context context) {
        if (instancia == null) instancia = new PartnersDb(context.getApplicationContext());
        return instancia;
    }

    private PartnersDb(Context context) {
        super(context, "decasport_partners.db", null, 1);
    }

    // Se crean el listado, el historial relacionado por ID y la última sincronización.
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE partners (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_api TEXT UNIQUE, nombre TEXT NOT NULL, nombre_busqueda TEXT NOT NULL, "
                + "direccion TEXT NOT NULL, municipio TEXT NOT NULL, telefono TEXT NOT NULL, "
                + "email TEXT NOT NULL, comercial TEXT NOT NULL, nuevo INTEGER NOT NULL, "
                + "fecha_alta TEXT NOT NULL, cambio_local INTEGER NOT NULL DEFAULT 0, "
                + "eliminado INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE pedidos (id_partner INTEGER NOT NULL, numero TEXT NOT NULL, "
                + "fecha TEXT NOT NULL, estado TEXT NOT NULL, importe_centimos INTEGER NOT NULL, "
                + "PRIMARY KEY (id_partner, numero))");
        db.execSQL("CREATE TABLE estado_sync (id INTEGER PRIMARY KEY, fecha INTEGER NOT NULL)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int anterior, int nueva) {
        throw new IllegalStateException("Falta migración de SQLite de " + anterior + " a " + nueva);
    }

    // Busca por nombre sin distinguir mayúsculas ni tildes; los datos siempre salen de SQLite.
    List<Partner> listar(String filtro) {
        List<Partner> lista = new ArrayList<>();
        String termino = normalizar(filtro).replace("!", "!!").replace("%", "!%").replace("_", "!_");
        try (Cursor c = getReadableDatabase().query("partners", CAMPOS,
                ACTIVOS + " AND nombre_busqueda LIKE ? ESCAPE '!'", new String[]{"%" + termino + "%"},
                null, null, "id ASC")) {
            while (c.moveToNext()) lista.add(leer(c));
        }
        return lista;
    }

    // Recupera una ficha por su identificador y excluye las eliminadas.
    Partner buscar(long id) {
        try (Cursor c = getReadableDatabase().query("partners", CAMPOS, "id = ? AND " + ACTIVOS,
                new String[]{Long.toString(id)}, null, null, null)) {
            return c.moveToFirst() ? leer(c) : null;
        }
    }

    private Partner leer(Cursor c) {
        return new Partner(c.getLong(0), c.getString(1), c.getString(2), c.getString(3),
                c.getString(4), c.getString(5), c.getString(6), c.getInt(7) != 0, c.getString(8));
    }

    // Consulta parametrizada: solo los pedidos asociados al partner recibido.
    List<Fila> historial(long idPartner) {
        List<Fila> filas = new ArrayList<>();
        java.text.NumberFormat moneda = java.text.NumberFormat.getCurrencyInstance(new Locale("es", "ES"));
        java.time.format.DateTimeFormatter formato = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT numero, fecha, estado, importe_centimos FROM pedidos WHERE id_partner = ? ORDER BY fecha DESC",
                new String[]{Long.toString(idPartner)})) {
            while (c.moveToNext()) {
                String fecha = c.getString(1);
                try { fecha = LocalDate.parse(fecha).format(formato); }
                catch (java.time.format.DateTimeParseException ignorada) { }
                filas.add(new Fila("Pedido " + c.getString(0), fecha + " · " + c.getString(2),
                        moneda.format(c.getLong(3) / 100.0), false, false, "#15233D"));
            }
        }
        return filas;
    }

    // El alta guarda fecha y marca Nuevo; la edición conserva identificador y fecha.
    long guardar(long id, String nombre, String direccion, String telefono, String email,
                 String comercial) {
        String municipio = direccion.contains(",") ? direccion.substring(direccion.lastIndexOf(',') + 1).trim() : "";
        Partner previo = id > 0 ? buscar(id) : null;
        if (id > 0 && previo == null) throw new IllegalStateException("El partner ya no existe");
        if (municipio.isEmpty() && previo != null) municipio = previo.municipio;
        ContentValues datos = valores(nombre, direccion, municipio, telefono, email,
                previo == null ? comercial : previo.comercial,
                previo == null || previo.nuevo, previo == null ? LocalDate.now().toString() : previo.fechaAlta);
        datos.put("cambio_local", 1);
        SQLiteDatabase db = getWritableDatabase();
        if (id <= 0) return db.insertOrThrow("partners", null, datos);
        if (db.update("partners", datos, "id = ? AND " + ACTIVOS, new String[]{Long.toString(id)}) != 1)
            throw new IllegalStateException("El partner ya no existe");
        return id;
    }

    void eliminar(long id) {
        // Conserva una marca para que otra sincronización no restaure el partner eliminado.
        ContentValues datos = new ContentValues();
        datos.put("eliminado", 1);
        datos.put("cambio_local", 1);
        getWritableDatabase().update("partners", datos, "id = ?", new String[]{Long.toString(id)});
    }

    // Devuelve cero si nunca se ha completado un GET correcto.
    long ultimaSync() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT fecha FROM estado_sync WHERE id = 1", null)) {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        }
    }

    // Importa la respuesta en una transacción para no guardar solo una parte si hay un error.
    void guardarDesdeApi(JSONArray partners) throws JSONException {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (int i = 0; i < partners.length(); i++) {
                JSONObject p = partners.getJSONObject(i);
                String idApi = p.has("id") ? p.getString("id") : p.getString("id_partner");
                String nombre = p.getString("nombre").trim();
                if (idApi.trim().isEmpty() || idApi.equals("null") || nombre.isEmpty() || p.isNull("nombre"))
                    throw new JSONException("Partner sin identificador o nombre");
                ContentValues datos = valores(nombre, p.optString("direccion", ""),
                        p.optString("municipio", p.optString("localidad", "")),
                        p.optString("telefono", ""), p.optString("email", ""),
                        p.optString("comercial", ""), p.optBoolean("nuevo") || p.optInt("nuevo") == 1,
                        p.optString("fecha_alta", ""));
                datos.put("id_api", idApi);
                long id = 0;
                boolean editado = false, eliminado = false;
                try (Cursor c = db.rawQuery("SELECT id, cambio_local, eliminado FROM partners WHERE id_api = ?",
                        new String[]{idApi})) {
                    if (c.moveToFirst()) {
                        id = c.getLong(0);
                        editado = c.getInt(1) != 0;
                        eliminado = c.getInt(2) != 0;
                    }
                }
                if (id == 0) id = db.insertOrThrow("partners", null, datos);
                else if (!editado) db.update("partners", datos, "id = ?", new String[]{Long.toString(id)});

                // El historial se importa si la API lo incluye, y luego se lee por el id local.
                JSONArray pedidos = p.optJSONArray("pedidos");
                if (!eliminado && pedidos != null) {
                    for (int j = 0; j < pedidos.length(); j++) {
                        JSONObject pedido = pedidos.getJSONObject(j);
                        ContentValues item = new ContentValues();
                        item.put("id_partner", id);
                        item.put("numero", pedido.getString("numero"));
                        item.put("fecha", pedido.getString("fecha"));
                        item.put("estado", pedido.getString("estado"));
                        item.put("importe_centimos", pedido.has("importe_centimos")
                                ? pedido.getLong("importe_centimos")
                                : Math.round(pedido.getDouble("total") * 100));
                        db.insertWithOnConflict("pedidos", null, item, SQLiteDatabase.CONFLICT_REPLACE);
                    }
                }
            }
            ContentValues estado = new ContentValues();
            estado.put("id", 1);
            estado.put("fecha", System.currentTimeMillis());
            db.insertWithOnConflict("estado_sync", null, estado, SQLiteDatabase.CONFLICT_REPLACE);
            db.setTransactionSuccessful();
        } finally { db.endTransaction(); }
    }

    private ContentValues valores(String nombre, String direccion, String municipio, String telefono,
                                  String email, String comercial, boolean nuevo, String fecha) {
        ContentValues datos = new ContentValues();
        datos.put("nombre", nombre);
        datos.put("nombre_busqueda", normalizar(nombre));
        datos.put("direccion", direccion);
        datos.put("municipio", municipio);
        datos.put("telefono", telefono);
        datos.put("email", email);
        datos.put("comercial", comercial);
        datos.put("nuevo", nuevo ? 1 : 0);
        datos.put("fecha_alta", fecha);
        return datos;
    }

    // Prepara una clave que permite buscar el mismo nombre con o sin tildes.
    private String normalizar(String texto) {
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }
}
