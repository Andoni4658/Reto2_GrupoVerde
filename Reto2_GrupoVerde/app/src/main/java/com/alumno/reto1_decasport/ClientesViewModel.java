package com.alumno.reto1_decasport;

import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

// El ViewModel guarda lo que escribió el usuario en el buscador:
// al girar el móvil la pantalla se recrea, pero esto NO se pierde
public class ClientesViewModel extends ViewModel {

    public String filtro = "";                         // texto del buscador
    public List<Cliente> visibles = new ArrayList<>(); // clientes que se ven ahora mismo

    // Devuelve las filas de la lista aplicando el filtro por nombre
    public List<Fila> obtenerFilas() {
        visibles.clear();
        List<Fila> filas = new ArrayList<>();
        String f = filtro.toLowerCase().trim();
        for (Cliente c : RepositorioLocal.clientes) {
            if (f.isEmpty() || c.nombre.toLowerCase().contains(f)) {
                visibles.add(c);
                // El último true = esta fila lleva foto de perfil
                filas.add(new Fila(c.nombre, c.email, c.tipo, false, true));
            }
        }
        return filas;
    }
}