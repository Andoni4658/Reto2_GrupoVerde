package com.alumno.reto1_decasport;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout tilUsuario, tilPassword;
    private TextInputEditText etUsuario, etPassword;
    private MaterialButton btnEntrar, btnEntrarCliente;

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

        // ENTRAR COMO CLIENTE: acceso directo con el usuario de prueba "cliente"
        btnEntrarCliente.setOnClickListener(v -> entrar("cliente", "CLIENTE"));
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

        // Comprobación local (sin servidor). Devuelve el rol o null si no existe
        String rol = comprobarUsuario(usuario, pass);

        if (rol == null) {
            // Usuario o contraseña mal: avisamos con un Snackbar
            Snackbar.make(btnEntrar, "Usuario o contraseña incorrectos", Snackbar.LENGTH_LONG).show();
            return;
        }

        entrar(usuario, rol);
    }

    // Abre el menú pasando usuario y rol con un Bundle (extras)
    private void entrar(String usuario, String rol) {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.putExtra("usuario", usuario);
        intent.putExtra("rol", rol);
        startActivity(intent);
        finish();                                    // el login no se queda en la pila
    }

    // Usuarios de prueba guardados en la app (más adelante vendrán del servidor)
    private String comprobarUsuario(String usuario, String pass) {
        // Administrador genérico
        if (usuario.equals("admin") && pass.equals("admin")) return "ADMIN";

        // Cada administrador entra con su nombre en minúsculas (usuario y contraseña iguales)
        for (String nombre : RepositorioLocal.ADMINS) {
            String clave = nombre.toLowerCase();
            if (usuario.equalsIgnoreCase(clave) && pass.equals(clave)) return "ADMIN";
        }

        // Clientes
        if (usuario.equals("cliente") && pass.equals("cliente")) return "CLIENTE";
        if (usuario.equals("user") && pass.equals("user")) return "CLIENTE";
        return null;
    }
}