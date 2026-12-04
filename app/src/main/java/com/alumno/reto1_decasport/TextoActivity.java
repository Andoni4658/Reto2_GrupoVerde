package com.alumno.reto1_decasport;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

// Pantalla simple que enseña un título y un texto (usuarios e informes)
public class TextoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_texto);

        ((TextView) findViewById(R.id.tvTituloTexto)).setText(getIntent().getStringExtra("titulo"));
        ((TextView) findViewById(R.id.tvTexto)).setText(getIntent().getStringExtra("texto"));

        findViewById(R.id.btnVolverTexto).setOnClickListener(v -> finish());
    }
}