package com.alumno.reto1_decasport;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AnadirClienteActivity extends AppCompatActivity {

    private TextInputLayout tilNombre, tilEmail;
    private TextInputEditText etNombre, etEmail;
    private Spinner spTipo;
    private MaterialButton btnGuardar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_anadir_cliente);

        tilNombre = findViewById(R.id.tilNombre);
        tilEmail = findViewById(R.id.tilEmail);
        etNombre = findViewById(R.id.etNombre);
        etEmail = findViewById(R.id.etEmail);
        spTipo = findViewById(R.id.spTipo);
        btnGuardar = findViewById(R.id.btnGuardar);

        // Spinner con los tipos posibles
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{"Cliente", "Oportunidad"});
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTipo.setAdapter(adaptador);

        // Validación en tiempo real: se comprueba mientras se escribe
        etNombre.addTextChangedListener(vigilar(() -> validarNombre()));
        etEmail.addTextChangedListener(vigilar(() -> validarEmail()));

        btnGuardar.setOnClickListener(v -> {
            boolean ok = validarNombre();
            ok = validarEmail() && ok;          // así salen los dos errores a la vez
            if (!ok) return;

            btnGuardar.setEnabled(false);       // evita la doble pulsación
            RepositorioLocal.anadirCliente(
                    etNombre.getText().toString().trim(),
                    etEmail.getText().toString().trim(),
                    spTipo.getSelectedItem().toString());
            Toast.makeText(this, "Cliente guardado", Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.btnCancelar).setOnClickListener(v -> finish());
    }

    // Comprueba el nombre y muestra el error en el propio campo
    private boolean validarNombre() {
        String nombre = etNombre.getText().toString().trim();
        if (nombre.isEmpty()) {
            tilNombre.setError("Escribe el nombre");
            return false;
        }
        tilNombre.setError(null);
        return true;
    }

    // Comprueba que el email no esté vacío y tenga formato correcto
    private boolean validarEmail() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            tilEmail.setError("Escribe el email");
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Email no válido");
            return false;
        }
        tilEmail.setError(null);
        return true;
    }

    // Crea un TextWatcher que ejecuta una acción cada vez que cambia el texto
    private TextWatcher vigilar(Runnable accion) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { accion.run(); }
        };
    }
}