package com.alumno.reto1_decasport;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import org.json.JSONArray;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Guarda TODO el estado del pedido en curso: a qué club va, el catálogo cargado, el filtro
// elegido y el carrito. Las pantallas (catálogo, ficha y carrito) se destruyen al girar el
// móvil, pero este objeto NO, así que no se pierde nada.
public class PedidoViewModel extends ViewModel {
    private final ExecutorService hilo = Executors.newSingleThreadExecutor(); // trabajo en segundo plano

    // LiveData = dato que las pantallas "observan": cuando cambia, se repintan solas
    final MutableLiveData<List<ProductoCatalogo>> catalogo = new MutableLiveData<>();
    final MutableLiveData<List<String>> categorias = new MutableLiveData<>();

    // Datos de la cabecera de "Nuevo pedido"
    long idPartner = -1;
    String nombrePartner = "";
    String comercial = "";
    LocalDate fecha = LocalDate.now(); // la fecha es la del sistema

    String categoriaElegida = null; // null = chip "Todo"

    // Líneas del carrito. LinkedHashMap = mantiene el orden en que se añadieron.
    // La clave es el código del artículo, así no puede haber dos líneas del mismo.
    private final Map<String, LineaPedido> lineas = new LinkedHashMap<>();

    // Empieza un pedido nuevo: se borra el carrito y el filtro del pedido anterior
    void iniciar(long idPartner, String nombrePartner, String comercial) {
        this.idPartner = idPartner;
        this.nombrePartner = nombrePartner == null ? "" : nombrePartner;
        this.comercial = comercial == null ? "" : comercial;
        this.fecha = LocalDate.now();
        this.categoriaElegida = null;
        lineas.clear();
    }

    // Pantalla 10: después de confirmar se vacía el pedido para que el siguiente empiece de cero
    void vaciar() {
        idPartner = -1;
        nombrePartner = "";
        categoriaElegida = null;
        lineas.clear();
    }

    // ---------- Catálogo: SQLite primero, API en segundo plano ----------

    // 1) Muestra enseguida lo que hay en SQLite. 2) Si toca (nueva semana), pide la API
    // y, si responde bien, vuelve a leer SQLite para refrescar la lista.
    void cargarCatalogo(Context contexto, String urlApi) {
        Context app = contexto.getApplicationContext();
        hilo.execute(() -> {
            CatalogoDb db = CatalogoDb.obtener(app);
            publicar(db);
            if (!db.necesitaSync()) return; // ya se descargó esta semana
            try {
                JSONArray cats = CatalogoApi.descargar(urlApi, "categorias", "categorias");
                JSONArray prods = CatalogoApi.descargar(urlApi, "productos", "productos");
                db.guardarDesdeApi(cats, prods);
                publicar(db);
            } catch (Exception e) {
                // Sin red o API caída: seguimos con lo que ya hay guardado
                Log.w("Pedido", "No se pudo descargar el catálogo", e);
            }
        });
    }

    // postValue se puede llamar desde un hilo de fondo; la pantalla recibe el aviso en el principal
    private void publicar(CatalogoDb db) {
        categorias.postValue(db.categorias());
        catalogo.postValue(db.productos());
    }

    // ---------- Carrito ----------

    // Copia de las líneas (así la pantalla no puede romper la lista original)
    List<LineaPedido> lineas() {
        return new ArrayList<>(lineas.values());
    }

    LineaPedido lineaDe(String codigo) {
        return lineas.get(codigo);
    }

    // Crea la línea o actualiza su cantidad (lo usa el botón "Añadir al pedido" de la ficha)
    void fijarCantidad(ProductoCatalogo producto, int cantidad) {
        int valida = Math.min(cantidad, producto.existencias); // nunca más de las existencias
        if (valida <= 0) {
            lineas.remove(producto.codigo);
            return;
        }
        LineaPedido linea = lineas.get(producto.codigo);
        if (linea == null) lineas.put(producto.codigo, new LineaPedido(producto, valida));
        else linea.cantidad = valida;
        recortarJugadores(lineas.get(producto.codigo));
    }

    // Botón "+" del catálogo: suma una unidad. Devuelve false si ya no quedan existencias.
    boolean sumarUno(ProductoCatalogo producto) {
        LineaPedido linea = lineas.get(producto.codigo);
        int actual = linea == null ? 0 : linea.cantidad;
        if (actual >= producto.existencias) return false;
        fijarCantidad(producto, actual + 1);
        return true;
    }

    // Botones - y + del carrito. Mínimo 1 (para quitar la línea está la papelera).
    // Devuelve false si se intenta pasar de las existencias.
    boolean cambiarCantidad(String codigo, int delta) {
        LineaPedido linea = lineas.get(codigo);
        if (linea == null) return false;
        int nueva = linea.cantidad + delta;
        if (nueva > linea.producto.existencias) return false;
        if (nueva < 1) return true; // no baja de 1, pero tampoco es un error
        linea.cantidad = nueva;
        recortarJugadores(linea);
        return true;
    }

    void quitar(String codigo) {
        lineas.remove(codigo);
    }

    // Si se bajan las camisetas, sobran jugadores: se quitan los últimos
    private void recortarJugadores(LineaPedido linea) {
        while (linea.jugadores.size() > linea.cantidad) {
            linea.jugadores.remove(linea.jugadores.size() - 1);
        }
    }

    // No puede haber más jugadores que camisetas
    boolean anadirJugador(String codigo, Jugador jugador) {
        LineaPedido linea = lineas.get(codigo);
        if (linea == null || linea.jugadores.size() >= linea.cantidad) return false;
        linea.jugadores.add(jugador);
        return true;
    }

    void quitarJugador(String codigo, int posicion) {
        LineaPedido linea = lineas.get(codigo);
        if (linea != null && posicion >= 0 && posicion < linea.jugadores.size()) {
            linea.jugadores.remove(posicion);
        }
    }

    // ---------- Totales (se recalculan al momento, nunca se guardan) ----------

    int numLineas() {
        return lineas.size();
    }

    int totalUnidades() {
        int total = 0;
        for (LineaPedido l : lineas.values()) total += l.cantidad;
        return total;
    }

    // Total = suma de los subtotales de cada línea
    long totalCentimos() {
        long total = 0;
        for (LineaPedido l : lineas.values()) total += l.subtotalCentimos();
        return total;
    }

    // Se llama cuando el sistema destruye el ViewModel: cerramos el hilo de trabajo
    @Override protected void onCleared() {
        hilo.shutdown();
    }
}
