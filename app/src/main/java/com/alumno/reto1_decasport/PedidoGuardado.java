package com.alumno.reto1_decasport;

// Un pedido ya guardado en SQLite, tal como lo enseña la pantalla de Gestión.
// No es lo mismo que Pedido.java (la clase del Reto 1 con datos de ejemplo en memoria):
// este sale de la tabla pedidos y lleva lo necesario para consultarlo, cambiarle el estado
// o eliminarlo. La clave del pedido en la tabla es (id_partner, numero), por eso van los dos.
final class PedidoGuardado {
    final String numero;        // "1001"
    final long idPartner;       // id local del partner en la tabla partners
    final String nombrePartner; // "Club Deportivo Txori" (vacío si el partner se eliminó)
    final String fecha;         // "2026-12-09" (formato ISO, como se guarda)
    final String estado;        // "Pendiente", "En preparación", "Enviado" o "Cancelado"
    final long importeCentimos; // total en céntimos (47375 = 473,75 €)
    final String comercial;     // comercial que lo hizo ("Marko")

    PedidoGuardado(String numero, long idPartner, String nombrePartner, String fecha,
                   String estado, long importeCentimos, String comercial) {
        this.numero = numero;
        this.idPartner = idPartner;
        this.nombrePartner = nombrePartner;
        this.fecha = fecha;
        this.estado = estado;
        this.importeCentimos = importeCentimos;
        this.comercial = comercial;
    }
}
