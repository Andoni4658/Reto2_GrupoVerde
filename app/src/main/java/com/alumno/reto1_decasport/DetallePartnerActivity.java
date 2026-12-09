package com.alumno.reto1_decasport;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Pantalla 5: ficha de un partner, historial y opciones de gestión.
public class DetallePartnerActivity extends PartnerPantalla {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private PartnersDb db;
    private long id;
    private TextView datos, sinPedidos;
    private FilaAdapter historial;
    private MaterialButton llamar, email, nuevoPedido, editar, eliminar;
    private boolean borrando;

    // Prepara las secciones de la ficha antes de cargar los datos en segundo plano.
    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        crearPantalla("Detalle del partner", "");
        id = getIntent().getLongExtra(ID, -1L);
        db = PartnersDb.obtener(this);

        datos = texto("", 15, OSCURO, false);
        datos.setLineSpacing(dp(4), 1f);
        cuerpo.addView(datos, margen(-1, -2, 16, 14, 8));

        llamar = boton("Llamar", AZUL, true);
        llamar.setIconResource(R.drawable.ic_partner_phone);
        llamar.setIconTint(android.content.res.ColorStateList.valueOf(AZUL));
        email = boton("Email", AZUL, true);
        email.setIconResource(R.drawable.ic_partner_email);
        email.setIconTint(android.content.res.ColorStateList.valueOf(AZUL));
        pareja(llamar, email, 0, 0);

        nuevoPedido = boton("Nuevo pedido para este club", AZUL, false);
        cuerpo.addView(nuevoPedido, margen(-1, dp(54), 16, 0, 10));

        cuerpo.addView(texto("HISTORIAL DE PEDIDOS", 13, GRIS, true), margen(-1, -2, 16, 6, 8));
        sinPedidos = texto("No hay pedidos para este partner.", 14, GRIS, false);
        sinPedidos.setVisibility(View.GONE);
        cuerpo.addView(sinPedidos, margen(-1, -2, 16, 6, 0));
        RecyclerView lista = new RecyclerView(this);
        lista.setLayoutManager(new LinearLayoutManager(this));
        historial = new FilaAdapter(new ArrayList<>(), null, R.layout.item_partner_historial);
        lista.setAdapter(historial);
        cuerpo.addView(lista, new LinearLayout.LayoutParams(-1, 0, 1));

        editar = boton("Editar", AZUL, true);
        eliminar = boton("Eliminar", ROJO, true);
        pareja(editar, eliminar, 4, 12);
        habilitar(false);
    }

    private void pareja(MaterialButton primero, MaterialButton segundo, int arriba, int abajo) {
        LinearLayout fila = new LinearLayout(this);
        cuerpo.addView(fila, margen(-1, -2, 16, arriba, abajo));
        LinearLayout.LayoutParams espacios = new LinearLayout.LayoutParams(0, dp(54), 1);
        espacios.setMarginEnd(dp(10));
        fila.addView(primero, espacios);
        fila.addView(segundo, new LinearLayout.LayoutParams(0, dp(54), 1));
    }

    // Lee la ficha por ID y refresca los datos después de editar.
    @Override protected void onResume() {
        super.onResume();
        if (borrando) return;
        executor.execute(() -> {
            Partner p = db.buscar(id);
            List<Fila> pedidos = p == null ? new ArrayList<>() : db.historial(id);
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing() || borrando) return;
                if (p == null) {
                    Toast.makeText(this, "No se encuentra el partner", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                titulo.setText(p.nombre);
                ponerSubtitulo(p.nuevo ? "Nuevo partner" : "Partner fidelizado");
                datos.setText("Dirección: " + campo(p.direccion) + "\nTeléfono: " + campo(p.telefono)
                        + "\nEmail: " + campo(p.email) + "\nComercial: " + campo(p.comercial));
                historial.actualizar(pedidos);
                sinPedidos.setVisibility(pedidos.isEmpty() ? View.VISIBLE : View.GONE);
                habilitar(true);
                llamar.setEnabled(!p.telefono.isEmpty());
                email.setEnabled(!p.email.isEmpty());
                llamar.setOnClickListener(v -> abrir(new Intent(Intent.ACTION_DIAL,
                        Uri.fromParts("tel", p.telefono, null)), "No hay una app para llamar"));
                email.setOnClickListener(v -> abrir(new Intent(Intent.ACTION_SENDTO,
                        Uri.fromParts("mailto", p.email, null)), "No hay ninguna app de correo"));
                // Abre el catálogo del pedido con el club elegido y el comercial que ha iniciado sesión.
                nuevoPedido.setOnClickListener(v -> startActivity(new Intent(this, CatalogoActivity.class)
                        .putExtra(ID, p.id).putExtra("nombre_partner", p.nombre)
                        .putExtra(USUARIO, getIntent().getStringExtra(USUARIO))));
                editar.setOnClickListener(v -> startActivity(new Intent(this, FormularioPartnerActivity.class)
                        .putExtra(ID, p.id).putExtra(USUARIO, getIntent().getStringExtra(USUARIO))));
                eliminar.setOnClickListener(v -> confirmarEliminar(p));
            });
        });
    }

    private String campo(String valor) { return valor.isEmpty() ? "—" : valor; }

    // Abre solo el marcador o el borrador de correo; no llama ni envía automáticamente.
    private void abrir(Intent intent, String mensaje) {
        try { startActivity(intent); }
        catch (ActivityNotFoundException e) { Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show(); }
    }

    // La eliminación local se ejecuta solamente si se confirma el diálogo.
    private void confirmarEliminar(Partner partner) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Eliminar partner")
                .setMessage("¿Quieres eliminar a " + partner.nombre + "?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (dialogo, boton) -> {
                    borrando = true;
                    habilitar(false);
                    executor.execute(() -> {
                        try {
                            db.eliminar(id);
                            runOnUiThread(() -> { if (!isDestroyed()) finish(); });
                        } catch (RuntimeException e) {
                            runOnUiThread(() -> {
                                if (isDestroyed()) return;
                                borrando = false;
                                habilitar(true);
                                Toast.makeText(this, "No se pudo eliminar", Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                }).show();
    }

    private void habilitar(boolean si) {
        llamar.setEnabled(si);
        email.setEnabled(si);
        nuevoPedido.setEnabled(si);
        editar.setEnabled(si);
        eliminar.setEnabled(si);
    }

    @Override protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
}
