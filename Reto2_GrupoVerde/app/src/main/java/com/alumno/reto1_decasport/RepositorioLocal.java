package com.alumno.reto1_decasport;

import java.util.ArrayList;
import java.util.List;

// Aquí viven los datos de la app mientras no hay servidor.
// Más adelante estas listas se rellenarán con lo que conteste el servidor.
public class RepositorioLocal {

    public static final List<Cliente> clientes = new ArrayList<>();
    public static final List<Producto> productos = new ArrayList<>();
    public static final List<Pedido> pedidos = new ArrayList<>();
    private static int siguienteId = 5; // id para los clientes nuevos

    // Cliente con el que entra el usuario "cliente" (su ficha y sus pedidos)
    public static final String CLIENTE_ACTUAL = "Aitor Etxeberria";

    // Administradores de la app (entran con su nombre en minúsculas como usuario y contraseña)
    public static final String[] ADMINS = {"Marko", "Peru", "Ibon", "Hugo", "Ibai"};

    // Datos de demostración (se cargan una vez al abrir la app)
    static {
        clientes.add(new Cliente(1, "Aitor Etxeberria", "aitor@email.com", "Cliente"));
        clientes.add(new Cliente(2, "Maite Goikoetxea", "maite@email.com", "Oportunidad"));
        clientes.add(new Cliente(3, "Jon Urrutia", "jon@email.com", "Cliente"));
        clientes.add(new Cliente(4, "Club Deportivo Txori", "info@txori.com", "Oportunidad"));

        productos.add(new Producto(1, "Zapatillas running", "Almacén Irun", 120, 79.90));
        productos.add(new Producto(2, "Balón de fútbol", "Entrepôt Bayonne", 64, 24.95));
        productos.add(new Producto(3, "Mochila trekking", "Almacén Irun", 3, 54.00));
        productos.add(new Producto(4, "Camiseta equipación", "Entrepôt Bayonne", 210, 39.95));
        productos.add(new Producto(5, "Raqueta de pádel", "Almacén Irun", 8, 119.00));

        pedidos.add(new Pedido("P-001", "Aitor Etxeberria", 89.90, "Entregado"));
        pedidos.add(new Pedido("P-002", "Maite Goikoetxea", 45.50, "Pendiente"));
        pedidos.add(new Pedido("P-003", "Club Deportivo Txori", 1250.00, "En preparación"));
        pedidos.add(new Pedido("P-004", "Jon Urrutia", 32.00, "Pendiente"));
        pedidos.add(new Pedido("P-005", "Aitor Etxeberria", 24.95, "Pendiente"));
    }

    // Dice si el rol que llegó del login es de administrador
    public static boolean esAdmin(String rol) {
        return rol != null && (rol.equalsIgnoreCase("ADMIN") || rol.equalsIgnoreCase("Administrador"));
    }

    // Ficha del cliente que ha iniciado sesión
    public static Cliente fichaCliente() {
        for (Cliente c : clientes) {
            if (c.nombre.equals(CLIENTE_ACTUAL)) return c;
        }
        return null;
    }

    // Solo los pedidos del cliente que ha iniciado sesión
    public static List<Pedido> pedidosDeCliente() {
        List<Pedido> lista = new ArrayList<>();
        for (Pedido p : pedidos) {
            if (p.cliente.equals(CLIENTE_ACTUAL)) lista.add(p);
        }
        return lista;
    }

    // Suma de todos los pedidos del cliente
    public static double totalPedidosCliente() {
        double total = 0;
        for (Pedido p : pedidosDeCliente()) total += p.total;
        return total;
    }

    // Guarda un cliente nuevo
    public static void anadirCliente(String nombre, String email, String tipo) {
        clientes.add(new Cliente(siguienteId++, nombre, email, tipo));
    }

    // ---------- Datos para los informes (solo admin) ----------

    // Cuántos contactos hay de un tipo ("Cliente" u "Oportunidad")
    public static int contarClientes(String tipo) {
        int total = 0;
        for (Cliente c : clientes) {
            if (c.tipo.equals(tipo)) total++;
        }
        return total;
    }

    // Unidades de todos los productos sumadas
    public static int unidadesTotales() {
        int total = 0;
        for (Producto p : productos) total += p.cantidad;
        return total;
    }

    // Productos con menos de 10 unidades
    public static List<Producto> productosConStockBajo() {
        List<Producto> lista = new ArrayList<>();
        for (Producto p : productos) {
            if (p.cantidad < 10) lista.add(p);
        }
        return lista;
    }

    // Pedidos que todavía están pendientes
    public static int pedidosPendientes() {
        int total = 0;
        for (Pedido p : pedidos) {
            if (p.estado.equals("Pendiente")) total++;
        }
        return total;
    }

    // Importe de todos los pedidos
    public static double totalPedidos() {
        double total = 0;
        for (Pedido p : pedidos) total += p.total;
        return total;
    }

    // Texto del informe en formato simple (por si se necesita)
    public static String generarInforme() {
        return "Clientes y oportunidades: " + clientes.size()
                + "\nUnidades en stock: " + unidadesTotales()
                + "\nProductos con stock bajo: " + productosConStockBajo().size()
                + "\nPedidos pendientes: " + pedidosPendientes();
    }
}