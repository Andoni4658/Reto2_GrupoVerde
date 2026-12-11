package com.alumno.reto1_decasport;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

// Clase base de las pantallas 11 (agenda) y 12 (nueva visita).
// Aquí está lo que comparten: comprobar que hay sesión, rellenar la cabecera azul
// y dejar sitio a las barras del sistema. Es "abstract" porque no se abre sola,
// solo sirve para que AgendaActivity y NuevaVisitaActivity hereden de ella.
abstract class AgendaPantalla extends AppCompatActivity {
    String usuario;      // nombre con el que entró el comercial, con mayúscula (Marko)
    String idComercial;  // el mismo en minúsculas (marko): es lo que se guarda en la tabla visitas

    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        // Iconos de la barra de estado en blanco, porque la cabecera es azul
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
        // El menú nos pasa el usuario por el Intent (igual que hace con Partners)
        usuario = getIntent().getStringExtra(PartnerPantalla.USUARIO);
    }

    // Las pantallas internas comprueban que hay sesión. Si no la hay, se cierran.
    // Devuelve true si se puede seguir y false si la pantalla se ha cerrado.
    boolean haySesion() {
        if (usuario == null || usuario.trim().isEmpty()) {
            Toast.makeText(this, R.string.age_sin_sesion, Toast.LENGTH_SHORT).show();
            finish(); // sin comercial no hay agenda: volvemos atrás
            return false;
        }
        usuario = usuario.trim();
        // marko -> Marko (para enseñarlo en pantalla)
        usuario = usuario.substring(0, 1).toUpperCase(Locale.ROOT) + usuario.substring(1);
        // Marko -> marko (para la base de datos; así da igual cómo lo escribiera en el login)
        idComercial = usuario.toLowerCase(Locale.ROOT);
        return true;
    }

    // Rellena la cabecera azul (<include> de cabecera_pedido.xml, la misma del pedido)
    // y hace que la flecha de volver cierre la pantalla.
    void configurarCabecera(String titulo, String subtitulo) {
        ((TextView) findViewById(R.id.tvTituloPedido)).setText(titulo);
        TextView sub = findViewById(R.id.tvSubtituloPedido);
        sub.setText(subtitulo);
        sub.setVisibility(subtitulo.isEmpty() ? View.GONE : View.VISIBLE); // sin texto, sin hueco
        findViewById(R.id.btnVolverPedido).setOnClickListener(v -> finish());
    }

    // Respeta la barra de estado (arriba), la de navegación (abajo) y el teclado.
    // raiz = layout principal; barraInferior = la barra con el botón, que debe quedar
    // por encima de la navegación (igual que en las pantallas del pedido).
    void ajustarBarras(View raiz, View barraInferior) {
        final int abajoOriginal = barraInferior.getPaddingBottom(); // el margen que ya tenía
        ViewCompat.setOnApplyWindowInsetsListener(raiz, (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int teclado = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom;
            // Arriba: deja sitio a la barra de estado (se ve el azul de la raíz detrás)
            v.setPadding(barras.left, barras.top, barras.right, 0);
            // Abajo: la barra inferior sube lo que ocupe la navegación o el teclado
            barraInferior.setPadding(barraInferior.getPaddingLeft(), barraInferior.getPaddingTop(),
                    barraInferior.getPaddingRight(), abajoOriginal + Math.max(barras.bottom, teclado));
            return insets;
        });
        ViewCompat.requestApplyInsets(raiz);
    }
}
