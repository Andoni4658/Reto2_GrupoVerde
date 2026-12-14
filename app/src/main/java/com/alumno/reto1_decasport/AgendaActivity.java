package com.alumno.reto1_decasport;

import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// PANTALLA 11: agenda de visitas. Muestra, día a día, las visitas del comercial que ha
// iniciado sesión a partners fidelizados y potenciales.
// Se abre desde la tarjeta "Agenda" del menú, que le pasa el usuario por el Intent.
public class AgendaActivity extends AgendaPantalla {
    static final String FECHA = "fecha";       // clave para pasar el día a "Nueva visita" y para el giro
    static final int DIAS = 14;                  // días que se ven en el selector (desde hoy)
    private static final Locale ES = new Locale("es", "ES"); // nombres de días y meses en castellano

    private final ExecutorService hilo = Executors.newSingleThreadExecutor(); // SQLite en segundo plano
    private LocalDate dia;                       // día elegido en el selector
    private LinearLayout diasAgenda;             // contenedor de los chips de los días
    private TextView tvDia, tvSinVisitas;        // "Miércoles 2 de diciembre · 3 visitas" y aviso de vacío
    private FilaAdapter adaptador;               // el adapter del Reto 1 (una Fila por visita)
    private List<Visita> visitas = new ArrayList<>(); // las de la lista, para saber cuál se pulsa

    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (!haySesion()) return; // sin comercial no se puede abrir la agenda
        setContentView(R.layout.activity_agenda);
        configurarCabecera(getString(R.string.age_titulo), getString(R.string.age_subtitulo, usuario));
        ajustarBarras(findViewById(R.id.raizAgenda), findViewById(R.id.barraAgenda));

        // estado == null: se abre por primera vez -> hoy.
        // estado != null: es un giro del móvil -> se conserva el día que estaba elegido.
        dia = estado != null ? LocalDate.parse(estado.getString(FECHA)) : LocalDate.now();

        // --- Referencias a las vistas del layout ---
        diasAgenda = findViewById(R.id.diasAgenda);
        tvDia = findViewById(R.id.tvDiaAgenda);
        tvSinVisitas = findViewById(R.id.tvSinVisitas);

        // --- ELEMENTO 2: lista con el FilaAdapter del Reto 1. Al pulsar una visita se abre el partner ---
        adaptador = new FilaAdapter(new ArrayList<>(), posicion -> {
            if (posicion < 0 || posicion >= visitas.size()) return;
            startActivity(new Intent(this, DetallePartnerActivity.class)
                    .putExtra(PartnerPantalla.ID, visitas.get(posicion).idPartner) // solo el id, no la ficha
                    .putExtra(PartnerPantalla.USUARIO, usuario));
        });
        RecyclerView lista = findViewById(R.id.rvVisitas);
        lista.setLayoutManager(new LinearLayoutManager(this)); // lista vertical
        lista.setAdapter(adaptador);

        // --- ELEMENTO 3: nueva visita, con el día elegido ya puesto ---
        findViewById(R.id.btnNuevaVisita).setOnClickListener(v ->
                startActivity(new Intent(this, NuevaVisitaActivity.class)
                        .putExtra(PartnerPantalla.USUARIO, usuario)
                        .putExtra(FECHA, dia.toString())));

        pintarDias();
    }

    // onResume se ejecuta al abrir la pantalla Y al volver de "Nueva visita":
    // así la agenda se recarga sola y aparece la visita recién guardada
    @Override protected void onResume() {
        super.onResume();
        if (dia != null) cargar(); // dia == null si no había sesión y la pantalla se cerró
    }

    // Antes de girar el móvil, Android nos deja guardar datos en un Bundle
    @Override protected void onSaveInstanceState(Bundle estado) {
        super.onSaveInstanceState(estado);
        if (dia != null) estado.putString(FECHA, dia.toString());
    }

    // ELEMENTO 1: selector de día. Un chip por día desde hoy; el elegido se ve en azul fuerte.
    // Se reutilizan los fondos de los chips del catálogo (bg_chip y bg_chip_activo).
    private void pintarDias() {
        diasAgenda.removeAllViews(); // se repintan todos para cambiar cuál va en azul
        int lado = getResources().getDimensionPixelSize(R.dimen.p10_chip_lado);
        int alto = getResources().getDimensionPixelSize(R.dimen.p10_chip_alto);
        int separacion = getResources().getDimensionPixelSize(R.dimen.p10_separacion);
        LocalDate hoy = LocalDate.now();
        for (int i = 0; i < DIAS; i++) {
            LocalDate d = hoy.plusDays(i);
            boolean activo = d.equals(dia);
            TextView chip = new TextView(this);
            chip.setText(getString(R.string.age_dia_chip, diaCorto(d), d.getDayOfMonth())); // "Mié\n3"
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.p10_texto_normal));
            chip.setMinWidth(getResources().getDimensionPixelSize(R.dimen.p10_chip_ancho));
            chip.setPadding(lado, alto, lado, alto);
            chip.setBackgroundResource(activo ? R.drawable.bg_chip_activo : R.drawable.bg_chip);
            chip.setTextColor(getColor(activo ? R.color.white : R.color.ped_texto));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            params.setMarginEnd(separacion); // separación entre chips
            chip.setLayoutParams(params);
            chip.setOnClickListener(v -> { // al pulsar un día: se marca y se cargan sus visitas
                dia = d;
                pintarDias();
                cargar();
            });
            diasAgenda.addView(chip);
        }
    }

    // ELEMENTO 2: SELECT de visitas WHERE id_comercial = ? AND fecha = ? ORDER BY hora.
    // Se hace en el hilo de fondo y luego se pinta en el principal.
    private void cargar() {
        LocalDate elegido = dia; // copia: si el usuario cambia de día mientras carga, lo detectamos
        hilo.execute(() -> {
            List<Visita> leidas = PartnersDb.obtener(this).visitas(idComercial, elegido);
            runOnUiThread(() -> {
                if (isDestroyed() || !elegido.equals(dia)) return; // pantalla cerrada o ya se eligió otro día
                visitas = leidas;
                // Cada visita se convierte en una Fila del Reto 1:
                // título = hora + partner, subtítulo = notas, derecha = tipo con su color
                List<Fila> filas = new ArrayList<>();
                for (Visita v : leidas) {
                    // Verde = fidelizado (ya es partner); naranja = potencial (aún no)
                    boolean fidelizado = Visita.FIDELIZADO.equals(v.tipo);
                    String tipo = getString(fidelizado ? R.string.vis_fidelizado : R.string.vis_potencial);
                    String color = colorHex(fidelizado ? R.color.visita_fidelizado : R.color.visita_potencial);
                    filas.add(new Fila(getString(R.string.age_fila_titulo, v.hora, v.nombrePartner),
                            v.notas.isEmpty() ? getString(R.string.age_sin_notas) : v.notas,
                            tipo, false, false, color));
                }
                adaptador.actualizar(filas);
                int n = leidas.size();
                // plurals: Android elige "1 visita" o "3 visitas" según el número
                tvDia.setText(getString(R.string.age_dia_resumen, diaLargo(elegido),
                        getResources().getQuantityString(R.plurals.age_visitas, n, n)));
                tvSinVisitas.setVisibility(n == 0 ? View.VISIBLE : View.GONE); // aviso si no hay visitas
            });
        });
    }

    // El FilaAdapter del Reto 1 recibe el color en texto: R.color.visita_fidelizado -> "#2E6B34"
    private String colorHex(int idColor) {
        return String.format("#%06X", 0xFFFFFF & getColor(idColor)); // quitamos la transparencia (FF)
    }

    // Nombre corto del día para el chip: "mié." -> "Mié"
    private String diaCorto(LocalDate d) {
        String s = d.getDayOfWeek().getDisplayName(TextStyle.SHORT, ES).replace(".", "");
        return s.substring(0, 1).toUpperCase(ES) + s.substring(1);
    }

    // Día completo encima de la lista: "Miércoles 2 de diciembre"
    private String diaLargo(LocalDate d) {
        String s = getString(R.string.age_dia_largo, d.getDayOfWeek().getDisplayName(TextStyle.FULL, ES),
                d.getDayOfMonth(), d.getMonth().getDisplayName(TextStyle.FULL, ES));
        return s.substring(0, 1).toUpperCase(ES) + s.substring(1);
    }

    // Se llama al cerrar la pantalla: cerramos el hilo de trabajo
    @Override protected void onDestroy() {
        hilo.shutdown();
        super.onDestroy();
    }
}
