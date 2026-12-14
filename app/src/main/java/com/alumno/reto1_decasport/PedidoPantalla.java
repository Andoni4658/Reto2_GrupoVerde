package com.alumno.reto1_decasport;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStore;

import java.text.NumberFormat;
import java.util.Locale;

// Clase base de las 3 pantallas del pedido (catálogo, ficha y carrito).
// Aquí está lo que comparten: el ViewModel común, la cabecera, los márgenes del sistema
// y el formato de los importes.
abstract class PedidoPantalla extends AppCompatActivity {

    // Normalmente cada Activity tiene su propio ViewModel. Aquí usamos UN almacén común
    // (static) para que catálogo, ficha y carrito compartan el MISMO carrito.
    private static final ViewModelStore ALMACEN = new ViewModelStore();

    PedidoViewModel vm; // el estado del pedido, compartido por las 3 pantallas

    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        vm = new ViewModelProvider(ALMACEN, new ViewModelProvider.NewInstanceFactory())
                .get(PedidoViewModel.class);
        // Iconos de la barra de estado en blanco, porque la cabecera es azul
        WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView())
                .setAppearanceLightStatusBars(false);
    }

    // Rellena la cabecera azul (<include> de cabecera_pedido.xml) y activa la flecha de volver
    void configurarCabecera(String titulo, String subtitulo) {
        ((TextView) findViewById(R.id.tvTituloPedido)).setText(titulo);
        TextView sub = (TextView) findViewById(R.id.tvSubtituloPedido);
        sub.setText(subtitulo);
        sub.setVisibility(subtitulo.isEmpty() ? View.GONE : View.VISIBLE); // sin texto, sin hueco
        findViewById(R.id.btnVolverPedido).setOnClickListener(v -> finish());
    }

    // Respeta la barra de estado (arriba), la de navegación (abajo) y el teclado.
    // raiz = layout principal; barraInferior = la barra que debe quedar por encima de la navegación.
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

    // 2495 céntimos -> "24,95 €"
    static String dinero(long centimos) {
        return NumberFormat.getCurrencyInstance(new Locale("es", "ES")).format(centimos / 100.0);
    }

    int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
}
