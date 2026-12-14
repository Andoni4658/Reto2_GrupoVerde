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
        // Versión 2: añade las tablas del pedido (pantalla 10) y de la agenda (pantallas 11 y 12)
        // Versión 3: añade la tabla comerciales para el login
        super(context, "decasport_partners.db", null, 3);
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
        crearTablasVersion2(db);
        crearTablasVersion3(db);
    }

    // Si el móvil ya tenía la versión 1, se añaden las tablas nuevas sin borrar nada.
    @Override public void onUpgrade(SQLiteDatabase db, int anterior, int nueva) {
        if (anterior < 2) crearTablasVersion2(db);
        if (anterior < 3) crearTablasVersion3(db); // móviles que ya tenían la app: se añade el login
    }

    // Pantalla 10: cabecera ampliada del pedido, sus líneas y los jugadores de cada línea.
    // Pantallas 11 y 12: visitas del comercial a cada partner.
    private void crearTablasVersion2(SQLiteDatabase db) {
        // fecha_pago y fecha_envio se quedan vacías (NULL): las rellena la delegación
        db.execSQL("ALTER TABLE pedidos ADD COLUMN comercial TEXT NOT NULL DEFAULT ''");
        db.execSQL("ALTER TABLE pedidos ADD COLUMN fecha_pago TEXT");
        db.execSQL("ALTER TABLE pedidos ADD COLUMN fecha_envio TEXT");
        db.execSQL("CREATE TABLE lineas_pedido (numero TEXT NOT NULL, codigo TEXT NOT NULL, "
                + "nombre TEXT NOT NULL, cantidad INTEGER NOT NULL, precio_centimos INTEGER NOT NULL, "
                + "PRIMARY KEY (numero, codigo))");
        db.execSQL("CREATE TABLE jugadores (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "numero TEXT NOT NULL, codigo TEXT NOT NULL, nombre TEXT NOT NULL, "
                + "talla TEXT NOT NULL, dorsal INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE visitas (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "id_partner INTEGER NOT NULL, id_comercial TEXT NOT NULL, fecha TEXT NOT NULL, "
                + "hora TEXT NOT NULL, tipo TEXT NOT NULL, notas TEXT NOT NULL DEFAULT '')");
    }

    // ---------- LOGIN: tabla de comerciales (versión 3 de la base de datos) ----------

    // Crea la tabla comerciales y mete los comerciales de la delegación.
    // La rúbrica pide que el login se valide "contra SQLite": por eso el usuario y la
    // contraseña ya no están escritos en LoginActivity, sino guardados aquí.
    // La contraseña NO se guarda tal cual, se guarda su hash SHA-256 (ver hash() más abajo).
    private void crearTablasVersion3(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE comerciales (usuario TEXT PRIMARY KEY, nombre TEXT NOT NULL, "
                + "numero INTEGER NOT NULL, password_hash TEXT NOT NULL)");

        // Usuarios de prueba: los mismos que ya funcionaban en la app, para no romper nada.
        // admin/admin = administrador genérico (número 0).
        // Cada comercial entra con su nombre en minúsculas como usuario y contraseña
        // (marko/marko, peru/peru...). Su número es su posición en la lista (Marko = nº 1).
        insertarComercial(db, "admin", "Administrador", 0, "admin");
        for (int i = 0; i < RepositorioLocal.ADMINS.length; i++) {
            String nombre = RepositorioLocal.ADMINS[i];
            String usuario = nombre.toLowerCase(Locale.ROOT);
            insertarComercial(db, usuario, nombre, i + 1, usuario);
        }
    }

    // INSERT de un comercial. Se guarda el hash de la contraseña, nunca la contraseña.
    private void insertarComercial(SQLiteDatabase db, String usuario, String nombre, int numero,
                                   String password) {
        ContentValues c = new ContentValues();
        c.put("usuario", usuario);
        c.put("nombre", nombre);
        c.put("numero", numero);
        c.put("password_hash", hash(password));
        db.insertOrThrow("comerciales", null, c);
    }

    // Comprueba usuario y contraseña contra la tabla comerciales.
    // Devuelve el usuario tal como está guardado ("marko") si es correcto, o null si no.
    // Se compara el HASH de lo que ha escrito con el hash guardado: si alguien mirara la
    // base de datos del móvil, no vería las contraseñas.
    // El usuario se pasa a minúsculas para que "Marko" y "marko" sean el mismo.
    // OJO: consulta SQLite, así que LoginActivity lo llama desde un hilo de fondo.
    String comprobarComercial(String usuario, String password) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT usuario FROM comerciales WHERE usuario = ? AND password_hash = ?",
                new String[]{usuario.trim().toLowerCase(Locale.ROOT), hash(password)})) {
            return c.moveToFirst() ? c.getString(0) : null;
        }
    }

    // Nombre que se enseña de un comercial ("marko" -> "Marko", "admin" -> "Administrador").
    // Si el usuario no está en la tabla, se devuelve el mismo usuario para no fallar.
    String nombreComercial(String usuario) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT nombre FROM comerciales WHERE usuario = ?",
                new String[]{usuario.trim().toLowerCase(Locale.ROOT)})) {
            return c.moveToFirst() ? c.getString(0) : usuario;
        }
    }

    // SHA-256: convierte un texto en una "huella" de 64 caracteres hexadecimales.
    // Es de un solo sentido: con la huella no se puede sacar la contraseña original,
    // pero la misma contraseña siempre da la misma huella, y así se puede comparar.
    // %02x = cada byte en hexadecimal con 2 cifras (por ejemplo 10 -> "0a").
    static String hash(String texto) {
        try {
            byte[] bytes = java.security.MessageDigest.getInstance("SHA-256")
                    .digest(texto.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format(Locale.ROOT, "%02x", b));
            return sb.toString();
        } catch (java.security.NoSuchAlgorithmException e) {
            // Todos los Android traen SHA-256; si no, es un error del sistema, no del usuario
            throw new IllegalStateException(e);
        }
    }

    // ---------- PANTALLA 10: pedidos ----------

    // Siguiente número de pedido: el mayor que haya + 1 (el primero es el 1001).
    // Lo usa la pantalla 10 para enseñar "Pedido nº ..." antes de confirmar.
    String siguienteNumeroPedido() {
        return Long.toString(siguienteNumero(getReadableDatabase()));
    }

    // CAST: el número se guarda como texto ("0987"), se convierte a número para sacar el mayor
    private long siguienteNumero(SQLiteDatabase db) {
        try (Cursor c = db.rawQuery("SELECT MAX(CAST(numero AS INTEGER)) FROM pedidos", null)) {
            long mayor = c.moveToFirst() && !c.isNull(0) ? c.getLong(0) : 0;
            return Math.max(mayor + 1, 1001);
        }
    }

    // Guarda el pedido entero: cabecera, líneas y jugadores. Va en una transacción:
    // o se guarda todo o no se guarda nada. Devuelve el número de pedido asignado.
    String guardarPedido(long idPartner, String comercial, LocalDate fecha,
                         List<LineaPedido> lineas, long totalCentimos) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            // El número se calcula DENTRO de la transacción, así dos pedidos no pueden coger el mismo
            String numero = Long.toString(siguienteNumero(db));

            // 1) Cabecera del pedido. ContentValues = pares columna -> valor para el INSERT
            ContentValues pedido = new ContentValues();
            pedido.put("id_partner", idPartner);
            pedido.put("numero", numero);
            pedido.put("fecha", fecha.toString()); // formato 2026-12-02
            pedido.put("estado", "Pendiente");
            pedido.put("importe_centimos", totalCentimos);
            pedido.put("comercial", comercial);
            pedido.putNull("fecha_pago");
            pedido.putNull("fecha_envio");
            db.insertOrThrow("pedidos", null, pedido);

            // 2) Una fila en lineas_pedido por cada artículo del carrito
            for (LineaPedido l : lineas) {
                ContentValues linea = new ContentValues();
                linea.put("numero", numero);
                linea.put("codigo", l.producto.codigo);
                linea.put("nombre", l.producto.nombre);
                linea.put("cantidad", l.cantidad);
                linea.put("precio_centimos", l.producto.precioCentimos);
                db.insertOrThrow("lineas_pedido", null, linea);

                // 3) Los jugadores de esa línea (talla, nombre y dorsal de cada camiseta)
                for (Jugador j : l.jugadores) {
                    ContentValues jugador = new ContentValues();
                    jugador.put("numero", numero);
                    jugador.put("codigo", l.producto.codigo);
                    jugador.put("nombre", j.nombre);
                    jugador.put("talla", j.talla);
                    jugador.put("dorsal", j.dorsal);
                    db.insertOrThrow("jugadores", null, jugador);
                }
            }
            db.setTransactionSuccessful(); // confirma la transacción
            return numero;
        } finally {
            db.endTransaction(); // si algo falló antes, deshace todo
        }
    }

    // ---------- PANTALLAS 11 y 12: agenda de visitas ----------

    // Visitas de un comercial en un día, ordenadas por hora (con el nombre del partner).
    // JOIN con partners para sacar el nombre; los partners eliminados no salen.
    // Los "?" se rellenan con el array de String: así no se mete texto del usuario en la SQL.
    List<Visita> visitas(String idComercial, LocalDate fecha) {
        List<Visita> lista = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT v.id, v.id_partner, p.nombre, v.fecha, v.hora, v.tipo, v.notas "
                        + "FROM visitas v JOIN partners p ON p.id = v.id_partner "
                        + "WHERE v.id_comercial = ? AND v.fecha = ? AND p." + ACTIVOS + " "
                        + "ORDER BY v.hora",
                new String[]{idComercial, fecha.toString()})) {
            while (c.moveToNext()) {
                lista.add(new Visita(c.getLong(0), c.getLong(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getString(5), c.getString(6)));
            }
        }
        return lista;
    }

    // Número de visitas de un comercial en un día (para el resumen del menú).
    int contarVisitas(String idComercial, LocalDate fecha) {
        return visitas(idComercial, fecha).size();
    }

    // INSERT de una visita nueva. La hora se guarda como "HH:mm" para que ORDER BY funcione.
    long guardarVisita(long idPartner, String idComercial, LocalDate fecha, String hora,
                       String tipo, String notas) {
        ContentValues v = new ContentValues();
        v.put("id_partner", idPartner);
        v.put("id_comercial", idComercial);
        v.put("fecha", fecha.toString());
        v.put("hora", hora);
        v.put("tipo", tipo);
        v.put("notas", notas);
        return getWritableDatabase().insertOrThrow("visitas", null, v);
    }

    // ---------- GESTIÓN: consultas, modificaciones y bajas de pedidos ----------

    // Todos los pedidos guardados (los hechos en la app y los que vienen del historial de la
    // API), del más reciente al más antiguo. LEFT JOIN para que salgan aunque el partner se
    // haya eliminado. IFNULL cambia un nombre o comercial NULL por "" (texto vacío).
    List<PedidoGuardado> pedidosGuardados() {
        List<PedidoGuardado> lista = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT pe.numero, pe.id_partner, IFNULL(pa.nombre, ''), pe.fecha, pe.estado, "
                        + "pe.importe_centimos, IFNULL(pe.comercial, '') "
                        + "FROM pedidos pe LEFT JOIN partners pa ON pa.id = pe.id_partner "
                        + "ORDER BY pe.fecha DESC, CAST(pe.numero AS INTEGER) DESC", null)) {
            while (c.moveToNext()) {
                lista.add(new PedidoGuardado(c.getString(0), c.getLong(1), c.getString(2),
                        c.getString(3), c.getString(4), c.getLong(5), c.getString(6)));
            }
        }
        return lista;
    }

    // Detalle de un pedido para la consulta: una línea de texto por artículo,
    // por ejemplo "15 × CAM-001 Camiseta equipación · 374,25 €".
    // Los pedidos que vienen del historial de la API no tienen líneas: devuelve "" y la
    // pantalla lo indica. El importe se calcula en céntimos para no tener errores de redondeo.
    String detallePedido(String numero) {
        StringBuilder sb = new StringBuilder();
        java.text.NumberFormat moneda = java.text.NumberFormat.getCurrencyInstance(new Locale("es", "ES"));
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT cantidad, codigo, nombre, precio_centimos FROM lineas_pedido "
                        + "WHERE numero = ? ORDER BY codigo", new String[]{numero})) {
            while (c.moveToNext()) {
                if (sb.length() > 0) sb.append('\n');
                long importe = c.getInt(0) * c.getLong(3);
                sb.append(c.getInt(0)).append(" × ").append(c.getString(1)).append(' ')
                        .append(c.getString(2)).append(" · ").append(moneda.format(importe / 100.0));
            }
        }
        return sb.toString();
    }

    // MODIFICACIÓN: cambia el estado de un pedido (UPDATE). Se busca por la clave completa
    // (id_partner + numero). Devuelve las filas cambiadas: 1 si todo va bien, 0 si ya no existe.
    int cambiarEstadoPedido(long idPartner, String numero, String estado) {
        ContentValues v = new ContentValues();
        v.put("estado", estado);
        return getWritableDatabase().update("pedidos", v, "id_partner = ? AND numero = ?",
                new String[]{Long.toString(idPartner), numero});
    }

    // BAJA: elimina un pedido con sus líneas y sus jugadores (DELETE en las 3 tablas).
    // Va en una transacción, igual que guardarPedido(): o se borra todo o no se borra nada,
    // así nunca quedan líneas o jugadores "huérfanos" de un pedido que ya no existe.
    void eliminarPedido(long idPartner, String numero) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("jugadores", "numero = ?", new String[]{numero});
            db.delete("lineas_pedido", "numero = ?", new String[]{numero});
            db.delete("pedidos", "id_partner = ? AND numero = ?",
                    new String[]{Long.toString(idPartner), numero});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // ---------- PANTALLA 13: exportación de los datos del día ----------

    // Pedidos que ha hecho HOY el comercial, con sus líneas y los jugadores de cada línea.
    // Se devuelven ya como JSONArray porque la pantalla 13 los va a convertir en un fichero:
    // así la consulta a SQLite se hace una sola vez y luego se escribe en JSON o en CSV.
    // LOWER(): en la tabla el comercial se guarda como "Marko" y aquí llega "marko".
    // LEFT JOIN con partners: si el club se hubiera eliminado, el pedido sale igual (sin nombre).
    JSONArray pedidosDelDia(String idComercial, LocalDate fecha) throws JSONException {
        JSONArray lista = new JSONArray();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT pe.numero, pe.fecha, pe.fecha_pago, pe.fecha_envio, pe.comercial, "
                        + "pe.id_partner, IFNULL(pa.nombre, ''), pe.importe_centimos, pe.estado "
                        + "FROM pedidos pe LEFT JOIN partners pa ON pa.id = pe.id_partner "
                        + "WHERE LOWER(pe.comercial) = ? AND pe.fecha = ? "
                        + "ORDER BY CAST(pe.numero AS INTEGER)",
                new String[]{idComercial, fecha.toString()})) {
            while (c.moveToNext()) {
                // Cabecera del pedido. fecha_pago y fecha_envio están vacías (NULL):
                // en JSON se escriben como null porque las rellena la delegación.
                JSONObject pedido = new JSONObject();
                String numero = c.getString(0);
                pedido.put("numero", numero);
                pedido.put("fecha", c.getString(1));
                pedido.put("fechaPago", c.isNull(2) ? JSONObject.NULL : c.getString(2));
                pedido.put("fechaEnvio", c.isNull(3) ? JSONObject.NULL : c.getString(3));
                // Datos del comercial y del partner que hace el pedido
                pedido.put("comercial", c.getString(4));
                pedido.put("idPartner", c.getLong(5));
                pedido.put("partner", c.getString(6));
                pedido.put("totalCentimos", c.getLong(7));
                pedido.put("estado", c.getString(8));
                // Detalle: una consulta más por pedido para sus líneas (y dentro, sus jugadores)
                pedido.put("lineas", lineasDe(db, numero));
                lista.put(pedido);
            }
        }
        return lista;
    }

    // Líneas de un pedido: código, nombre, cantidad y precio unitario en céntimos.
    private JSONArray lineasDe(SQLiteDatabase db, String numero) throws JSONException {
        JSONArray lineas = new JSONArray();
        try (Cursor c = db.rawQuery("SELECT codigo, nombre, cantidad, precio_centimos "
                + "FROM lineas_pedido WHERE numero = ? ORDER BY codigo", new String[]{numero})) {
            while (c.moveToNext()) {
                JSONObject linea = new JSONObject();
                String codigo = c.getString(0);
                linea.put("codigo", codigo);
                linea.put("nombre", c.getString(1));
                linea.put("cantidad", c.getInt(2));
                linea.put("precioCentimos", c.getLong(3));
                // El extra de DecaSport Clubs: talla, nombre y dorsal de cada jugador de esta línea
                linea.put("jugadores", jugadoresDe(db, numero, codigo));
                lineas.put(linea);
            }
        }
        return lineas;
    }

    // Jugadores de una línea. Se busca por número de pedido + código del artículo,
    // que es justo como los guarda guardarPedido() en la pantalla 10.
    private JSONArray jugadoresDe(SQLiteDatabase db, String numero, String codigo) throws JSONException {
        JSONArray jugadores = new JSONArray();
        try (Cursor c = db.rawQuery("SELECT nombre, talla, dorsal FROM jugadores "
                + "WHERE numero = ? AND codigo = ? ORDER BY id", new String[]{numero, codigo})) {
            while (c.moveToNext()) {
                JSONObject j = new JSONObject();
                j.put("nombre", c.getString(0));
                j.put("talla", c.getString(1));
                j.put("dorsal", c.getInt(2));
                jugadores.put(j);
            }
        }
        return jugadores;
    }

    // Partners que el comercial ha dado de alta HOY (nuevo = 1 y fecha_alta = hoy).
    // El formulario no guarda el usuario ("marko", "admin") sino el nombre que se ve:
    // "Marko (nº 1)" o "Administrador". Por eso primero se busca el nombre del comercial en la
    // tabla comerciales y se compara de tres formas: igual al usuario ("marko"), igual al
    // nombre ("administrador") o empezando por "nombre (" ("marko (nº 1)").
    // Los eliminados no se envían.
    JSONArray partnersNuevosDelDia(String idComercial, LocalDate fecha) throws JSONException {
        JSONArray lista = new JSONArray();
        String nombre = nombreComercial(idComercial).toLowerCase(Locale.ROOT);
        try (Cursor c = getReadableDatabase().query("partners", CAMPOS,
                ACTIVOS + " AND nuevo = 1 AND fecha_alta = ? "
                        + "AND (LOWER(comercial) IN (?, ?) OR LOWER(comercial) LIKE ?)",
                new String[]{fecha.toString(), idComercial, nombre, nombre + " (%"},
                null, null, "id ASC")) {
            while (c.moveToNext()) {
                // Se reutiliza leer(): convierte la fila en un Partner, y de ahí a JSON
                Partner p = leer(c);
                JSONObject j = new JSONObject();
                j.put("id", p.id);
                j.put("nombre", p.nombre);
                j.put("direccion", p.direccion);
                j.put("municipio", p.municipio);
                j.put("telefono", p.telefono);
                j.put("email", p.email);
                j.put("comercial", p.comercial);
                j.put("fechaAlta", p.fechaAlta);
                lista.put(j);
            }
        }
        return lista;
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
                // La API de PSP marca con "activo": false los partners dados de baja.
                // A esos no se les puede vender, así que no los traemos al móvil.
                // (Si no viene el campo, se da por activo, como hacía la API de prueba.)
                if (!p.optBoolean("activo", true)) continue;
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
