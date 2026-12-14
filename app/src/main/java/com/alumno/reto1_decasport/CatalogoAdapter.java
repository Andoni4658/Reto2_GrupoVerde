package com.alumno.reto1_decasport;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// Adapter del catálogo: una lista con DOS tipos de fila mezclados:
// las franjas de categoría (CAMISETAS) y las filas de producto.
final class CatalogoAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    // La pantalla implementa esto para enterarse de qué se ha pulsado
    interface Escucha {
        void abrir(ProductoCatalogo producto);   // pulsar la fila -> ficha del artículo
        void anadir(ProductoCatalogo producto);  // pulsar el + -> añade 1 unidad
    }

    private static final int TIPO_CABECERA = 0;
    private static final int TIPO_PRODUCTO = 1;

    // Cada elemento es un String (cabecera) o un ProductoCatalogo (fila)
    private final List<Object> elementos = new ArrayList<>();
    private final Escucha escucha;

    CatalogoAdapter(Escucha escucha) {
        this.escucha = escucha;
    }

    // Recibe los productos YA ordenados por categoría y mete una cabecera cada vez que cambia
    void actualizar(List<ProductoCatalogo> productos) {
        elementos.clear();
        String ultima = null;
        for (ProductoCatalogo p : productos) {
            if (!p.categoria.equals(ultima)) {          // empieza una categoría nueva
                elementos.add(p.categoria.toUpperCase(Locale.ROOT));
                ultima = p.categoria;
            }
            elementos.add(p);
        }
        notifyDataSetChanged();
    }

    // Le dice al RecyclerView qué tipo de fila es cada posición
    @Override public int getItemViewType(int posicion) {
        return elementos.get(posicion) instanceof String ? TIPO_CABECERA : TIPO_PRODUCTO;
    }

    @Override public int getItemCount() {
        return elementos.size();
    }

    // Crea la vista vacía según el tipo (el RecyclerView las reutiliza al hacer scroll)
    @NonNull @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup padre, int tipo) {
        LayoutInflater inflador = LayoutInflater.from(padre.getContext());
        if (tipo == TIPO_CABECERA) {
            return new CabeceraHolder(inflador.inflate(R.layout.item_catalogo_cabecera, padre, false));
        }
        return new ProductoHolder(inflador.inflate(R.layout.item_catalogo_producto, padre, false));
    }

    // Rellena la vista con los datos de la posición
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int posicion) {
        if (holder instanceof CabeceraHolder) {
            ((CabeceraHolder) holder).titulo.setText((String) elementos.get(posicion));
            return;
        }
        ProductoCatalogo p = (ProductoCatalogo) elementos.get(posicion);
        ProductoHolder h = (ProductoHolder) holder;
        h.codigo.setText(p.codigo);
        h.nombre.setText(p.nombre);
        h.precio.setText(PedidoPantalla.dinero(p.precioCentimos));
        // Sin existencias: texto rojo y botón + desactivado
        boolean agotado = p.existencias == 0;
        h.existencias.setText(agotado ? "Agotado" : p.existencias + " uds · inicio de semana");
        h.existencias.setTextColor(Color.parseColor(agotado ? "#B3261E" : "#5B6577"));
        h.anadir.setEnabled(!agotado);
        // La imagen se descarga aparte; mientras tanto se ve el hueco gris con "Imagen"
        ImagenCargador.cargar(h.imagen, h.hueco, p.imagenUrl);
        h.fila.setOnClickListener(v -> escucha.abrir(p));
        h.anadir.setOnClickListener(v -> escucha.anadir(p));
    }

    // Guarda las vistas de una franja de categoría
    static final class CabeceraHolder extends RecyclerView.ViewHolder {
        final TextView titulo;

        CabeceraHolder(View vista) {
            super(vista);
            titulo = vista.findViewById(R.id.tvCategoriaCabecera);
        }
    }

    // Guarda las vistas de una fila de producto (así no se buscan con findViewById cada vez)
    static final class ProductoHolder extends RecyclerView.ViewHolder {
        final View fila;
        final ImageView imagen;
        final TextView hueco, codigo, nombre, existencias, precio;
        final MaterialButton anadir;

        ProductoHolder(View vista) {
            super(vista);
            fila = vista.findViewById(R.id.filaProducto);
            imagen = vista.findViewById(R.id.ivProducto);
            hueco = vista.findViewById(R.id.tvHuecoImagen);
            codigo = vista.findViewById(R.id.tvCodigo);
            nombre = vista.findViewById(R.id.tvNombre);
            existencias = vista.findViewById(R.id.tvExistencias);
            precio = vista.findViewById(R.id.tvPrecio);
            anadir = vista.findViewById(R.id.btnAnadirRapido);
        }
    }
}
