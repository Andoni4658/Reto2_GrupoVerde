package com.alumno.reto1_decasport;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Pantalla 4: busca y presenta partners que se han guardado en SQLite.
public class PartnersActivity extends PartnerPantalla {
    // Usa un hilo para operaciones de red y base de datos. La interfaz se actualiza en el hilo principal.
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private PartnersDb db;
    private FilaAdapter adaptador;
    private List<Partner> visibles = new ArrayList<>();
    private TextView estado, vacio;
    private EditText buscar;
    private boolean sincronizando, fallo;
    private long ultimaSync;
    private int consulta;

    // Conecta el buscador, la lista reutilizada y el botón de alta.
    @Override protected void onCreate(Bundle datos) {
        super.onCreate(datos);
        crearPantalla(getString(R.string.par_titulo), getString(R.string.par_delegacion));
        db = PartnersDb.obtener(this);

        buscar = new EditText(this);
        buscar.setId(R.id.partner_buscar);
        buscar.setHint(getString(R.string.par_buscar));
        buscar.setTextColor(OSCURO);
        buscar.setHintTextColor(GRIS);
        buscar.setTextSize(16);
        buscar.setPadding(dp(16), 0, dp(16), 0);
        buscar.setSingleLine(true);
        buscar.setBackground(borde(24, BLANCO, BORDE));
        cuerpo.addView(buscar, margen(-1, dp(48), 16, 12, 4));
        cuerpo.setFocusableInTouchMode(true);
        cuerpo.requestFocus();

        estado = texto("", 13, GRIS, false);
        estado.setMinHeight(dp(44));
        estado.setGravity(Gravity.CENTER_VERTICAL);
        estado.setContentDescription(getString(R.string.par_estado_descripcion));
        estado.setOnClickListener(v -> sincronizar());
        cuerpo.addView(estado, margen(-1, -2, 16, 0, 0));

        LinearLayout zonaLista = columna();
        cuerpo.addView(zonaLista, new LinearLayout.LayoutParams(-1, 0, 1));
        vacio = texto("", 15, GRIS, false);
        vacio.setVisibility(View.GONE);
        zonaLista.addView(vacio, margen(-1, -2, 16, 16, 0));
        RecyclerView lista = new RecyclerView(this);
        lista.setId(R.id.partner_lista);
        lista.setLayoutManager(new LinearLayoutManager(this));
        adaptador = new FilaAdapter(new ArrayList<>(), this::abrirDetalle, R.layout.item_partner_fila);
        lista.setAdapter(adaptador);
        zonaLista.addView(lista, new LinearLayout.LayoutParams(-1, 0, 1));

        MaterialButton alta = boton(getString(R.string.par_nuevo_boton), NARANJA, false);
        alta.setId(R.id.partner_alta);
        LinearLayout.LayoutParams params = margen(-2, dp(54), 16, 6, 12);
        params.gravity = Gravity.END;
        cuerpo.addView(alta, params);
        alta.setOnClickListener(v -> startActivity(new Intent(this, FormularioPartnerActivity.class)
                .putExtra(USUARIO, getIntent().getStringExtra(USUARIO))));
        if (datos != null) buscar.setText(datos.getString("filtro", ""));
        buscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { refrescar(); }
            @Override public void afterTextChanged(Editable s) {}
        });
        refrescar();
        sincronizar();
    }

    // Vuelve a consultar SQLite al regresar de guardar, editar o eliminar.
    @Override protected void onResume() {
        super.onResume();
        if (adaptador != null) refrescar();
    }

    @Override protected void onSaveInstanceState(Bundle datos) {
        datos.putString("filtro", buscar.getText().toString());
        super.onSaveInstanceState(datos);
    }

    // Descarta búsquedas antiguas si el usuario ha seguido escribiendo.
    private void refrescar() {
        final String filtro = buscar.getText().toString();
        final int revision = ++consulta;
        executor.execute(() -> {
            List<Partner> resultado = db.listar(filtro);
            long fecha = db.ultimaSync();
            runOnUiThread(() -> {
                if (isDestroyed() || revision != consulta) return;
                visibles = resultado;
                ultimaSync = fecha;
                List<Fila> filas = new ArrayList<>();
                for (Partner p : visibles)
                    filas.add(new Fila(p.nombre, p.resumen(), p.nuevo ? getString(R.string.par_etiqueta_nuevo) : "", false, false, "#793E00"));
                adaptador.actualizar(filas);
                vacio.setVisibility(filas.isEmpty() && !sincronizando ? View.VISIBLE : View.GONE);
                vacio.setText(getString(filtro.trim().isEmpty() ? R.string.par_vacio : R.string.par_sin_resultados));
                pintarEstado();
            });
        });
    }

    // Distingue una sincronización en curso, un fallo y la fecha del último éxito.
    private void pintarEstado() {
        if (sincronizando) {
            estado.setTextColor(GRIS);
            estado.setText(R.string.par_sincronizando);
        } else if (fallo || ultimaSync == 0) {
            estado.setTextColor(ROJO);
            estado.setText(R.string.par_sin_api);
        } else {
            estado.setTextColor(VERDE_SYNC);
            long segundos = Math.max(0, (System.currentTimeMillis() - ultimaSync) / 1000);
            // "hace X min/h/d": el número se mete en el hueco %1$d del texto de strings_partners.xml
            String hace = segundos < 60 ? getString(R.string.par_ahora)
                    : segundos < 3600 ? getString(R.string.par_hace_min, (int) (segundos / 60))
                    : segundos < 86400 ? getString(R.string.par_hace_h, (int) (segundos / 3600))
                    : getString(R.string.par_hace_d, (int) (segundos / 86400));
            estado.setText(getString(R.string.par_sincronizado, hace));
        }
    }

    // Primero guarda la respuesta; luego vuelve a consultar la lista en SQLite.
    private void sincronizar() {
        if (sincronizando) return;
        // Android 17+: sin el permiso de red local la conexión a 10.0.2.2 se queda colgada.
        // Se pide primero y, al aceptarlo, onRequestPermissionsResult vuelve a llamar aquí.
        if (android.os.Build.VERSION.SDK_INT >= 37
                && checkSelfPermission(RED_LOCAL) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{RED_LOCAL}, PEDIR_RED_LOCAL);
            return;
        }
        sincronizando = true;
        pintarEstado();
        String url = getString(R.string.partners_api_base);
        executor.execute(() -> {
            boolean error = false;
            try { db.guardarDesdeApi(PartnersApi.descargar(url)); }
            catch (Exception e) {
                android.util.Log.w("Partners", "No se pudo sincronizar la API", e);
                error = true;
            }
            boolean sinRed = error;
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                sincronizando = false;
                fallo = sinRed;
                refrescar();
            });
        });
    }

    // Permiso de Android 17 para conectarse a la red local (la API de prueba está en el PC, 10.0.2.2).
    // Solo se declara en el manifest de debug (app/src/debug/AndroidManifest.xml).
    private static final String RED_LOCAL = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final int PEDIR_RED_LOCAL = 1; // código para reconocer la respuesta del permiso

    // Respuesta al permiso de red local: si se acepta, se sincroniza; si no, se avisa del fallo.
    @Override public void onRequestPermissionsResult(int codigo, String[] permisos, int[] resultados) {
        super.onRequestPermissionsResult(codigo, permisos, resultados);
        if (codigo != PEDIR_RED_LOCAL) return;
        if (resultados.length > 0 && resultados[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            sincronizar();
        } else {
            fallo = true;
            refrescar();
        }
    }

    // Pasa el identificador de la fila por Intent, no una copia de la ficha.
    private void abrirDetalle(int posicion) {
        if (posicion < 0 || posicion >= visibles.size()) return;
        startActivity(new Intent(this, DetallePartnerActivity.class)
                .putExtra(ID, visibles.get(posicion).id)
                .putExtra(USUARIO, getIntent().getStringExtra(USUARIO)));
    }

    // Libera el executor cuando se cierra la pantalla.
    @Override protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }
}
