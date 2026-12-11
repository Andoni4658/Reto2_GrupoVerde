package com.alumno.reto1_decasport;

// Modelo de la ficha: los datos vienen de una fila de SQLite.
final class Partner {
    final long id;
    final String nombre, direccion, municipio, telefono, email, comercial, fechaAlta;
    final boolean nuevo;

    Partner(long id, String nombre, String direccion, String municipio, String telefono,
            String email, String comercial, boolean nuevo, String fechaAlta) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.municipio = municipio;
        this.telefono = telefono;
        this.email = email;
        this.comercial = comercial;
        this.nuevo = nuevo;
        this.fechaAlta = fechaAlta;
    }

    // La lista muestra municipio y teléfono debajo del nombre.
    String resumen() {
        return municipio.isEmpty() ? telefono
                : telefono.isEmpty() ? municipio : municipio + " · " + telefono;
    }
}
