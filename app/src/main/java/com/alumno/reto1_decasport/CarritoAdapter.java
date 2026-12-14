package com.alumno.reto1_decasport;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

// Adapter del carrito: una tarjeta por línea del pedido, con su caja de jugadores si son camisetas.
final class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.LineaHolder> {

    // La pantalla del carrito implementa esto: el adapter solo avisa, no cambia datos
    interface Escucha {
        void cambiarCantidad(LineaPedido linea, int delta);     // botones - y +
        void quitar(LineaPedido linea);                         // papelera
        void anadirJugador(LineaPedido linea);                  // "+ Añadir jugador"
        void quitarJugador(LineaPedido linea, int posicion);    // pulsar un jugador
    }

    private final List<LineaPedido> lineas = new ArrayList<>();
    private final Escucha escucha;

    CarritoAdapter(Escucha escucha) {
        this.escucha = escucha;
    }

    // Sustituye las líneas y repinta la lista
    void actualizar(List<LineaPedido> nuevas) {
        lineas.clear();
        lineas.addAll(nuevas);
        notifyDataSetChanged();
    }

    @Override public int getItemCount() {
        return lineas.size();
    }

    @NonNull @Override
    public LineaHolder onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        return new LineaHolder(LayoutInflater.from(padre.getContext())
                .inflate(R.layout.item_carrito_linea, padre, false));
    }

    @Override public void onBindViewHolder(@NonNull LineaHolder h, int posicion) {
        LineaPedido linea = lineas.get(posicion);
        ProductoCatalogo p = linea.producto;

        // Datos de la línea: "CAM-001 · 24,95 €/ud", nombre, cantidad y subtotal (precio x cantidad)
        h.codigo.setText(p.codigo + " · " + PedidoPantalla.dinero(p.precioCentimos) + "/ud");
        h.nombre.setText(p.nombre);
        h.cantidad.setText(String.valueOf(linea.cantidad));
        h.subtotal.setText(PedidoPantalla.dinero(linea.subtotalCentimos()));
        ImagenCargador.cargar(h.imagen, h.hueco, p.imagenUrl);

        // Botones de la línea
        h.menos.setEnabled(linea.cantidad > 1);
        h.mas.setEnabled(linea.cantidad < p.existencias);
        h.menos.setOnClickListener(v -> escucha.cambiarCantidad(linea, -1));
        h.mas.setOnClickListener(v -> escucha.cambiarCantidad(linea, +1));
        h.quitar.setOnClickListener(v -> escucha.quitar(linea));

        // Caja de jugadores: solo para camisetas
        if (!p.admiteJugadores()) {
            h.cajaJugadores.setVisibility(View.GONE);
            return;
        }
        h.cajaJugadores.setVisibility(View.VISIBLE);
        h.tituloJugadores.setText("JUGADORES · " + linea.jugadores.size() + " de " + linea.cantidad);

        // Una fila por jugador: nombre a la izquierda, "Talla M · Dorsal 7" a la derecha
        h.listaJugadores.removeAllViews();
        LayoutInflater inflador = LayoutInflater.from(h.itemView.getContext());
        for (int i = 0; i < linea.jugadores.size(); i++) {
            Jugador j = linea.jugadores.get(i);
            final int indice = i;
            View fila = inflador.inflate(R.layout.item_jugador_fila, h.listaJugadores, false);
            ((TextView) fila.findViewById(R.id.tvJugadorNombre)).setText(j.nombre);
            ((TextView) fila.findViewById(R.id.tvJugadorDatos)).setText("Talla " + j.talla + " · Dorsal " + j.dorsal);
            fila.setOnClickListener(v -> escucha.quitarJugador(linea, indice));
            h.listaJugadores.addView(fila);
        }
        // Si ya hay un jugador por camiseta, el enlace de añadir se oculta
        h.anadirJugador.setVisibility(linea.jugadores.size() < linea.cantidad ? View.VISIBLE : View.GONE);
        h.anadirJugador.setOnClickListener(v -> escucha.anadirJugador(linea));
    }

    // Guarda las vistas de una tarjeta de línea
    static final class LineaHolder extends RecyclerView.ViewHolder {
        final ImageView imagen;
        final TextView hueco, codigo, nombre, cantidad, subtotal, tituloJugadores, anadirJugador;
        final MaterialButton menos, mas;
        final ImageButton quitar;
        final LinearLayout cajaJugadores, listaJugadores;

        LineaHolder(View vista) {
            super(vista);
            imagen = vista.findViewById(R.id.ivLinea);
            hueco = vista.findViewById(R.id.tvHuecoLinea);
            codigo = vista.findViewById(R.id.tvLineaCodigo);
            nombre = vista.findViewById(R.id.tvLineaNombre);
            cantidad = vista.findViewById(R.id.tvLineaCantidad);
            subtotal = vista.findViewById(R.id.tvLineaSubtotal);
            menos = vista.findViewById(R.id.btnLineaMenos);
            mas = vista.findViewById(R.id.btnLineaMas);
            quitar = vista.findViewById(R.id.btnQuitarLinea);
            cajaJugadores = vista.findViewById(R.id.cajaJugadores);
            tituloJugadores = vista.findViewById(R.id.tvJugadoresTitulo);
            listaJugadores = vista.findViewById(R.id.listaJugadores);
            anadirJugador = vista.findViewById(R.id.tvAnadirJugador);
        }
    }
}
