package com.alumno.reto1_decasport;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// PANTALLA 12: nueva visita. Formulario validado para apuntar una visita, siempre asociada
// a un partner y al comercial que ha iniciado sesión. Al guardar se hace un INSERT en visitas
// y se vuelve a la agenda, que se recarga sola en su onResume().
public class NuevaVisitaActivity extends AgendaPantalla {
    private static final String HORA = "hora", PARTNER = "partner"; // claves para el giro del móvil
    private static final DateTimeFormatter DD_MM_YYYY = DateTimeFormatter.ofPattern("dd/MM/yyyy"); // lo que se ve
    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");         // 24 horas

    private final ExecutorService hilo = Executors.newSingleThreadExecutor(); // SQLite en segundo plano
    private LocalDate fecha;          // nunca es null: por defecto, el día elegido en la agenda
    private LocalTime hora;           // null hasta que se elige
    private long idPartner = -1;      // -1 = sin elegir
    private List<Partner> partners = new ArrayList<>(); // los del desplegable, en el mismo orden

    // TextInputLayout = la caja con borde que muestra el título y el mensaje de error
    private TextInputLayout tilFecha, tilHora, tilPartner;
    private TextInputEditText etFecha, etHora, etNotas;
    private AutoCompleteTextView acPartner;   // desplegable de partners
    private MaterialButtonToggleGroup grupoTipo; // Fidelizado / Potencial (solo uno a la vez)
    private MaterialButton btnGuardar;
    private boolean guardando;                // evita guardar dos veces si se pulsa rápido

    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (!haySesion()) return; // la visita siempre va asociada a un comercial
        setContentView(R.layout.activity_nueva_visita);
        configurarCabecera(getString(R.string.vis_titulo), getString(R.string.vis_subtitulo, usuario));
        ajustarBarras(findViewById(R.id.raizNuevaVisita), findViewById(R.id.barraNuevaVisita));

        // --- Referencias a las vistas del layout ---
        tilFecha = findViewById(R.id.tilFechaVisita);
        tilHora = findViewById(R.id.tilHoraVisita);
        tilPartner = findViewById(R.id.tilPartnerVisita);
        etFecha = findViewById(R.id.etFechaVisita);
        etHora = findViewById(R.id.etHoraVisita);
        etNotas = findViewById(R.id.etNotasVisita);
        acPartner = findViewById(R.id.acPartnerVisita);
        grupoTipo = findViewById(R.id.grupoTipoVisita);
        btnGuardar = findViewById(R.id.btnGuardarVisita);

        // --- Valores iniciales ---
        // estado != null: es un giro del móvil -> recuperamos lo que ya se había elegido.
        // estado == null: se abre por primera vez -> el día que venía de la agenda.
        if (estado != null) {
            fecha = LocalDate.parse(estado.getString(AgendaActivity.FECHA));
            String h = estado.getString(HORA);
            hora = h == null ? null : LocalTime.parse(h);
            idPartner = estado.getLong(PARTNER, -1);
        } else {
            String deAgenda = getIntent().getStringExtra(AgendaActivity.FECHA);
            fecha = deAgenda == null ? LocalDate.now() : LocalDate.parse(deAgenda);
            if (fecha.isBefore(LocalDate.now())) fecha = LocalDate.now(); // nunca una fecha pasada
        }
        pintarFechaHora();

        // --- ELEMENTO 1: fecha y hora. Los campos no se escriben: al tocarlos se abre el selector ---
        etFecha.setOnClickListener(v -> elegirFecha());
        etHora.setOnClickListener(v -> elegirHora());

        // --- ELEMENTO 2: partner, elegido de la lista de SQLite ---
        acPartner.setOnItemClickListener((padre, vista, posicion, id) -> {
            idPartner = partners.get(posicion).id; // misma posición en la lista y en el desplegable
            tilPartner.setError(null);             // ya hay partner: quitamos el error si lo había
        });
        cargarPartners();

        // ELEMENTO 3 (tipo de visita) no necesita código: el XML ya marca "Fidelizado" por defecto

        // --- ELEMENTO 4: guardar ---
        btnGuardar.setOnClickListener(v -> guardar());
    }

    // Antes de girar el móvil guardamos fecha, hora y partner (las notas las guarda Android solo)
    @Override protected void onSaveInstanceState(Bundle estado) {
        super.onSaveInstanceState(estado);
        if (fecha == null) return; // no había sesión y la pantalla se cerró
        estado.putString(AgendaActivity.FECHA, fecha.toString());
        estado.putString(HORA, hora == null ? null : hora.toString());
        estado.putLong(PARTNER, idPartner);
    }

    // Copia fecha y hora a los campos de texto: 02/12/2026 y 10:00
    private void pintarFechaHora() {
        etFecha.setText(fecha.format(DD_MM_YYYY));
        etHora.setText(hora == null ? "" : hora.format(HH_MM));
    }

    // DatePicker que no deja elegir fechas pasadas (ni más allá de los días que enseña la agenda)
    private void elegirFecha() {
        DatePickerDialog dialogo = new DatePickerDialog(this, (vista, anio, mes, diaMes) -> {
            fecha = LocalDate.of(anio, mes + 1, diaMes); // en el DatePicker los meses empiezan en 0
            tilFecha.setError(null);
            pintarFechaHora();
            if (hora != null) horaValida(); // si ahora es hoy, la hora elegida puede haber pasado
        }, fecha.getYear(), fecha.getMonthValue() - 1, fecha.getDayOfMonth());
        LocalDate hoy = LocalDate.now();
        dialogo.getDatePicker().setMinDate(milis(hoy));                               // desde hoy
        dialogo.getDatePicker().setMaxDate(milis(hoy.plusDays(AgendaActivity.DIAS)) - 1); // hasta el último día de la agenda
        dialogo.show();
    }

    // El DatePicker trabaja en milisegundos: 2026-12-02 -> milisegundos de ese día a las 00:00
    private long milis(LocalDate d) {
        return d.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    // TimePicker en formato 24 horas (true). Si aún no hay hora, propone las 10:00.
    private void elegirHora() {
        LocalTime inicial = hora != null ? hora : LocalTime.of(10, 0);
        new TimePickerDialog(this, (vista, h, m) -> {
            hora = LocalTime.of(h, m);
            pintarFechaHora();
            horaValida(); // se valida al momento: si ya ha pasado, se ve el error
        }, inicial.getHour(), inicial.getMinute(), true).show();
    }

    // Lee los partners de SQLite en segundo plano y rellena el desplegable
    private void cargarPartners() {
        hilo.execute(() -> {
            List<Partner> leidos = PartnersDb.obtener(this).listar(""); // "" = todos, sin filtro
            runOnUiThread(() -> { // volvemos al hilo principal para tocar la pantalla
                if (isDestroyed()) return; // la pantalla ya se cerró
                partners = leidos;
                List<String> nombres = new ArrayList<>();
                String elegido = null;
                for (Partner p : leidos) {
                    nombres.add(p.nombre);
                    if (p.id == idPartner) elegido = p.nombre; // el que estaba elegido antes del giro
                }
                acPartner.setAdapter(new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1, nombres));
                // Tras girar el móvil se vuelve a mostrar el partner elegido (false = sin filtrar la lista)
                if (elegido != null) acPartner.setText(elegido, false);
                else idPartner = -1; // ese partner ya no existe: hay que elegir otro
                if (leidos.isEmpty()) tilPartner.setError(getString(R.string.vis_err_sin_partners));
            });
        });
    }

    // La hora es obligatoria y, si la visita es hoy, no puede haber pasado ya.
    // Pone o quita el mensaje de error y devuelve si es válida.
    private boolean horaValida() {
        if (hora == null) {
            tilHora.setError(getString(R.string.vis_err_hora));
            return false;
        }
        if (fecha.equals(LocalDate.now()) && !hora.isAfter(LocalTime.now())) {
            tilHora.setError(getString(R.string.vis_err_hora_pasada));
            return false;
        }
        tilHora.setError(null);
        return true;
    }

    // ELEMENTO 4: validación (fecha, hora y partner obligatorios) y después INSERT en visitas.
    // Se revisan TODOS los campos antes de salir, así se ven todos los errores a la vez.
    private void guardar() {
        if (guardando) return;
        boolean valido = true;
        if (fecha.isBefore(LocalDate.now())) { // p. ej. el formulario se quedó abierto hasta el día siguiente
            tilFecha.setError(getString(R.string.vis_err_fecha));
            valido = false;
        } else {
            tilFecha.setError(null);
        }
        if (!horaValida()) valido = false;
        if (idPartner <= 0) {
            tilPartner.setError(getString(R.string.vis_err_partner));
            valido = false;
        }
        if (!valido) return; // hay errores: no se guarda nada

        // En la base se guarda el valor fijo (Fidelizado / Potencial), no el texto traducible
        String tipo = grupoTipo.getCheckedButtonId() == R.id.btnPotencial
                ? Visita.POTENCIAL : Visita.FIDELIZADO;
        String notas = etNotas.getText() == null ? "" : etNotas.getText().toString().trim();
        // Copias para el hilo de fondo
        LocalDate diaVisita = fecha;
        String horaTexto = hora.format(HH_MM);
        long partner = idPartner;

        guardando = true;
        btnGuardar.setEnabled(false);
        hilo.execute(() -> {
            try {
                // INSERT en visitas con id_partner e id_comercial (ver PartnersDb.guardarVisita)
                PartnersDb.obtener(this).guardarVisita(partner, idComercial, diaVisita, horaTexto, tipo, notas);
                runOnUiThread(() -> {
                    Toast.makeText(this, getString(R.string.vis_guardada,
                            diaVisita.format(DD_MM_YYYY), horaTexto), Toast.LENGTH_SHORT).show();
                    finish(); // volvemos a la agenda, que se recarga en su onResume()
                });
            } catch (RuntimeException e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return; // la pantalla ya se cerró
                    guardando = false;
                    btnGuardar.setEnabled(true); // se puede volver a intentar
                    Toast.makeText(this, R.string.vis_error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    // Se llama al cerrar la pantalla: cerramos el hilo de trabajo
    @Override protected void onDestroy() {
        hilo.shutdown();
        super.onDestroy();
    }
}
