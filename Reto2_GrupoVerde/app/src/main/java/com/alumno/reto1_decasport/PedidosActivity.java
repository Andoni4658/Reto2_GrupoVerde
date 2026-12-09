package com.alumno.reto1_decasport;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PedidosActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedidos);

        boolean esAdmin = RepositorioLocal.esAdmin(getIntent().getStringExtra("rol"));

        // El admin ve todos los pedidos; el cliente solo los suyos
        List<Pedido> lista = esAdmin ? RepositorioLocal.pedidos : RepositorioLocal.pedidosDeCliente();
        ((TextView) findViewById(R.id.tvTituloPedidos)).setText(esAdmin ? "Pedidos" : "Mis pedidos");

        // Convertimos cada pedido en una fila de la lista
        List<Fila> filas = new ArrayList<>();
        for (Pedido p : lista) {
            String titulo = esAdmin ? p.numero + " · " + p.cliente : p.numero;
            filas.add(new Fila(titulo, p.estado,
                    String.format(Locale.getDefault(), "%.2f €", p.total), false));
        }

        RecyclerView rv = findViewById(R.id.rvPedidos);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new FilaAdapter(filas, null));

        findViewById(R.id.btnVolverPedidos).setOnClickListener(v -> finish());
    }
}