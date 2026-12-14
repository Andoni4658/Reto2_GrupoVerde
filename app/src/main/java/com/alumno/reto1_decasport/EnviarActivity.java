package com.alumno.reto1_decasport;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;

import org.json.JSONException;

import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// PANTALLA 13: enviar a la delegación.
//
// Al final del día, el comercial entra aquí desde la tarjeta "Enviar" del menú.
// La pantalla enseña qué se va a mandar (pedidos de hoy y partners nuevos de hoy),
// deja elegir el formato (JSON o CSV) y con UN SOLO BOTÓN:
//   1) genera los dos ficheros (clase Exportador),
//   2) abre la app de correo con el destinatario, el asunto, el cuerpo y los dos
//      ficheros YA ADJUNTOS. El comercial solo tiene que pulsar "Enviar" en su correo.
//
// Hereda de AgendaPantalla (pantallas 11 y 12) para reutilizar lo que ya estaba hecho:
// comprobar que hay sesión, rellenar la cabecera azul y respetar las barras del sistema.
//
// Rúbrica: Bloque 4 · "Persistencia y exportación JSON/CSV" (12%) y "Envío automático por email" (5%).
public class EnviarActivity extends AgendaPantalla {
    // Clave para guardar el formato elegido al girar el móvil (onSaveInstanceState)
    private static final String FORMATO_JSON = "formato_json";
    // "Autoridad" del FileProvider: tiene que ser IGUAL que la del AndroidManifest
    // (allí pone ${applicationId}.exportacion; getPackageName() devuelve ese applicationId)
    private static final String SUFIJO_PROVIDER = ".exportacion";
    private static final Locale ES = new Locale("es", "ES");
    private static final DateTimeFormatter DD_MM = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Un único hilo de fondo para leer SQLite y escribir los ficheros
    // (nunca en el hilo principal, para que la pantalla no se congele)
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private Exportador datos;      // lo que se ha leído de SQLite (null mientras carga)
    private boolean json = true;   // formato elegido: true = JSON, false = CSV
    private LocalDate hoy;         // día que se exporta

    // Vistas del layout que cambian según los datos o el formato
    private TextView tvFicheroPedidos, tvDetallePedidos, tvExtPedidos;
    private TextView tvFicheroPartners, tvDetallePartners, tvExtPartners;
    private TextView tvSinDatos, tvVistaPrevia, chipJson, chipCsv;
    private MaterialButton btnEnviar;

    @Override protected void onCreate(Bundle estado) {
        // Primero lo común: si no hay comercial en la sesión, haySesion() cierra la pantalla.
        // Es lo que pide la rúbrica: ninguna pantalla interna se abre sin haber hecho login.
        super.onCreate(estado);
        if (!haySesion()) return;
        setContentView(R.layout.activity_enviar);

        // Cabecera azul ("Enviar a delegación" / "Datos de Marko") y márgenes de las barras
        // del sistema. Son métodos heredados de AgendaPantalla, por eso aquí son una línea.
        configurarCabecera(getString(R.string.env_titulo), getString(R.string.env_subtitulo, usuario));
        ajustarBarras(findViewById(R.id.raizEnviar), findViewById(R.id.barraEnviar));
        hoy = LocalDate.now();

        // estado != null significa que la pantalla se está recreando (por ejemplo, al girar
        // el móvil). Recuperamos el formato que estaba elegido para no volver siempre a JSON.
        if (estado != null) json = estado.getBoolean(FORMATO_JSON, true);

        // --- Referencias a las vistas del layout (activity_enviar.xml) ---
        // ELEMENTO 1: las dos tarjetas de ficheros
        tvFicheroPedidos = findViewById(R.id.tvFicheroPedidos);
        tvDetallePedidos = findViewById(R.id.tvDetallePedidos);
        tvExtPedidos = findViewById(R.id.tvExtPedidos);
        tvFicheroPartners = findViewById(R.id.tvFicheroPartners);
        tvDetallePartners = findViewById(R.id.tvDetallePartners);
        tvExtPartners = findViewById(R.id.tvExtPartners);
        tvSinDatos = findViewById(R.id.tvSinDatos);
        // ELEMENTO 2: selector de formato. ELEMENTO 3: vista previa. ELEMENTO 4: botón
        chipJson = findViewById(R.id.chipJson);
        chipCsv = findViewById(R.id.chipCsv);
        tvVistaPrevia = findViewById(R.id.tvVistaPrevia);
        btnEnviar = findViewById(R.id.btnEnviar);

        // Fecha de hoy encima de las tarjetas: "DATOS DE HOY · 09/12/2026"
        ((TextView) findViewById(R.id.tvFechaEnviar))
                .setText(getString(R.string.env_datos_hoy, hoy.format(DD_MM)));

        // Al pulsar un chip se cambia el formato y se repinta todo (nombres y vista previa).
        // El botón empieza desactivado: no se activa hasta que se han leído los datos.
        chipJson.setOnClickListener(v -> elegirFormato(true));
        chipCsv.setOnClickListener(v -> elegirFormato(false));
        btnEnviar.setOnClickListener(v -> enviar());
        btnEnviar.setEnabled(false);
        pintar();
    }

    // onResume se ejecuta al abrir la pantalla Y al volver de otra (por ejemplo, del correo
    // o si se ha hecho un pedido nuevo mientras tanto). Así los datos siempre están al día.
    @Override protected void onResume() {
        super.onResume();
        if (hoy != null) cargar(); // hoy == null si no había sesión y la pantalla se cerró
    }

    // Antes de girar el móvil Android nos deja guardar datos en un Bundle:
    // guardamos el formato elegido para recuperarlo en onCreate.
    @Override protected void onSaveInstanceState(Bundle estado) {
        super.onSaveInstanceState(estado);
        estado.putBoolean(FORMATO_JSON, json);
    }

    // ---------- Cargar los datos de SQLite ----------

    // La lectura se hace en el hilo de fondo (Exportador.leer consulta SQLite) y luego,
    // con runOnUiThread, se vuelve al hilo principal, que es el único que puede tocar
    // la pantalla. Es el mismo patrón que la agenda (pantalla 11).
    private void cargar() {
        hilo.execute(() -> {
            Exportador leido;
            try {
                leido = Exportador.leer(this, idComercial, hoy);
            } catch (JSONException e) {
                leido = null; // no debería pasar: los datos salen de nuestra propia base de datos
            }
            // Variable "final" para poder usarla dentro de la lambda de runOnUiThread
            final Exportador resultado = leido;
            runOnUiThread(() -> {
                if (isDestroyed()) return; // si el usuario ya salió de la pantalla, no hacemos nada
                if (resultado == null) {
                    Toast.makeText(this, R.string.env_error, Toast.LENGTH_SHORT).show();
                    return;
                }
                datos = resultado;
                pintar();
            });
        });
    }

    // ---------- Pintar la pantalla ----------

    // ELEMENTO 2: el chip elegido se ve en azul (bg_chip_activo) y el otro en claro.
    // Se reutilizan los mismos fondos que los chips del catálogo y de la agenda.
    private void elegirFormato(boolean esJson) {
        json = esJson;
        pintar();
    }

    // Rellena TODO lo que depende de los datos o del formato. Se llama al cargar
    // y cada vez que se cambia de JSON a CSV.
    private void pintar() {
        // Chips de formato: activo en azul con texto blanco, inactivo en claro con texto oscuro
        chipJson.setBackgroundResource(json ? R.drawable.bg_chip_activo : R.drawable.bg_chip);
        chipJson.setTextColor(getColor(json ? R.color.white : R.color.ped_texto));
        chipCsv.setBackgroundResource(json ? R.drawable.bg_chip : R.drawable.bg_chip_activo);
        chipCsv.setTextColor(getColor(json ? R.color.ped_texto : R.color.white));

        // Etiqueta de las tarjetas: "JSON" o "CSV"
        String extension = getString(json ? R.string.env_json : R.string.env_csv);
        tvExtPedidos.setText(extension);
        tvExtPartners.setText(extension);

        // Mientras se leen los datos: textos de "Cargando…" y botón desactivado
        if (datos == null) {
            tvDetallePedidos.setText(R.string.env_cargando);
            tvDetallePartners.setText(R.string.env_cargando);
            tvVistaPrevia.setText(R.string.env_cargando);
            return;
        }

        // ELEMENTO 1: nombre de cada fichero y lo que lleva dentro.
        // getQuantityString elige singular o plural: "1 pedido" / "2 pedidos"
        tvFicheroPedidos.setText(datos.nombrePedidos(json));
        tvFicheroPartners.setText(datos.nombrePartners(json));
        tvDetallePedidos.setText(getString(R.string.env_detalle_pedidos, textoPedidos(),
                getResources().getQuantityString(R.plurals.env_lineas, datos.numLineas(), datos.numLineas())));
        tvDetallePartners.setText(textoPartners());

        // Si hoy no hay nada que enviar: aviso visible y botón desactivado.
        // Así no se puede mandar a la delegación un correo con ficheros vacíos.
        tvSinDatos.setVisibility(datos.hayDatos() ? View.GONE : View.VISIBLE);
        btnEnviar.setEnabled(datos.hayDatos());

        // ELEMENTO 3: vista previa del correo (para, asunto y adjuntos), igual que en el mockup
        tvVistaPrevia.setText(getString(R.string.env_vista_previa, getString(R.string.deleg_email),
                asunto(), adjuntos()));
    }

    // "2 pedidos" / "1 pedido"
    private String textoPedidos() {
        int n = datos.numPedidos();
        return getResources().getQuantityString(R.plurals.env_pedidos, n, n);
    }

    // "1 partner nuevo" / "3 partners nuevos"
    private String textoPartners() {
        int n = datos.numPartners();
        return getResources().getQuantityString(R.plurals.env_partners, n, n);
    }

    // Asunto del correo: "Pedidos y partners · Marko · 09/12/2026"
    private String asunto() {
        return getString(R.string.env_asunto, usuario, hoy.format(DD_MM));
    }

    // Nombres de los dos adjuntos separados por coma, para la vista previa y el cuerpo
    private String adjuntos() {
        return datos.nombrePedidos(json) + ", " + datos.nombrePartners(json);
    }

    // ---------- ELEMENTO 4: generar y enviar ----------

    // 1) Se desactiva el botón para evitar la doble pulsación (dos correos iguales).
    // 2) En el hilo de fondo se escriben los ficheros (Exportador.escribir).
    // 3) De vuelta en el hilo principal se abre el correo con los ficheros adjuntos.
    // Si algo falla, se avisa con un Toast y se vuelve a activar el botón para reintentar.
    private void enviar() {
        if (datos == null || !datos.hayDatos()) return;
        btnEnviar.setEnabled(false);
        btnEnviar.setText(R.string.env_generando);
        final boolean formato = json;  // copia: si el usuario cambia el chip mientras se genera
        final Exportador exportador = datos;
        hilo.execute(() -> {
            try {
                File[] ficheros = exportador.escribir(this, formato);
                runOnUiThread(() -> abrirCorreo(ficheros, formato));
            } catch (IOException | JSONException e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, R.string.env_error, Toast.LENGTH_LONG).show();
                    restaurarBoton();
                });
            }
        });
    }

    // Abre la app de correo con todo relleno y los ficheros adjuntos.
    //
    // Por qué hace falta un FileProvider: los ficheros están en la carpeta PRIVADA de la app,
    // y la app de correo (Gmail, Outlook...) no tiene permiso para leerla. Desde Android 7,
    // pasar la ruta directa ("file://...") hace que la app se cierre (FileUriExposedException).
    // El FileProvider convierte cada fichero en una dirección "content://" y le da permiso
    // de lectura TEMPORAL solo a la app que recibe el Intent. Nada más.
    private void abrirCorreo(File[] ficheros, boolean formato) {
        if (isDestroyed()) return;
        String autoridad = getPackageName() + SUFIJO_PROVIDER;

        // Convertimos cada File en un Uri content:// a través del FileProvider.
        // ArrayList<Uri> porque EXTRA_STREAM con varios adjuntos exige ese tipo de lista.
        ArrayList<Uri> uris = new ArrayList<>();
        for (File f : ficheros) uris.add(FileProvider.getUriForFile(this, autoridad, f));

        // ACTION_SEND_MULTIPLE = "compartir varias cosas a la vez" (aquí, los dos ficheros).
        // EXTRA_EMAIL tiene que ser un array de String, aunque solo haya un destinatario.
        Intent correo = new Intent(Intent.ACTION_SEND_MULTIPLE);
        correo.setType(formato ? "application/json" : "text/csv");
        correo.putExtra(Intent.EXTRA_EMAIL, new String[]{getString(R.string.deleg_email)});
        correo.putExtra(Intent.EXTRA_SUBJECT, asunto());

        // Cuerpo estructurado: fecha, comercial, delegación, pedidos con su total y partners
        // nuevos. NumberFormat de moneda en español: 473.75 -> "473,75 €"
        String total = NumberFormat.getCurrencyInstance(ES).format(datos.totalCentimos() / 100.0);
        correo.putExtra(Intent.EXTRA_TEXT, getString(R.string.env_cuerpo, hoy.format(DD_MM), usuario,
                datos.delegacion, textoPedidos(), total, textoPartners(), adjuntos()));
        correo.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);

        // Permiso de lectura para la app de correo. Además del EXTRA_STREAM, los Uri se meten
        // en un ClipData: es lo que Android mira para dar el permiso temporal a la app que
        // recibe el Intent (si no, algunas apps de correo dicen "no se puede adjuntar").
        ClipData clip = ClipData.newRawUri(ficheros[0].getName(), uris.get(0));
        for (int i = 1; i < uris.size(); i++) clip.addItem(new ClipData.Item(uris.get(i)));
        correo.setClipData(clip);
        correo.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // createChooser enseña la lista de apps (Gmail, Outlook...). Si el móvil no tiene
        // ninguna app que pueda enviarlo, se avisa con un Toast en vez de cerrarse la app.
        try {
            startActivity(Intent.createChooser(correo, getString(R.string.env_elegir_app)));
            Toast.makeText(this, R.string.env_listo, Toast.LENGTH_LONG).show();
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.env_sin_correo, Toast.LENGTH_LONG).show();
        }
        restaurarBoton();
    }

    // Vuelve a dejar el botón como estaba ("Generar ficheros y enviar", activado si hay datos)
    private void restaurarBoton() {
        btnEnviar.setText(R.string.env_boton);
        btnEnviar.setEnabled(datos != null && datos.hayDatos());
    }

    // Al cerrar la pantalla se cierra el hilo de fondo para no dejarlo ocupando memoria
    @Override protected void onDestroy() {
        hilo.shutdown();
        super.onDestroy();
    }
}
