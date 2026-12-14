package com.alumno.reto1_decasport;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Pantalla 6: un solo formulario para alta y edición.
public class FormularioPartnerActivity extends PartnerPantalla {
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private long id;
    private Campo nombre, direccion, telefono, email, comercial;
    private MaterialButton guardar;
    private boolean cargando, escribiendo, completado;
    private String emailGuardado;

    // Construye el formulario, rellena el comercial de la sesión y conecta los TextWatcher.
    @Override protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        id = getIntent().getLongExtra(ID, -1L);
        crearPantalla(getString(id > 0 ? R.string.par_form_editar : R.string.par_form_nuevo), "");
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        cuerpo.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout campos = columna();
        campos.setFocusableInTouchMode(true);
        campos.setPadding(dp(16), dp(12), dp(16), dp(8));
        scroll.addView(campos);

        nombre = campo(campos, getString(R.string.par_campo_nombre), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS, R.id.partner_nombre);
        direccion = campo(campos, getString(R.string.par_campo_direccion), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES, R.id.partner_direccion);
        telefono = campo(campos, getString(R.string.par_campo_telefono), InputType.TYPE_CLASS_PHONE, R.id.partner_telefono);
        email = campo(campos, getString(R.string.par_campo_email), InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS, R.id.partner_email);
        comercial = campo(campos, getString(R.string.par_campo_comercial), InputType.TYPE_CLASS_TEXT, R.id.partner_comercial);
        comercial.entrada.setKeyListener(null);
        comercial.entrada.setFocusable(false);
        comercial.entrada.setText(comercialSesion());

        guardar = boton(getString(id > 0 ? R.string.par_guardar_cambios : R.string.par_guardar_enviar), AZUL, false);
        guardar.setId(R.id.partner_guardar);
        cuerpo.addView(guardar, margen(-1, dp(54), 16, 6, 12));
        guardar.setOnClickListener(v -> guardar());
        if (id > 0) {
            cargando = true;
            guardar.setEnabled(false);
            executor.execute(() -> {
                Partner p = PartnersDb.obtener(this).buscar(id);
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    if (p == null) { finish(); return; }
                    if (estado == null) {
                        nombre.entrada.setText(p.nombre);
                        direccion.entrada.setText(p.direccion);
                        telefono.entrada.setText(p.telefono);
                        email.entrada.setText(p.email);
                    }
                    comercial.entrada.setText(p.comercial);
                    cargando = false;
                    guardar.setEnabled(true);
                });
            });
        }
        campos.requestFocus();
        email.entrada.addTextChangedListener(vigilar(() -> validarEmail(false)));
        nombre.entrada.addTextChangedListener(vigilar(() -> limpiarSiTieneTexto(nombre)));
        direccion.entrada.addTextChangedListener(vigilar(() -> limpiarSiTieneTexto(direccion)));
        telefono.entrada.addTextChangedListener(vigilar(() -> limpiarSiTieneTexto(telefono)));
        if (estado != null && estado.getString("email_guardado") != null) {
            emailGuardado = estado.getString("email_guardado");
            mostrarConfirmacion();
        }
    }

    @Override protected void onSaveInstanceState(Bundle estado) {
        estado.putString("email_guardado", emailGuardado);
        super.onSaveInstanceState(estado);
    }

    // Usa el comercial de la sesión actual, no un nombre fijo del mockup.
    private String comercialSesion() {
        String usuario = getIntent().getStringExtra(USUARIO);
        if (usuario == null || usuario.trim().isEmpty()) return getString(R.string.par_sin_comercial);
        for (int i = 0; i < RepositorioLocal.ADMINS.length; i++) {
            if (RepositorioLocal.ADMINS[i].equalsIgnoreCase(usuario))
                return getString(R.string.par_comercial_numero, RepositorioLocal.ADMINS[i], i + 1);
        }
        return usuario.equalsIgnoreCase("admin") ? getString(R.string.par_administrador) : usuario;
    }

    // Une etiqueta, entrada y mensaje de error accesible.
    private Campo campo(LinearLayout contenedor, String etiqueta, int tipo, int idCampo) {
        android.widget.TextView label = texto(etiqueta, 13, GRIS, true);
        label.setLabelFor(idCampo);
        contenedor.addView(label, margen(-1, -2, 0, 6, 3));
        TextInputLayout caja = new TextInputLayout(this);
        caja.setHintEnabled(false);
        caja.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        caja.setBoxCornerRadii(dp(7), dp(7), dp(7), dp(7));
        caja.setBoxStrokeWidth(dp(1));
        caja.setBoxStrokeWidthFocused(dp(2));
        caja.setBoxStrokeColorStateList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_focused}, new int[]{}}, new int[]{AZUL, BORDE}));
        caja.setBoxBackgroundColor(BLANCO);
        caja.setBoxStrokeErrorColor(ColorStateList.valueOf(ROJO));
        caja.setErrorTextColor(ColorStateList.valueOf(ROJO));
        caja.setErrorEnabled(false);
        contenedor.addView(caja, margen(-1, -2, 0, 0, 3));
        TextInputEditText entrada = new TextInputEditText(caja.getContext());
        entrada.setId(idCampo);
        entrada.setTextColor(OSCURO);
        entrada.setInputType(tipo);
        entrada.setSingleLine(true);
        entrada.setTextSize(15);
        entrada.setPadding(dp(12), 0, dp(12), 0);
        caja.addView(entrada, new LinearLayout.LayoutParams(-1, dp(48)));
        return new Campo(caja, entrada);
    }

    // Valida antes de escribir en SQLite; desactiva Guardar mientras hay una escritura.
    private void guardar() {
        if (cargando || escribiendo || completado) return;
        boolean valido = obligatorio(nombre, getString(R.string.par_error_nombre));
        valido = obligatorio(direccion, getString(R.string.par_error_direccion)) & valido;
        String t = telefono.valor();
        boolean telValido = Patterns.PHONE.matcher(t).matches() && t.replaceAll("[^0-9]", "").length() >= 7;
        error(telefono, telValido ? null : getString(R.string.par_error_telefono));
        valido = telValido & valido;
        valido = validarEmail(true) & valido;
        if (!valido) return;

        escribiendo = true;
        guardar.setEnabled(false);
        String n = nombre.valor(), d = direccion.valor(), mail = email.valor(), com = comercial.valor();
        executor.execute(() -> {
            try {
                PartnersDb.obtener(this).guardar(id, n, d, t, mail, com);
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    if (id > 0) {
                        Toast.makeText(this, R.string.par_cambios_guardados, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        emailGuardado = mail;
                        mostrarConfirmacion();
                    }
                });
            } catch (RuntimeException e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) return;
                    escribiendo = false;
                    guardar.setEnabled(true);
                    Toast.makeText(this, R.string.par_no_guardado, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    // Simula el correo sin enviar datos fuera de la app.
    private void mostrarConfirmacion() {
        completado = true;
        guardar.setEnabled(false);
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.par_guardado_titulo)
                .setMessage(getString(R.string.par_guardado_mensaje, emailGuardado))
                .setCancelable(false)
                .setPositiveButton(R.string.par_aceptar, (dialogo, boton) -> finish()).show();
    }

    // Usa Patterns.EMAIL_ADDRESS en directo y al guardar.
    private boolean validarEmail(boolean obligatorio) {
        String valor = email.valor();
        if (valor.isEmpty() && !obligatorio) { error(email, null); return true; }
        boolean ok = Patterns.EMAIL_ADDRESS.matcher(valor).matches();
        error(email, ok ? null : getString(R.string.par_error_email));
        return ok;
    }

    private boolean obligatorio(Campo campo, String aviso) {
        boolean ok = !campo.valor().isEmpty();
        error(campo, ok ? null : aviso);
        return ok;
    }

    private void limpiarSiTieneTexto(Campo campo) {
        if (!campo.valor().isEmpty()) error(campo, null);
    }

    private void error(Campo campo, String mensaje) {
        campo.caja.setErrorEnabled(mensaje != null);
        campo.caja.setError(mensaje);
    }

    // Ejecuta la validación cada vez que cambia el texto.
    private TextWatcher vigilar(Runnable accion) {
        return new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) { accion.run(); }
        };
    }

    @Override protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }

    private static class Campo {
        final TextInputLayout caja;
        final TextInputEditText entrada;
        Campo(TextInputLayout caja, TextInputEditText entrada) { this.caja = caja; this.entrada = entrada; }
        String valor() { return entrada.getText() == null ? "" : entrada.getText().toString().trim(); }
    }
}
