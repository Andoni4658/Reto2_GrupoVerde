package com.alumno.reto1_decasport;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

// Adapter del RecyclerView: convierte cada Fila en una tarjeta de la lista
public class FilaAdapter extends RecyclerView.Adapter<FilaAdapter.FilaHolder> {

    // Para avisar a la pantalla de qué fila se ha pulsado
    public interface OnFilaClick {
        void alPulsar(int posicion);
    }

    private final List<Fila> filas = new ArrayList<>();
    private final int layoutFila; // permite reutilizar el adapter con el aspecto del mockup
    private final OnFilaClick listener; // puede ser null (listas sin clic)

    public FilaAdapter(List<Fila> filasIniciales, OnFilaClick listener) {
        this(filasIniciales, listener, R.layout.item_fila);
    }

    // Las pantallas anteriores conservan su fila. Partners elige la fila plana del PDF.
    public FilaAdapter(List<Fila> filasIniciales, OnFilaClick listener, int layoutFila) {
        this.layoutFila = layoutFila;
        this.filas.addAll(filasIniciales);
        this.listener = listener;
    }

    // Cambia todas las filas y repinta la lista
    public void actualizar(List<Fila> nuevas) {
        filas.clear();
        filas.addAll(nuevas);
        notifyDataSetChanged();
    }

    // Crea la tarjeta (item_fila.xml) para una fila
    @NonNull
    @Override
    public FilaHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(layoutFila, parent, false);
        return new FilaHolder(vista);
    }

    // Rellena la tarjeta con los datos de la fila
    @Override
    public void onBindViewHolder(@NonNull FilaHolder holder, int position) {
        Fila f = filas.get(position);
        holder.tvTitulo.setText(f.titulo);
        holder.tvSubtitulo.setText(f.subtitulo);
        holder.tvDerecha.setText(f.derecha);
        // En Partners no se muestra el hueco de la etiqueta si la ficha no es nueva.
        if (layoutFila == R.layout.item_partner_fila) {
            holder.tvDerecha.setVisibility(f.derecha.isEmpty() ? View.GONE : View.VISIBLE);
        }

        // Color del texto de la derecha: el que pida la fila, si no rojo (alerta) o gris
        String color = f.color != null ? f.color : (f.alerta ? "#B3261E" : "#49454F");
        holder.tvDerecha.setTextColor(Color.parseColor(color));

        // La foto de perfil solo se ve en las filas que la piden
        holder.ivAvatar.setVisibility(f.avatar ? View.VISIBLE : View.GONE);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.alPulsar(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return filas.size();
    }

    // Guarda las vistas de una tarjeta para no buscarlas cada vez
    static class FilaHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvSubtitulo, tvDerecha;
        ImageView ivAvatar;

        FilaHolder(View vista) {
            super(vista);
            tvTitulo = vista.findViewById(R.id.tvTitulo);
            tvSubtitulo = vista.findViewById(R.id.tvSubtitulo);
            tvDerecha = vista.findViewById(R.id.tvDerecha);
            ivAvatar = vista.findViewById(R.id.ivAvatar);
        }
    }
}