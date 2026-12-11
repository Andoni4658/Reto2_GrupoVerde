package com.alumno.reto1_decasport;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

// Pantalla "Usuarios y permisos" (solo admin): lista de perfiles con su rol
public class UsuariosActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_usuarios);

        List<Fila> filas = new ArrayList<>();

        // Los administradores (con foto de perfil y el rol en morado)
        for (String nombre : RepositorioLocal.ADMINS) {
            filas.add(new Fila(nombre,
                    "Acceso total · usuario: " + nombre.toLowerCase(),
                    "ADMIN", false, true, "#4F378B"));
        }

        // El cliente de prueba (rol en verde)
        filas.add(new Fila(RepositorioLocal.CLIENTE_ACTUAL,
                "Perfil, catálogo y pedidos · usuario: cliente",
                "CLIENTE", false, true, "#3B6D11"));

        RecyclerView rv = findViewById(R.id.rvUsuarios);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(new FilaAdapter(filas, null));

        findViewById(R.id.btnVolverUsuarios).setOnClickListener(v -> finish());
    }
}