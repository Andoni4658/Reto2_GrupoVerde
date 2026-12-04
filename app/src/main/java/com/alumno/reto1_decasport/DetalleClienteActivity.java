package com.alumno.reto1_decasport;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class DetalleClienteActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_cliente);

        TextView tvTitulo = findViewById(R.id.tvTituloDetalle);
        TextView tvResumen = findViewById(R.id.tvDetResumen);
        MaterialButton btnEmail = findViewById(R.id.btnEmail);

        // Recogemos el Bundle que mandó la pantalla anterior
        Bundle datos = getIntent().getExtras();
        if (datos != null) {
            String nombre = datos.getString("nombre");
            String email = datos.getString("email");
            boolean modoPerfil = datos.getBoolean("modoPerfil", false);
            String resumen = datos.getString("resumen", "");

            ((TextView) findViewById(R.id.tvDetNombre)).setText(nombre);
            ((TextView) findViewById(R.id.tvDetEmail)).setText(email);
            ((TextView) findViewById(R.id.tvDetTipo)).setText("Tipo: " + datos.getString("tipo"));

            // Si es el perfil del cliente: título propio y sin botón de email
            tvTitulo.setText(modoPerfil ? "Mi perfil" : "Detalle de cliente");
            btnEmail.setVisibility(modoPerfil ? View.GONE : View.VISIBLE);

            // Resumen (pedidos y total): solo si viene
            if (resumen.isEmpty()) {
                tvResumen.setVisibility(View.GONE);
            } else {
                tvResumen.setText(resumen);
            }

            // Botón de email: abre la app de correo del móvil (Intent implícito)
            btnEmail.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:" + email));
                intent.putExtra(Intent.EXTRA_SUBJECT, "DecaSport");
                try {
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this, "No hay ninguna app de correo", Toast.LENGTH_SHORT).show();
                }
            });
        }

        findViewById(R.id.btnVolverDetalle).setOnClickListener(v -> finish());
    }
}