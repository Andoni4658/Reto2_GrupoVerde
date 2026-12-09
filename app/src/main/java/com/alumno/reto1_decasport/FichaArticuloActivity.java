package com.alumno.reto1_decasport;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// PANTALLA 8: ficha del artículo. Detalle de un producto para enseñárselo al club
// y elegir cuántas unidades se piden.
public class FichaArticuloActivity extends PedidoPantalla {
    static final String CODIGO = "codigo_articulo"; // clave del Intent: qué artículo abrir

    private final ExecutorService hilo = Executors.newSingleThreadExecutor(); // lectura de SQLite
    private ProductoCatalogo producto;  // null hasta que SQLite responde
    private int cantidad;               // unidades elegidas en el selector

    private TextView tvCantidad, tvDisponibles;
    private MaterialButton btnMenos, btnMas, btnAnadir;

    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_ficha_articulo);
        ajustarBarras(findViewById(R.id.raizFicha), findViewById(R.id.barraFicha));

        // La cabecera muestra el código (CAM-001) y no lleva subtítulo
        String codigo = getIntent().getStringExtra(CODIGO);
        configurarCabecera(codigo == null ? "" : codigo, "");

        tvCantidad = findViewById(R.id.tvCantidad);
        tvDisponibles = findViewById(R.id.tvDisponibles);
        btnMenos = findViewById(R.id.btnMenos);
        btnMas = findViewById(R.id.btnMas);
        btnAnadir = findViewById(R.id.btnAnadirPedido);

        // Si se gira el móvil, recuperamos la cantidad que el usuario ya había elegido
        cantidad = estado == null ? 0 : estado.getInt("cantidad", 0);

        // Hasta tener el producto, todo desactivado
        btnMenos.setEnabled(false);
        btnMas.setEnabled(false);
        btnAnadir.setEnabled(false);

        // Lee el artículo de SQLite en un hilo de fondo (la base de datos no se toca en el principal)
        hilo.execute(() -> {
            ProductoCatalogo p = CatalogoDb.obtener(this).buscar(codigo == null ? "" : codigo);
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) return; // la pantalla ya se cerró
                if (p == null) {
                    Toast.makeText(this, "No se encuentra el artículo", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                mostrar(p);
            });
        });
    }

    // Pinta los datos del producto y deja listos los botones
    private void mostrar(ProductoCatalogo p) {
        producto = p;

        // ELEMENTO 1: imagen grande (se descarga aparte)
        ImagenCargador.cargar((ImageView) findViewById(R.id.ivFicha),
                (TextView) findViewById(R.id.tvHuecoFicha), p.imagenUrl);

        // ELEMENTO 2: tipo · código, nombre, precio de venta y existencias
        ((TextView) findViewById(R.id.tvTipoCodigo)).setText(p.categoria + " · " + p.codigo);
        ((TextView) findViewById(R.id.tvNombreFicha)).setText(p.nombre);
        ((TextView) findViewById(R.id.tvPrecioFicha)).setText(dinero(p.precioCentimos));
        tvDisponibles.setText(p.existencias == 0 ? "Agotado" : p.existencias + " uds disponibles");
        tvDisponibles.setTextColor(getColor(p.existencias == 0 ? R.color.ped_rojo : R.color.ped_verde));

        // ELEMENTO 4: el aviso de jugadores solo aparece en camisetas
        findViewById(R.id.cajaAvisoJugadores).setVisibility(p.admiteJugadores() ? View.VISIBLE : View.GONE);

        // Cantidad inicial: la que se eligió antes del giro, o la que ya había en el carrito, o 1
        if (cantidad <= 0) {
            LineaPedido existente = vm.lineaDe(p.codigo);
            cantidad = existente != null ? existente.cantidad : 1;
        }
        cantidad = Math.min(cantidad, p.existencias); // sin existencias queda en 0

        // ELEMENTO 3: botones - y +. No dejan pasar de las existencias ni bajar de 1.
        btnMenos.setOnClickListener(v -> {
            if (cantidad > 1) { cantidad--; pintarCantidad(); }
        });
        btnMas.setOnClickListener(v -> {
            if (cantidad < producto.existencias) { cantidad++; pintarCantidad(); }
        });

        // ELEMENTO 5: crea o actualiza la línea en el ViewModel y vuelve al catálogo
        btnAnadir.setOnClickListener(v -> {
            vm.fijarCantidad(producto, cantidad);
            Toast.makeText(this, "Añadido al pedido", Toast.LENGTH_SHORT).show();
            finish();
        });
        pintarCantidad();
    }

    // Actualiza el número, el estado de los botones y el importe del botón inferior
    private void pintarCantidad() {
        tvCantidad.setText(String.valueOf(cantidad));
        btnMenos.setEnabled(cantidad > 1);
        btnMas.setEnabled(cantidad < producto.existencias);
        btnAnadir.setEnabled(cantidad > 0);
        // Importe = precio x cantidad; si ya estaba en el carrito el texto cambia a "Actualizar"
        String verbo = vm.lineaDe(producto.codigo) == null ? "Añadir al pedido" : "Actualizar pedido";
        btnAnadir.setText(verbo + " · " + dinero(producto.precioCentimos * cantidad));
    }

    @Override protected void onSaveInstanceState(Bundle datos) {
        datos.putInt("cantidad", cantidad); // para no perder la cantidad al girar
        super.onSaveInstanceState(datos);
    }

    @Override protected void onDestroy() {
        hilo.shutdown();
        super.onDestroy();
    }
}
