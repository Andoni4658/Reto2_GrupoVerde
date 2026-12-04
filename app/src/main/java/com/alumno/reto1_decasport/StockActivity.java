package com.alumno.reto1_decasport;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StockActivity extends AppCompatActivity {

    private FilaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock);

        boolean esAdmin = RepositorioLocal.esAdmin(getIntent().getStringExtra("rol"));

        // Lista de productos (sin clic)
        RecyclerView rv = findViewById(R.id.rvStock);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FilaAdapter(new ArrayList<>(), null);
        rv.setAdapter(adapter);

        Spinner spAlmacen = findViewById(R.id.spAlmacen);

        // Al venir desde la ficha se abre el catálogo con el ID del club ya seleccionado.
        long idPartner = getIntent().getLongExtra(PartnerPantalla.ID, -1L);
        if (idPartner > 0) {
            TextView titulo = findViewById(R.id.tvTituloStock);
            titulo.setText("Catálogo · Nuevo pedido");
            TextView seleccionado = new TextView(this);
            seleccionado.setText("Partner: " + getIntent().getStringExtra("nombre_partner"));
            seleccionado.setTextSize(15);
            android.widget.LinearLayout contenedor = (android.widget.LinearLayout) titulo.getParent();
            contenedor.addView(seleccionado, contenedor.indexOfChild(titulo) + 1);
            spAlmacen.setVisibility(View.GONE);
            mostrarCatalogo();
        } else if (esAdmin) {
            // ADMIN: ve el stock por almacén y puede filtrar con el Spinner
            String[] opciones = {"Todos", "Almacén Irun", "Entrepôt Bayonne"};
            ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, opciones);
            adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spAlmacen.setAdapter(adaptador);

            // Cada vez que se elige un almacén, se repinta la lista
            spAlmacen.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    mostrarStock(opciones[position]);
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) { }
            });
        } else {
            // CLIENTE: ve un catálogo con precios, sin almacenes ni cantidades internas
            ((TextView) findViewById(R.id.tvTituloStock)).setText("Catálogo");
            spAlmacen.setVisibility(View.GONE);
            mostrarCatalogo();
        }

        findViewById(R.id.btnVolverStock).setOnClickListener(v -> finish());
    }

    // Vista del admin: producto, almacén y cantidad
    private void mostrarStock(String almacen) {
        List<Fila> filas = new ArrayList<>();
        for (Producto p : RepositorioLocal.productos) {
            if (almacen.equals("Todos") || p.almacen.equals(almacen)) {
                boolean bajo = p.cantidad < 10; // menos de 10 = stock bajo
                String derecha = bajo ? "Stock bajo · " + p.cantidad : p.cantidad + " uds";
                filas.add(new Fila(p.nombre, p.almacen, derecha, bajo));
            }
        }
        adapter.actualizar(filas);
    }

    // Vista del cliente: producto, precio y disponibilidad
    private void mostrarCatalogo() {
        List<Fila> filas = new ArrayList<>();
        for (Producto p : RepositorioLocal.productos) {
            String disponibilidad;
            boolean alerta = false;
            if (p.cantidad == 0) {
                disponibilidad = "Agotado";
                alerta = true;
            } else if (p.cantidad < 10) {
                disponibilidad = "Pocas unidades";
                alerta = true;
            } else {
                disponibilidad = "Disponible";
            }
            filas.add(new Fila(p.nombre,
                    String.format(Locale.getDefault(), "%.2f €", p.precio),
                    disponibilidad, alerta));
        }
        adapter.actualizar(filas);
    }
}