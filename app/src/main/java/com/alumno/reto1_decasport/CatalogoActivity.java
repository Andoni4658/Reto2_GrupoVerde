package com.alumno.reto1_decasport;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// PANTALLA 7: catálogo del pedido. Primer paso: se ve el partner, el comercial y la fecha,
// y debajo los productos agrupados por tipo, con filtro y barra del carrito.
public class CatalogoActivity extends PedidoPantalla {
    private CatalogoAdapter adaptador;
    private LinearLayout filtros;       // contenedor de los chips
    private TextView tvVacio, tvResumen, tvTotal;
    private MaterialButton btnVerCarrito;

    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_catalogo);

        // --- Datos que llegan de la ficha del partner (DetallePartnerActivity) ---
        // estado == null: la pantalla se abre por primera vez -> pedido nuevo.
        // estado != null: es un giro del móvil -> se conserva el carrito del ViewModel.
        // (idPartner == -1 cubre el caso raro de que Android haya matado la app y la restaure.)
        if (estado == null || vm.idPartner == -1) {
            vm.iniciar(getIntent().getLongExtra(PartnerPantalla.ID, -1L),
                    getIntent().getStringExtra("nombre_partner"),
                    conMayuscula(getIntent().getStringExtra(PartnerPantalla.USUARIO)));
        }

        // --- Cabecera: "Nuevo pedido" y debajo Club · Comercial · fecha de hoy ---
        String fecha = vm.fecha.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String subtitulo = vm.nombrePartner
                + (vm.comercial.isEmpty() ? "" : " · " + vm.comercial)
                + " · " + fecha;
        configurarCabecera("Nuevo pedido", subtitulo);

        // --- Referencias a las vistas del layout ---
        filtros = findViewById(R.id.filtrosCategoria);
        tvVacio = findViewById(R.id.tvVacioCatalogo);
        tvResumen = findViewById(R.id.tvResumenBarra);
        tvTotal = findViewById(R.id.tvTotalBarra);
        btnVerCarrito = findViewById(R.id.btnVerCarrito);
        ajustarBarras(findViewById(R.id.raizCatalogo), findViewById(R.id.barraCarrito));

        // --- Lista: el adaptador avisa de qué producto se pulsa ---
        adaptador = new CatalogoAdapter(new CatalogoAdapter.Escucha() {
            @Override public void abrir(ProductoCatalogo p) {
                // Pulsar la fila abre la ficha, pasándole solo el código del artículo
                startActivity(new Intent(CatalogoActivity.this, FichaArticuloActivity.class)
                        .putExtra(FichaArticuloActivity.CODIGO, p.codigo));
            }

            @Override public void anadir(ProductoCatalogo p) {
                // El botón + suma 1 unidad directamente al carrito
                if (vm.sumarUno(p)) pintarBarra();
                else Toast.makeText(CatalogoActivity.this,
                        "No quedan más existencias de " + p.nombre, Toast.LENGTH_SHORT).show();
            }
        });
        RecyclerView lista = findViewById(R.id.rvCatalogo);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adaptador);

        // --- Observadores: cuando el ViewModel carga datos, la pantalla se repinta sola ---
        vm.categorias.observe(this, c -> pintarFiltros());
        vm.catalogo.observe(this, c -> pintarLista());
        if (estado == null || vm.catalogo.getValue() == null) {
            // Lee SQLite y, si toca (nueva semana), descarga GET /productos y /categorias
            vm.cargarCatalogo(this, getString(R.string.partners_api_base));
        }

        // --- Barra inferior: ir al carrito (solo si hay algo en él) ---
        btnVerCarrito.setOnClickListener(v -> {
            if (vm.numLineas() == 0) {
                Toast.makeText(this, "Añade algún artículo al pedido", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, CarritoActivity.class));
            }
        });
        pintarFiltros();
        pintarLista();
        pintarBarra();
    }

    // Al volver de la ficha o del carrito, el total puede haber cambiado
    @Override protected void onResume() {
        super.onResume();
        pintarBarra();
    }

    // ELEMENTO 1: chips "Todo" + una por categoría. El elegido se ve en azul fuerte.
    private void pintarFiltros() {
        filtros.removeAllViews();
        filtros.addView(crearChip("Todo", null));
        List<String> categorias = vm.categorias.getValue();
        if (categorias == null) return;
        for (String nombre : categorias) filtros.addView(crearChip(nombre, nombre));
    }

    // categoria == null significa "Todo"
    private TextView crearChip(String texto, String categoria) {
        boolean activo = categoria == null ? vm.categoriaElegida == null
                : categoria.equals(vm.categoriaElegida);
        TextView chip = new TextView(this);
        chip.setText(texto);
        chip.setTextSize(15);
        chip.setPadding(dp(18), dp(10), dp(18), dp(10));
        chip.setBackgroundResource(activo ? R.drawable.bg_chip_activo : R.drawable.bg_chip);
        chip.setTextColor(getColor(activo ? R.color.white : R.color.ped_texto));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.setMarginEnd(dp(8)); // separación entre chips
        chip.setLayoutParams(params);
        chip.setOnClickListener(v -> {
            vm.categoriaElegida = categoria; // se guarda en el ViewModel: sobrevive al giro
            pintarFiltros();
            pintarLista();
        });
        return chip;
    }

    // ELEMENTO 2: productos agrupados por categoría, aplicando el filtro elegido
    private void pintarLista() {
        List<ProductoCatalogo> todos = vm.catalogo.getValue();
        if (todos == null) { // aún no ha llegado nada de SQLite
            tvVacio.setText("Cargando catálogo…");
            tvVacio.setVisibility(View.VISIBLE);
            return;
        }
        List<ProductoCatalogo> visibles = new ArrayList<>();
        for (ProductoCatalogo p : todos) {
            if (vm.categoriaElegida == null || vm.categoriaElegida.equals(p.categoria)) visibles.add(p);
        }
        adaptador.actualizar(visibles);
        tvVacio.setText("No hay productos en esta categoría.");
        tvVacio.setVisibility(visibles.isEmpty() ? View.VISIBLE : View.GONE);
    }

    // ELEMENTO 3: "2 artículos · 20 uds" y el total acumulado
    private void pintarBarra() {
        int lineas = vm.numLineas();
        tvResumen.setText(lineas + (lineas == 1 ? " artículo" : " artículos")
                + " · " + vm.totalUnidades() + " uds");
        tvTotal.setText(dinero(vm.totalCentimos()));
    }

    // "marko" -> "Marko" (el usuario del login viene en minúsculas)
    private String conMayuscula(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}
