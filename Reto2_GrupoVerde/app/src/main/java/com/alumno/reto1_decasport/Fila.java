package com.alumno.reto1_decasport;

// Una fila de cualquier lista de la app (así usamos un solo adapter para todo)
public class Fila {
    public String titulo;     // texto grande
    public String subtitulo;  // texto pequeño debajo
    public String derecha;    // texto a la derecha
    public boolean alerta;    // true = el texto de la derecha sale en rojo
    public boolean avatar;    // true = la fila lleva foto de perfil
    public String color;      // color del texto derecho en hexadecimal (null = automático)

    // Fila normal (sin foto)
    public Fila(String titulo, String subtitulo, String derecha, boolean alerta) {
        this(titulo, subtitulo, derecha, alerta, false, null);
    }

    // Fila con opción de foto de perfil
    public Fila(String titulo, String subtitulo, String derecha, boolean alerta, boolean avatar) {
        this(titulo, subtitulo, derecha, alerta, avatar, null);
    }

    // Fila completa: foto de perfil y color propio para el texto de la derecha
    public Fila(String titulo, String subtitulo, String derecha, boolean alerta, boolean avatar, String color) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.derecha = derecha;
        this.alerta = alerta;
        this.avatar = avatar;
        this.color = color;
    }
}