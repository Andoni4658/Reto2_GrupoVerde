package com.alumno.reto1_decasport;

import java.util.ArrayList;
import java.util.List;

// Una línea del carrito: un artículo, cuántas unidades y (si son camisetas) sus jugadores.
final class LineaPedido {
    final ProductoCatalogo producto;                    // el artículo elegido
    int cantidad;                                       // unidades pedidas
    final List<Jugador> jugadores = new ArrayList<>();  // jugadores apuntados (opcional)

    LineaPedido(ProductoCatalogo producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    // Subtotal = precio x cantidad. Se calcula cada vez, así nunca queda desactualizado.
    long subtotalCentimos() {
        return producto.precioCentimos * cantidad;
    }

    // Comprueba si un dorsal ya está cogido en esta línea (no puede haber dos iguales).
    boolean dorsalUsado(int dorsal) {
        for (Jugador j : jugadores) {
            if (j.dorsal == dorsal) return true;
        }
        return false;
    }
}
