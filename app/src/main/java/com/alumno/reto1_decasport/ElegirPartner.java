package com.alumno.reto1_decasport;

import android.content.Intent;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

// Primer paso de un pedido nuevo cuando se empieza desde el MENÚ (tarjeta "Pedidos")
// o desde la pantalla de GESTIÓN ("+ Nuevo pedido").
//
// El enunciado dice que al hacer un pedido hay que "elegir el partner que realiza el pedido".
// Desde la ficha de un partner ya se podía (botón "Nuevo pedido"), pero desde el menú la
// tarjeta abría la lista vieja del Reto 1. Ahora enseña un diálogo con los partners de SQLite
// y, al elegir uno, abre el catálogo (pantalla 7) EXACTAMENTE con los mismos datos que manda
// la ficha del partner: id, nombre y comercial. Así el resto del flujo no cambia nada.
//
// Es una clase aparte (y no un método de MenuActivity) para usarla desde dos pantallas
// sin copiar el código. "final" + constructor privado = solo tiene métodos estáticos.
final class ElegirPartner {
    private ElegirPartner() { }

    // pantalla = la Activity desde la que se llama; usuario = comercial de la sesión ("marko").
    // 1) En un hilo de fondo se leen los partners de SQLite (listar("") = todos, sin filtro).
    // 2) Con runOnUiThread se vuelve al hilo principal para enseñar el diálogo.
    // Se usa un Thread sencillo porque es una sola consulta y no hace falta un Executor fijo.
    static void mostrar(AppCompatActivity pantalla, String usuario) {
        new Thread(() -> {
            List<Partner> partners = PartnersDb.obtener(pantalla).listar("");
            pantalla.runOnUiThread(() -> {
                // Si el usuario ya ha salido de la pantalla, no se enseña nada
                if (pantalla.isFinishing() || pantalla.isDestroyed()) return;

                // Sin partners no se puede hacer un pedido: se avisa de que primero hay que
                // dar de alta uno (o sincronizar con la API) en la pantalla Partners
                if (partners.isEmpty()) {
                    Toast.makeText(pantalla, R.string.elegir_sin_partners, Toast.LENGTH_LONG).show();
                    return;
                }

                // setItems necesita un array de textos: uno por partner, en el mismo orden
                // que la lista, así la posición pulsada sirve para saber qué partner es
                String[] nombres = new String[partners.size()];
                for (int i = 0; i < partners.size(); i++) nombres[i] = partners.get(i).nombre;

                // Diálogo con la lista. Al pulsar uno se abre el catálogo con ese partner.
                // Los extras son los mismos que usa DetallePartnerActivity -> CatalogoActivity
                new MaterialAlertDialogBuilder(pantalla)
                        .setTitle(R.string.elegir_titulo)
                        .setItems(nombres, (dialogo, posicion) -> {
                            Partner p = partners.get(posicion);
                            pantalla.startActivity(new Intent(pantalla, CatalogoActivity.class)
                                    .putExtra(PartnerPantalla.ID, p.id)
                                    .putExtra("nombre_partner", p.nombre)
                                    .putExtra(PartnerPantalla.USUARIO, usuario));
                        })
                        .setNegativeButton(R.string.menu_cancelar, null)
                        .show();
            });
        }).start();
    }
}
