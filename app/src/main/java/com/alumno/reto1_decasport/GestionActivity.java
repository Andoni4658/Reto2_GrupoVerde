package com.alumno.reto1_decasport;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// PANTALLA DE GESTIÓN: botón "Gestión de partners y pedidos" del menú.
//
// El enunciado pide "una opción adicional que permita realizar consultas, altas, bajas y
// modificaciones de los partners y pedidos realizados". Aquí está todo junto:
//
//   PARTNERS  -> botón "Gestionar partners": abre la pantalla Partners (4), que ya tiene
//                consulta (lista y buscador), alta (formulario), modificación (Editar) y
//                baja (Eliminar). No se repite el código: se reutiliza lo que ya funciona.
//   PEDIDOS   -> alta:         botón "+ Nuevo pedido" (elegir partner -> catálogo -> ...)
//                consulta:     lista de pedidos guardados; al pulsar uno se ve su detalle
//                modificación: "Cambiar estado" (Pendiente, En preparación, Enviado, Cancelado)
//                baja:         "Eliminar", con confirmación (borra pedido, líneas y jugadores)
//
// Hereda de AgendaPantalla, como la agenda y la pantalla 13, para reutilizar: comprobar que
// hay sesión, rellenar la cabecera azul y respetar las barras del sistema.
public class GestionActivity extends AgendaPantalla {
    // Estados posibles de un pedido. "Pendiente" es con el que se guarda al confirmarlo
    // (PartnersDb.guardarPedido). Los textos que se ven están en strings (ges_estados).
    private static final String[] ESTADOS = {"Pendiente", "En preparación", "Enviado", "Cancelado"};
    private static final Locale ES = new Locale("es", "ES");
    private static final DateTimeFormatter DD_MM = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Un hilo de fondo para todo lo que toca SQLite (leer, cambiar estado, eliminar)
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private FilaAdapter adaptador;                         // el adapter del Reto 1: una Fila por pedido
    private List<PedidoGuardado> pedidos = new ArrayList<>(); // los de la lista, para saber cuál se pulsa
    private TextView tvResumen, tvSinPedidos;

    @Override protected void onCreate(Bundle estado) {
        // Lo común: sin comercial en la sesión, haySesion() cierra la pantalla (nadie entra sin login)
        super.onCreate(estado);
        if (!haySesion()) return;
        setContentView(R.layout.activity_gestion);
        configurarCabecera(getString(R.string.ges_titulo), getString(R.string.ges_subtitulo, usuario));
        ajustarBarras(findViewById(R.id.raizGestion), findViewById(R.id.barraGestion));

        tvResumen = findViewById(R.id.tvResumenGestion);
        tvSinPedidos = findViewById(R.id.tvSinPedidos);

        // PARTNERS: se abre la pantalla 4 con el comercial de la sesión, igual que desde el menú.
        // Allí están el alta, la ficha con Editar y Eliminar, y el buscador.
        findViewById(R.id.btnGestionPartners).setOnClickListener(v ->
                startActivity(new Intent(this, PartnersActivity.class)
                        .putExtra(PartnerPantalla.USUARIO, usuario)));

        // PEDIDOS · ALTA: mismo flujo que la tarjeta Pedidos del menú (elegir partner -> catálogo)
        findViewById(R.id.btnGestionNuevoPedido).setOnClickListener(v ->
                ElegirPartner.mostrar(this, usuario));

        // PEDIDOS · CONSULTA: lista con el FilaAdapter del Reto 1. Al pulsar un pedido se abre
        // su detalle con las opciones de cambiar estado y eliminar.
        adaptador = new FilaAdapter(new ArrayList<>(), posicion -> {
            if (posicion < 0 || posicion >= pedidos.size()) return;
            mostrarDetalle(pedidos.get(posicion));
        });
        RecyclerView lista = findViewById(R.id.rvPedidosGestion);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adaptador);
    }

    // onResume se ejecuta al abrir la pantalla Y al volver de otra (por ejemplo, después de
    // confirmar un pedido nuevo): así la lista siempre está al día sin pulsar nada.
    @Override protected void onResume() {
        super.onResume();
        if (adaptador != null) cargar(); // null si no había sesión y la pantalla se cerró
    }

    // ---------- CONSULTA: cargar la lista ----------

    // Se lee SQLite en el hilo de fondo y se pinta en el principal (mismo patrón que la agenda).
    // Cada pedido se convierte en una Fila del Reto 1:
    //   título = "Pedido 1001 · Club Deportivo Txori", subtítulo = "09/12/2026 · Pendiente",
    //   derecha = importe. Los cancelados salen en rojo (alerta = true) para que se vean.
    private void cargar() {
        hilo.execute(() -> {
            List<PedidoGuardado> leidos = PartnersDb.obtener(this).pedidosGuardados();
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                pedidos = leidos;
                List<Fila> filas = new ArrayList<>();
                for (PedidoGuardado p : leidos) {
                    String titulo = p.nombrePartner.isEmpty()
                            ? getString(R.string.ges_fila_sin_partner, p.numero)
                            : getString(R.string.ges_fila_titulo, p.numero, p.nombrePartner);
                    filas.add(new Fila(titulo, getString(R.string.ges_fila_sub, fecha(p.fecha), p.estado),
                            euros(p.importeCentimos), ESTADOS[3].equals(p.estado)));
                }
                adaptador.actualizar(filas);

                // Resumen encima de la lista ("5 pedidos guardados") y aviso si no hay ninguno
                int n = leidos.size();
                tvResumen.setText(getResources().getQuantityString(R.plurals.ges_pedidos, n, n));
                tvSinPedidos.setVisibility(n == 0 ? View.VISIBLE : View.GONE);
            });
        });
    }

    // ---------- CONSULTA: detalle de un pedido ----------

    // Primero se leen sus líneas (SQLite, hilo de fondo) y luego se enseña un diálogo con:
    // partner, fecha, comercial, estado, líneas y total. Botones:
    //   "Cambiar estado" (modificación), "Eliminar" (baja) y "Cerrar".
    private void mostrarDetalle(PedidoGuardado p) {
        hilo.execute(() -> {
            String lineas = PartnersDb.obtener(this).detallePedido(p.numero);
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                // Los pedidos que vienen del historial de la API no traen líneas
                String textoLineas = lineas.isEmpty() ? getString(R.string.ges_sin_lineas) : lineas;
                String mensaje = getString(R.string.ges_detalle,
                        p.nombrePartner.isEmpty() ? getString(R.string.sin_dato) : p.nombrePartner,
                        fecha(p.fecha),
                        p.comercial.isEmpty() ? getString(R.string.sin_dato) : p.comercial,
                        p.estado, textoLineas, euros(p.importeCentimos));
                new MaterialAlertDialogBuilder(this)
                        .setTitle(getString(R.string.res_numero, p.numero))
                        .setMessage(mensaje)
                        .setPositiveButton(R.string.ges_cambiar_estado, (d, b) -> elegirEstado(p))
                        .setNeutralButton(R.string.ges_eliminar, (d, b) -> confirmarEliminar(p))
                        .setNegativeButton(R.string.ges_cerrar, null)
                        .show();
            });
        });
    }

    // ---------- MODIFICACIÓN: cambiar el estado ----------

    // Lista de estados con el actual ya marcado (setSingleChoiceItems).
    // Al pulsar uno se guarda (UPDATE en el hilo de fondo), se avisa y se recarga la lista.
    private void elegirEstado(PedidoGuardado p) {
        int actual = 0;
        for (int i = 0; i < ESTADOS.length; i++) if (ESTADOS[i].equals(p.estado)) actual = i;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.ges_cambiar_estado)
                .setSingleChoiceItems(getResources().getStringArray(R.array.ges_estados), actual, (dialogo, i) -> {
                    dialogo.dismiss();
                    String nuevo = ESTADOS[i];
                    hilo.execute(() -> {
                        int cambiados = PartnersDb.obtener(this).cambiarEstadoPedido(p.idPartner, p.numero, nuevo);
                        runOnUiThread(() -> {
                            if (isDestroyed()) return;
                            // 1 fila cambiada = bien; 0 = el pedido ya no existía
                            Toast.makeText(this, cambiados == 1
                                    ? getString(R.string.ges_estado_cambiado, p.numero, nuevo)
                                    : getString(R.string.ges_no_existe), Toast.LENGTH_SHORT).show();
                            cargar();
                        });
                    });
                })
                .setNegativeButton(R.string.menu_cancelar, null)
                .show();
    }

    // ---------- BAJA: eliminar ----------

    // Siempre se pide confirmación antes de borrar, porque no se puede deshacer.
    // Si se confirma: DELETE de pedido, líneas y jugadores en una transacción (PartnersDb).
    private void confirmarEliminar(PedidoGuardado p) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.ges_eliminar_titulo)
                .setMessage(getString(R.string.ges_eliminar_mensaje, p.numero))
                .setPositiveButton(R.string.ges_eliminar, (d, b) -> hilo.execute(() -> {
                    PartnersDb.obtener(this).eliminarPedido(p.idPartner, p.numero);
                    runOnUiThread(() -> {
                        if (isDestroyed()) return;
                        Toast.makeText(this, getString(R.string.ges_eliminado, p.numero), Toast.LENGTH_SHORT).show();
                        cargar();
                    });
                }))
                .setNegativeButton(R.string.menu_cancelar, null)
                .show();
    }

    // ---------- Formatos ----------

    // Céntimos -> "473,75 €" (formato de moneda español)
    private String euros(long centimos) {
        return NumberFormat.getCurrencyInstance(ES).format(centimos / 100.0);
    }

    // "2026-12-09" -> "09/12/2026". Si la fecha viene en otro formato (de la API), se deja tal cual
    private String fecha(String iso) {
        try {
            return LocalDate.parse(iso).format(DD_MM);
        } catch (DateTimeParseException e) {
            return iso;
        }
    }

    // Al cerrar la pantalla se cierra el hilo de fondo
    @Override protected void onDestroy() {
        hilo.shutdown();
        super.onDestroy();
    }
}
