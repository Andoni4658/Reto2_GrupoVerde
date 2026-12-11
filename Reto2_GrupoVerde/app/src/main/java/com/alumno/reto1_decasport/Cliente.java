package com.alumno.reto1_decasport;

// Datos de un cliente u oportunidad del CRM
public class Cliente {
    public int id;
    public String nombre;
    public String email;
    public String tipo; // "Cliente" u "Oportunidad"

    public Cliente(int id, String nombre, String email, String tipo) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.tipo = tipo;
    }
}