package com.alumno.reto1_decasport;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

// Pantalla "Informes" (solo admin): tarjetas con los números clave y alertas de stock
public class InformesActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_informes);

        // Tarjetas de resumen (valor, nombre, color de fondo, color del texto)
        GridLayout grid = findViewById(R.id.gridKpi);
        anadirTarjeta(grid, String.valueOf(RepositorioLocal.contarClientes("Cliente")),
                "Clientes", "#E8DEF8", "#4F378B");
        anadirTarjeta(grid, String.valueOf(RepositorioLocal.contarClientes("Oportunidad")),
                "Oportunidades", "#FFF0C2", "#5F4A00");
        anadirTarjeta(grid, String.valueOf(RepositorioLocal.unidadesTotales()),
                "Unidades en stock", "#D5E8D4", "#27500A");
        anadirTarjeta(grid, String.valueOf(RepositorioLocal.productosConStockBajo().size()),
                "Productos con stock bajo", "#F9DEDC", "#8C1D18");
        anadirTarjeta(grid, String.valueOf(RepositorioLocal.pedidosPendientes()),
                "Pedidos pendientes", "#FFF0C2", "#5F4A00");
        anadirTarjeta(grid, String.format("%.2f €", RepositorioLocal.totalPedidos()),
                "Total en pedidos", "#E8DEF8", "#4F378B");

        // Lista de alertas: productos con poco stock
        List<Fila> alertas = new ArrayList<>();
        for (Producto p : RepositorioLocal.productosConStockBajo()) {
            alertas.add(new Fila(p.nombre, p.almacen, p.cantidad + " uds", true));
        }
        if (alertas.isEmpty()) {
            alertas.add(new Fila("Todo el stock está en orden", "Sin alertas", "", false));
        }

        RecyclerView rv = findViewById(R.id.rvAlertas);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setNestedScrollingEnabled(false);   // el scroll lo hace la pantalla entera
        rv.setAdapter(new FilaAdapter(alertas, null));

        findViewById(R.id.btnVolverInformes).setOnClickListener(v -> finish());
    }

    // Crea una tarjeta (item_kpi.xml) y la mete en la cuadrícula
    private void anadirTarjeta(GridLayout grid, String valor, String etiqueta, String fondo, String texto) {
        View vista = getLayoutInflater().inflate(R.layout.item_kpi, grid, false);

        ((MaterialCardView) vista).setCardBackgroundColor(Color.parseColor(fondo));

        TextView tvValor = vista.findViewById(R.id.tvKpiValor);
        tvValor.setText(valor);
        tvValor.setTextColor(Color.parseColor(texto));

        TextView tvEtiqueta = vista.findViewById(R.id.tvKpiEtiqueta);
        tvEtiqueta.setText(etiqueta);
        tvEtiqueta.setTextColor(Color.parseColor(texto));

        grid.addView(vista);
    }
}