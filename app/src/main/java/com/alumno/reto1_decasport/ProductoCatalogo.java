package com.alumno.reto1_decasport;

import java.util.Locale;

// Un artículo del catálogo de pedidos (lo que llega de GET /productos y se guarda en SQLite).
// Es "final" y con campos "final": una vez creado no cambia, así es seguro pasarlo entre pantallas.
final class ProductoCatalogo {
    final String codigo;        // CAM-001: identifica el artículo en toda la app
    final String nombre;        // Camiseta equipación
    final String categoria;     // Camisetas, Pantalones, Balones...
    final long precioCentimos;  // precio en céntimos (2495 = 24,95 €) para no tener errores de decimales
    final int existencias;      // unidades disponibles al empezar la semana
    final String imagenUrl;     // dirección de la imagen ("" si no hay)

    ProductoCatalogo(String codigo, String nombre, String categoria,
                     long precioCentimos, int existencias, String imagenUrl) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioCentimos = precioCentimos;
        this.existencias = existencias;
        this.imagenUrl = imagenUrl;
    }

    // Solo las camisetas llevan el extra de jugadores (talla, nombre y dorsal).
    boolean admiteJugadores() {
        return categoria.toLowerCase(Locale.ROOT).startsWith("camiseta");
    }
}
