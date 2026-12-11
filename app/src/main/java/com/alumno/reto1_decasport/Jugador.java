package com.alumno.reto1_decasport;

// Un jugador de una línea de camisetas: sale impreso en la camiseta.
final class Jugador {
    final String nombre;   // nombre que irá en la camiseta
    final String talla;    // XS, S, M, L, XL...
    final int dorsal;      // número de la espalda

    Jugador(String nombre, String talla, int dorsal) {
        this.nombre = nombre;
        this.talla = talla;
        this.dorsal = dorsal;
    }
}
