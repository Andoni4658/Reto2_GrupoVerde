package com.alumno.reto1_decasport;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// PANTALLA 10: resumen y confirmación. Última pantalla del pedido: se ve todo junto
// (cabecera, líneas y total) y SOLO al pulsar "Confirmar" se guarda en SQLite.
// Hereda de PedidoPantalla, así comparte el MISMO PedidoViewModel (vm) que el catálogo,
// la ficha y el carrito: por eso aquí ya están el partner, el comercial, la fecha y las líneas.
// Textos en strings_pantallas_10_12.xml y medidas en dimens_pantallas_10_12.xml.
public class ResumenPedidoActivity extends PedidoPantalla {
    private final ExecutorService hilo = Executors.newSingleThreadExecutor(); // SQLite fuera del hilo principal
    private TextView tvNumero;            // "Pedido nº 1002"
    private MaterialButton btnConfirmar;  // se desactiva mientras se guarda
    private boolean guardando;            // evita guardar dos veces si se pulsa rápido

    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_resumen_pedido);
        configurarCabecera(getString(R.string.res_titulo), vm.nombrePartner);
        ajustarBarras(findViewById(R.id.raizResumen), findViewById(R.id.barraResumen));

        // Si el carrito está vacío (p. ej. Android cerró la app), no hay nada que resumir
        if (vm.numLineas() == 0 || vm.idPartner <= 0) {
            Toast.makeText(this, R.string.res_sin_pedido, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvNumero = findViewById(R.id.tvNumeroPedido);
        btnConfirmar = findViewById(R.id.btnConfirmarPedido);

        // --- ELEMENTO 1: cabecera. Fecha, comercial y partner vienen del ViewModel ---
        String fecha = vm.fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")); // fecha del sistema
        ((TextView) findViewById(R.id.tvDatosPedido)).setText(getString(R.string.res_datos,
                fecha, comercialConNumero(), getString(R.string.res_delegacion), vm.nombrePartner));

        // El número de pedido se lee de SQLite en un hilo de fondo (la base de datos no se
        // toca en el principal). Mientras tanto se ve "Pedido nº …"
        hilo.execute(() -> {
            String numero = PartnersDb.obtener(this).siguienteNumeroPedido();
            runOnUiThread(() -> { // volvemos al hilo principal para tocar la pantalla
                if (!isDestroyed()) tvNumero.setText(getString(R.string.res_numero, numero));
            });
        });

        // --- ELEMENTOS 2 y 3: líneas del pedido y total ---
        pintarLineas(vm.lineas());
        ((TextView) findViewById(R.id.tvTotalResumen)).setText(dinero(vm.totalCentimos()));

        // --- ELEMENTO 4: confirmar o volver al carrito ---
        btnConfirmar.setOnClickListener(v -> confirmar());
        findViewById(R.id.btnVolverCarrito).setOnClickListener(v -> finish()); // el carrito sigue debajo
    }

    // ELEMENTO 2: una fila por línea con código, cantidad, precio e importe (precio × cantidad).
    // Debajo, en pequeño, el nombre del artículo y sus jugadores si los tiene.
    // Las filas se crean desde Java porque su número depende de lo que haya en el carrito.
    private void pintarLineas(List<LineaPedido> lineas) {
        LinearLayout tabla = findViewById(R.id.tablaLineas);
        int arriba = getResources().getDimensionPixelSize(R.dimen.p10_fila_arriba); // dimens.xml -> píxeles
        int abajo = getResources().getDimensionPixelSize(R.dimen.p10_fila_abajo);
        for (LineaPedido l : lineas) {
            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setPadding(0, arriba, 0, abajo);
            // Mismos pesos que los títulos de la tabla en el XML, así las columnas quedan alineadas
            fila.addView(celda(l.producto.codigo, 1.4f, Gravity.START, true));
            fila.addView(celda(Integer.toString(l.cantidad), 0.8f, Gravity.END, false));
            fila.addView(celda(numero(l.producto.precioCentimos), 1f, Gravity.END, false));
            fila.addView(celda(numero(l.subtotalCentimos()), 1.2f, Gravity.END, true));
            tabla.addView(fila);

            // Línea pequeña de debajo: "Camiseta equipación" y, si hay, "Jugadores: Aitor (M, 7) · ..."
            TextView nombre = new TextView(this);
            String texto = l.producto.nombre;
            if (!l.jugadores.isEmpty()) texto += "\n" + getString(R.string.res_jugadores, jugadores(l));
            nombre.setText(texto);
            nombre.setTextColor(getColor(R.color.ped_gris));
            nombre.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.p10_texto_pequeno));
            nombre.setPadding(0, 0, 0, abajo);
            tabla.addView(nombre);
        }
    }

    // Crea una celda de la tabla. peso = ancho relativo de la columna (layout_weight).
    private TextView celda(String texto, float peso, int gravedad, boolean negrita) {
        TextView t = new TextView(this);
        t.setText(texto);
        // COMPLEX_UNIT_PX porque getDimension ya devuelve el tamaño en píxeles
        t.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.p10_texto_normal));
        t.setTextColor(getColor(R.color.ped_texto));
        t.setGravity(gravedad); // START = izquierda (código); END = derecha (números)
        if (negrita) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, peso));
        return t;
    }

    // Lista de jugadores de una línea: "Aitor (M, 7) · Jon (L, 9)"
    private String jugadores(LineaPedido l) {
        List<String> partes = new ArrayList<>();
        for (Jugador j : l.jugadores) {
            partes.add(getString(R.string.res_jugador, j.nombre, j.talla, j.dorsal));
        }
        return String.join(getString(R.string.res_separador), partes); // las une con " · "
    }

    // 2495 céntimos -> "24,95" (en la tabla va sin el símbolo €, como en el mockup)
    private String numero(long centimos) {
        NumberFormat f = NumberFormat.getNumberInstance(new Locale("es", "ES")); // coma decimal
        f.setMinimumFractionDigits(2); // siempre 2 decimales: 99,50 y no 99,5
        f.setMaximumFractionDigits(2);
        return f.format(centimos / 100.0);
    }

    // "Marko (nº 1)": el número es su posición en la lista de comerciales
    // (el mismo cálculo que hace el menú para "Comercial nº X")
    private String comercialConNumero() {
        for (int i = 0; i < RepositorioLocal.ADMINS.length; i++) {
            if (RepositorioLocal.ADMINS[i].equalsIgnoreCase(vm.comercial)) {
                return getString(R.string.res_comercial_numero, vm.comercial, i + 1);
            }
        }
        return vm.comercial.isEmpty() ? getString(R.string.sin_dato) : vm.comercial; // admin genérico
    }

    // ELEMENTO 4: guarda el pedido en segundo plano. Al acabar: vacía el ViewModel y vuelve al menú.
    private void confirmar() {
        if (guardando) return;
        guardando = true;
        btnConfirmar.setEnabled(false);
        // Copiamos los datos ahora, en el hilo principal, antes de pasarlos al hilo de fondo
        long idPartner = vm.idPartner;
        String comercial = vm.comercial;
        List<LineaPedido> lineas = vm.lineas();
        long total = vm.totalCentimos();
        hilo.execute(() -> {
            try {
                // INSERT en pedidos, lineas_pedido y jugadores dentro de UNA transacción
                // (ver PartnersDb.guardarPedido): o se guarda todo o no se guarda nada
                String numero = PartnersDb.obtener(this)
                        .guardarPedido(idPartner, comercial, vm.fecha, lineas, total);
                runOnUiThread(() -> terminar(numero));
            } catch (RuntimeException e) {
                // Si falla, el pedido sigue en el ViewModel y se puede volver a intentar
                runOnUiThread(() -> {
                    if (isDestroyed()) return; // la pantalla ya se cerró
                    guardando = false;
                    btnConfirmar.setEnabled(true);
                    Toast.makeText(this, R.string.res_error, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    // Pedido guardado: se vacía el carrito y se vuelve al menú con un aviso
    private void terminar(String numero) {
        vm.vaciar(); // el siguiente pedido empieza de cero
        Toast.makeText(this, getString(R.string.res_guardado, numero), Toast.LENGTH_LONG).show();
        // CLEAR_TOP + SINGLE_TOP: vuelve al menú que ya estaba abierto y cierra todo lo de encima
        // (partners, ficha, catálogo, carrito y este resumen). Así "atrás" no vuelve al pedido.
        Intent menu = new Intent(this, MenuActivity.class);
        menu.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(menu);
        finish();
    }

    // Se llama al cerrar la pantalla: cerramos el hilo de trabajo
    @Override protected void onDestroy() {
        hilo.shutdown();
        super.onDestroy();
    }
}
