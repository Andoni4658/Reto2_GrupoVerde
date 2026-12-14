package com.alumno.reto1_decasport;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

abstract class PartnerPantalla extends AppCompatActivity {
    static final String ID = "id_partner";
    static final String USUARIO = "usuario";
    // Colores de estas pantallas. Antes estaban escritos aquí con Color.rgb(...); ahora se leen
    // de res/values/colors_partners.xml en onCreate(). No pueden ser "static final" porque para
    // leer un recurso hace falta el Context (la Activity), que solo existe cuando se crea la pantalla.
    // Las subclases (lista, detalle y formulario) llaman primero a super.onCreate(), así que
    // cuando construyen su interfaz los colores ya están cargados.
    int AZUL, OSCURO, GRIS, ROJO, NARANJA, BORDE, BLANCO, SUBTITULO, VERDE_SYNC;
    LinearLayout raiz, cuerpo;
    TextView titulo, subtitulo;

    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        AZUL = ContextCompat.getColor(this, R.color.par_azul);
        OSCURO = ContextCompat.getColor(this, R.color.par_oscuro);
        GRIS = ContextCompat.getColor(this, R.color.par_gris);
        ROJO = ContextCompat.getColor(this, R.color.par_rojo);
        NARANJA = ContextCompat.getColor(this, R.color.par_naranja);
        BORDE = ContextCompat.getColor(this, R.color.par_borde);
        BLANCO = ContextCompat.getColor(this, R.color.par_blanco);
        SUBTITULO = ContextCompat.getColor(this, R.color.par_subtitulo);
        VERDE_SYNC = ContextCompat.getColor(this, R.color.par_verde_sync);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView()).setAppearanceLightNavigationBars(true);
    }

    // Se construye la cabecera azul y se reserva espacio para las barras y el teclado.
    void crearPantalla(String principal, String secundario) {
        raiz = columna();
        raiz.setBackgroundColor(AZUL);
        LinearLayout cabecera = new LinearLayout(this);
        cabecera.setGravity(Gravity.CENTER_VERTICAL);
        cabecera.setPadding(dp(8), dp(6), dp(16), dp(6));
        raiz.addView(cabecera, new LinearLayout.LayoutParams(-1, dp(64)));
        android.widget.ImageButton volver = new android.widget.ImageButton(this);
        volver.setImageResource(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        volver.setImageTintList(ColorStateList.valueOf(BLANCO));
        volver.setBackgroundColor(Color.TRANSPARENT);
        volver.setContentDescription(getString(R.string.par_volver));
        volver.setOnClickListener(v -> finish());
        cabecera.addView(volver, new LinearLayout.LayoutParams(dp(48), -1));
        LinearLayout textos = columna();
        textos.setGravity(Gravity.CENTER_VERTICAL);
        cabecera.addView(textos, new LinearLayout.LayoutParams(0, -1, 1));
        titulo = texto(principal, 21, BLANCO, true);
        titulo.setMaxLines(2);
        textos.addView(titulo);
        subtitulo = texto(secundario, 13, SUBTITULO, false);
        textos.addView(subtitulo);
        ponerSubtitulo(secundario);

        cuerpo = columna();
        cuerpo.setBackgroundColor(BLANCO);
        raiz.addView(cuerpo, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(raiz);
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            androidx.core.graphics.Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int teclado = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            raiz.setPadding(barras.left, barras.top, barras.right, 0);
            cuerpo.setPadding(0, 0, 0, Math.max(barras.bottom, teclado));
            return insets;
        });
        ViewCompat.requestApplyInsets(raiz);
    }

    // Oculta el espacio del subtítulo en pantallas que no lo necesitan.
    void ponerSubtitulo(String texto) {
        subtitulo.setText(texto);
        subtitulo.setVisibility(texto.isEmpty() ? View.GONE : View.VISIBLE);
    }

    LinearLayout columna() {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        return v;
    }

    TextView texto(String texto, int tamano, int color, boolean negrita) {
        TextView v = new TextView(this);
        v.setText(texto);
        v.setTextColor(color);
        v.setTextSize(tamano);
        if (negrita) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    // Aplica el mismo estilo a los botones azules, naranjas y de contorno.
    MaterialButton boton(String texto, int color, boolean contorno) {
        MaterialButton b = new MaterialButton(this);
        b.setText(texto);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setTextColor(contorno ? color : color == NARANJA ? OSCURO : BLANCO);
        b.setBackgroundTintList(ColorStateList.valueOf(contorno ? BLANCO : color));
        b.setCornerRadius(dp(10));
        b.setMinHeight(dp(48));
        b.setStrokeWidth(contorno ? dp(1) : 0);
        b.setStrokeColor(ColorStateList.valueOf(color));
        return b;
    }

    LinearLayout.LayoutParams margen(int ancho, int alto, int lateral, int arriba, int abajo) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ancho, alto);
        params.setMargins(dp(lateral), dp(arriba), dp(lateral), dp(abajo));
        return params;
    }

    GradientDrawable borde(int radio, int fondo, int color) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(radio));
        d.setColor(fondo);
        d.setStroke(dp(1), color);
        return d;
    }

    int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
}
