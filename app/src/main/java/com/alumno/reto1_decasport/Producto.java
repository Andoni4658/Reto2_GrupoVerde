package com.alumno.reto1_decasport;

// Un producto en un almacén (inventario) con su precio
public class Producto {
    public int id;
    public String nombre;
    public String almacen;
    public int cantidad;
    public double precio;

    public Producto(int id, String nombre, String almacen, int cantidad, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.almacen = almacen;
        this.cantidad = cantidad;
        this.precio = precio;
    }
}