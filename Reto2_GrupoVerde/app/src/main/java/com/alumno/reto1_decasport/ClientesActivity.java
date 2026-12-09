package com.alumno.reto1_decasport;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ClientesActivity extends AppCompatActivity {

    private ClientesViewModel vm;
    private FilaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clientes);

        // El ViewModel sobrevive a los giros de pantalla
        vm = new ViewModelProvider(this).get(ClientesViewModel.class);
        boolean esAdmin = RepositorioLocal.esAdmin(getIntent().getStringExtra("rol"));

        // Lista de clientes (RecyclerView)
        RecyclerView rv = findViewById(R.id.rvClientes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FilaAdapter(vm.obtenerFilas(), posicion -> abrirDetalle(posicion));
        rv.setAdapter(adapter);

        // Buscador: filtra la lista según se escribe
        TextInputEditText etBuscar = findViewById(R.id.etBuscar);
        etBuscar.setText(vm.filtro); // recupera lo escrito si se giró el móvil
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override
            public void afterTextChanged(Editable s) {
                vm.filtro = s.toString();
                adapter.actualizar(vm.obtenerFilas());
            }
        });

        // Botón añadir: solo lo ve el admin
        MaterialButton btnAnadir = findViewById(R.id.btnAnadir);
        if (esAdmin) {
            btnAnadir.setOnClickListener(v ->
                    startActivity(new Intent(this, AnadirClienteActivity.class)));
        } else {
            btnAnadir.setVisibility(View.GONE);
        }

        findViewById(R.id.btnVolverClientes).setOnClickListener(v -> finish());
    }

    // Al volver de "Añadir cliente", repintamos la lista con el nuevo
    @Override
    protected void onResume() {
        super.onResume();
        adapter.actualizar(vm.obtenerFilas());
    }

    // Abre el detalle del cliente pulsado pasando los datos con un Bundle
    private void abrirDetalle(int posicion) {
        if (posicion < 0 || posicion >= vm.visibles.size()) return;
        Cliente c = vm.visibles.get(posicion);

        Bundle datos = new Bundle();
        datos.putString("nombre", c.nombre);
        datos.putString("email", c.email);
        datos.putString("tipo", c.tipo);

        Intent intent = new Intent(this, DetalleClienteActivity.class);
        intent.putExtras(datos);
        startActivity(intent);
    }
}