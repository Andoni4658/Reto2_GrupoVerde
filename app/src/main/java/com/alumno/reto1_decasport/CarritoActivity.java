package com.alumno.reto1_decasport;

import android.view.View;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

// PANTALLA 9: carrito. Aquí se revisa el pedido antes de confirmarlo: se cambian
// cantidades, se quitan líneas y se apuntan los jugadores de las camisetas.
public class CarritoActivity extends PedidoPantalla {
    private static final String[] TALLAS = {"XS", "S", "M", "L", "XL", "XXL"};

    private CarritoAdapter adaptador;
    private TextView tvVacio, tvLineasUds, tvTotal;
    private MaterialButton btnResumen;

    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_carrito);
        configurarCabecera("Carrito", vm.nombrePartner);
        ajustarBarras(findViewById(R.id.raizCarrito), findViewById(R.id.barraCarritoTotal));

        tvVacio = findViewById(R.id.tvCarritoVacio);
        tvLineasUds = findViewById(R.id.tvLineasUds);
        tvTotal = findViewById(R.id.tvTotalCarrito);
        btnResumen = findViewById(R.id.btnVerResumen);

        // El adaptador solo pinta; todas las acciones se resuelven aquí, sobre el ViewModel
        adaptador = new CarritoAdapter(new CarritoAdapter.Escucha() {
            @Override public void cambiarCantidad(LineaPedido linea, int delta) {
                if (!vm.cambiarCantidad(linea.producto.codigo, delta)) {
                    Toast.makeText(CarritoActivity.this,
                            "No hay más existencias de " + linea.producto.nombre, Toast.LENGTH_SHORT).show();
                }
                pintar(); // recalcula subtotales y total al momento
            }

            @Override public void quitar(LineaPedido linea) {
                vm.quitar(linea.producto.codigo);
                pintar();
            }

            @Override public void anadirJugador(LineaPedido linea) {
                mostrarDialogoJugador(linea);
            }

            @Override public void quitarJugador(LineaPedido linea, int posicion) {
                confirmarQuitarJugador(linea, posicion);
            }
        });
        RecyclerView lista = findViewById(R.id.rvCarrito);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adaptador);

        // ELEMENTO 4: ir al resumen. Esa pantalla es el siguiente paso del flujo (aún no existe).
        btnResumen.setOnClickListener(v -> Toast.makeText(this,
                "El resumen del pedido es la siguiente pantalla", Toast.LENGTH_SHORT).show());
        pintar();
    }

    // Repinta lista y totales a partir del ViewModel (que es quien guarda el carrito)
    private void pintar() {
        adaptador.actualizar(vm.lineas());
        int lineas = vm.numLineas();
        tvLineasUds.setText(lineas + (lineas == 1 ? " línea" : " líneas") + " · " + vm.totalUnidades() + " uds");
        tvTotal.setText(dinero(vm.totalCentimos()));
        tvVacio.setVisibility(lineas == 0 ? View.VISIBLE : View.GONE);
        btnResumen.setEnabled(lineas > 0);
    }

    // Diálogo para apuntar un jugador: nombre, talla y dorsal
    private void mostrarDialogoJugador(LineaPedido linea) {
        View formulario = getLayoutInflater().inflate(R.layout.dialog_jugador, null);
        EditText etNombre = formulario.findViewById(R.id.etJugadorNombre);
        EditText etDorsal = formulario.findViewById(R.id.etJugadorDorsal);
        Spinner spTalla = formulario.findViewById(R.id.spJugadorTalla);
        spTalla.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, TALLAS));
        spTalla.setSelection(2); // M por defecto

        AlertDialog dialogo = new MaterialAlertDialogBuilder(this)
                .setTitle("Añadir jugador")
                .setView(formulario)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Añadir", null) // el clic real se pone abajo (para validar)
                .create();
        dialogo.show();

        // Se sobrescribe el clic de "Añadir" para que el diálogo NO se cierre si hay un error
        dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String textoDorsal = etDorsal.getText().toString().trim();
            if (nombre.isEmpty()) {
                etNombre.setError("Escribe el nombre");
                return;
            }
            if (textoDorsal.isEmpty()) {
                etDorsal.setError("Escribe el dorsal");
                return;
            }
            int dorsal = Integer.parseInt(textoDorsal); // maxLength 2: siempre entre 0 y 99
            if (linea.dorsalUsado(dorsal)) {
                etDorsal.setError("Ese dorsal ya está cogido");
                return;
            }
            vm.anadirJugador(linea.producto.codigo,
                    new Jugador(nombre, (String) spTalla.getSelectedItem(), dorsal));
            dialogo.dismiss();
            pintar();
        });
    }

    // Pulsar un jugador de la lista pregunta si se quiere quitar
    private void confirmarQuitarJugador(LineaPedido linea, int posicion) {
        Jugador j = linea.jugadores.get(posicion);
        new MaterialAlertDialogBuilder(this)
                .setTitle("Quitar jugador")
                .setMessage("¿Quitar a " + j.nombre + " (dorsal " + j.dorsal + ")?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Quitar", (d, b) -> {
                    vm.quitarJugador(linea.producto.codigo, posicion);
                    pintar();
                }).show();
    }
}
