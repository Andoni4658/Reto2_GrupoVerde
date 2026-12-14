package com.alumno.reto1_decasport;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilUsuario, tilPassword;
    private TextInputEditText etUsuario, etPassword;
    private MaterialButton btnEntrar, btnEntrarCliente;
    // Hilo de fondo para la consulta a SQLite: nunca se consulta la base de datos en el
    // hilo principal, porque mientras tanto la pantalla se quedaría congelada
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Enlazamos las vistas del XML con las variables
        tilUsuario = findViewById(R.id.tilUsuario);
        tilPassword = findViewById(R.id.tilPassword);
        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        btnEntrar = findViewById(R.id.btnEntrar);
        btnEntrarCliente = findViewById(R.id.btnEntrarCliente);

        // ENTRAR: valida y comprueba lo que hay escrito en los campos
        btnEntrar.setOnClickListener(v -> intentarLogin());

        // ENTRAR COMO CLIENTE: se quita. El enunciado dice que en la app "solo pueden
        // conectarse los comerciales", así que el acceso de cliente del Reto 1 ya no vale.
        // Se oculta (GONE) en vez de borrar el botón del XML para no tocar el diseño.
        btnEntrarCliente.setVisibility(View.GONE);
    }

    private void intentarLogin() {
        String usuario = etUsuario.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();

        // Validación: si falta algo, mostramos el error en el propio campo
        boolean valido = true;
        if (usuario.isEmpty()) { tilUsuario.setError(getString(R.string.err_usuario)); valido = false; }
        else tilUsuario.setError(null);
        if (pass.isEmpty()) { tilPassword.setError(getString(R.string.err_password)); valido = false; }
        else tilPassword.setError(null);
        if (!valido) return;

        // Comprobación contra la tabla comerciales de SQLite (PartnersDb.comprobarComercial).
        // 1) Se desactiva el botón para que no se pueda pulsar dos veces mientras comprueba.
        // 2) La consulta va en el hilo de fondo.
        // 3) Con runOnUiThread se vuelve al hilo principal para enseñar el error o entrar.
        btnEntrar.setEnabled(false);
        hilo.execute(() -> {
            String comercial = PartnersDb.obtener(this).comprobarComercial(usuario, pass);
            runOnUiThread(() -> {
                if (isDestroyed()) return; // si se ha cerrado la pantalla, no hacemos nada
                btnEntrar.setEnabled(true);
                if (comercial == null) {
                    // Usuario o contraseña mal: avisamos con un Snackbar (texto en strings.xml)
                    Snackbar.make(btnEntrar, R.string.err_login, Snackbar.LENGTH_LONG).show();
                    return;
                }
                // Todos los que están en la tabla son comerciales: el menú los trata como ADMIN
                // (es el rol que ya usaba MenuActivity para enseñar las 4 opciones)
                entrar(comercial, "ADMIN");
            });
        });
    }

    // Abre el menú pasando usuario y rol con un Bundle (extras)
    private void entrar(String usuario, String rol) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra("usuario", usuario);
        intent.putExtra("rol", rol);
        startActivity(intent);
        finish();                                    // el login no se queda en la pila
    }

    // Al cerrar la pantalla se cierra el hilo de fondo
    @Override
    protected void onDestroy() {
        hilo.shutdown();
        super.onDestroy();
    }
}
