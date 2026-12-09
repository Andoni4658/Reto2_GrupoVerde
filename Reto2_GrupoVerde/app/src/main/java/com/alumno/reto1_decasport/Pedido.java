package com.alumno.reto1_decasport;

// Un pedido de venta
public class Pedido {
    public String numero;
    public String cliente;
    public double total;
    public String estado;

    public Pedido(String numero, String cliente, double total, String estado) {
        this.numero = numero;
        this.cliente = cliente;
        this.total = total;
        this.estado = estado;
    }
}