package com.alumno.reto1_decasport;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;

// Prueba las tres pantallas con la API local. No toca clubs reales.
@RunWith(AndroidJUnit4.class)
public class PartnersFlujoTest {

    @Test public void listaFichaAltaYGestion() throws Exception {
        Context contexto = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent entrada = new Intent(contexto, PartnersActivity.class);
        entrada.putExtra(PartnerPantalla.USUARIO, "marko");
        PartnersDb db = PartnersDb.obtener(contexto);
        String nombre = "Club UI Prueba " + System.currentTimeMillis();

        try (ActivityScenario<PartnersActivity> escenario = ActivityScenario.launch(entrada)) {
            // Se espera a que el GET termine. Los resultados y los pedidos salen de SQLite.
            esperarTexto("Club Deportivo Txori");
            captura(contexto, "04-listado");
            onView(withId(R.id.partner_buscar)).perform(replaceText("txori"), closeSoftKeyboard());
            esperarTexto("Club Deportivo Txori");
            assertEquals(1, db.listar("tXoRi").size());
            onView(withText("Club Deportivo Txori")).perform(click());
            esperarTexto("Pedido 1001");
            esperarTexto("Pedido 0987");
            captura(contexto, "05-detalle");

            // El catálogo conserva el club seleccionado al iniciar el pedido.
            onView(withText("Nuevo pedido para este club")).perform(click());
            esperarTexto("Partner: Club Deportivo Txori");
            pressBack();
            esperarTexto("HISTORIAL DE PEDIDOS");
            pressBack();
            onView(withId(R.id.partner_buscar)).perform(replaceText(""), closeSoftKeyboard());
            onView(withId(R.id.partner_alta)).perform(click());

            // Un correo mal escrito debe señalarse antes de guardar.
            onView(withId(R.id.partner_nombre)).perform(replaceText(nombre));
            onView(withId(R.id.partner_direccion)).perform(replaceText("Calle de prueba, Donostia"));
            onView(withId(R.id.partner_telefono)).perform(replaceText("943 000 999"));
            onView(withId(R.id.partner_email)).perform(replaceText("club@invalido"), closeSoftKeyboard());
            esperarTexto("Email no válido");
            captura(contexto, "06-alta");
            onView(withId(R.id.partner_email)).perform(replaceText("club@prueba.example"), closeSoftKeyboard());
            onView(withId(R.id.partner_guardar)).perform(click());
            esperarTexto("Partner guardado");
            onView(withText("Aceptar")).perform(click());

            // Verifica fecha, etiqueta, búsqueda, persistencia al recrear y eliminación con diálogo.
            onView(withId(R.id.partner_buscar)).perform(replaceText(nombre), closeSoftKeyboard());
            esperarTexto(nombre);
            Partner p = db.listar(nombre).get(0);
            assertTrue(p.nuevo);
            assertEquals(LocalDate.now().toString(), p.fechaAlta);
            assertTrue(p.comercial.startsWith("Marko"));
            escenario.recreate();
            esperarTexto(nombre);
            onView(org.hamcrest.Matchers.allOf(withId(R.id.tvTitulo), withText(nombre))).perform(click());
            esperarTexto("HISTORIAL DE PEDIDOS");
            onView(withText("Editar")).perform(click());
            onView(withId(R.id.partner_nombre)).check(matches(withText(nombre)));
            onView(withId(R.id.partner_nombre)).perform(replaceText(nombre + " editado"), closeSoftKeyboard());
            onView(withId(R.id.partner_guardar)).perform(click());
            esperarTexto(nombre + " editado");
            onView(withText("Eliminar")).perform(click());
            esperarTexto("¿Quieres eliminar a " + nombre + " editado?");
            onView(withText("Eliminar")).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
            esperarTexto("Partners");
            assertNull(db.buscar(p.id));
        } finally {
            // Si la prueba se interrumpe, oculta solamente el registro creado por ella.
            for (Partner p : db.listar(nombre)) db.eliminar(p.id);
        }
    }

    // Ejecutar tras una sincronización de prueba, con el servidor local parado.
    @Test public void cacheSinApi() throws Exception {
        // La ejecución normal usa el servidor encendido; esta variante es optativa.
        org.junit.Assume.assumeTrue("true".equals(
                InstrumentationRegistry.getArguments().getString("partnersOffline")));
        Context contexto = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertNotNull(PartnersDb.obtener(contexto).listar("Txori").stream().findFirst().orElse(null));
        Intent entrada = new Intent(contexto, PartnersActivity.class);
        entrada.putExtra(PartnerPantalla.USUARIO, "marko");
        try (ActivityScenario<PartnersActivity> escenario = ActivityScenario.launch(entrada)) {
            esperarTexto("● API no disponible · Mostrando datos guardados");
            esperarTexto("Club Deportivo Txori");
            captura(contexto, "04-sin-api");
        }
    }
    private void esperarTexto(String texto) {
        long limite = SystemClock.elapsedRealtime() + TimeUnit.SECONDS.toMillis(15);
        Throwable fallo = null;
        while (SystemClock.elapsedRealtime() < limite) {
            try { onView(org.hamcrest.Matchers.allOf(withText(texto), org.hamcrest.Matchers.not(isAssignableFrom(android.widget.EditText.class)))).check(matches(isDisplayed())); return; }
            catch (RuntimeException | AssertionError e) { fallo = e; SystemClock.sleep(160); }
        }
        throw new AssertionError("No apareció: " + texto, fallo);
    }

    private void captura(Context contexto, String nombre) throws Exception {
        // Guarda la pantalla real del emulador para compararla con el PDF.
        Bitmap imagen = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        assertNotNull(imagen);
        File archivo = new File(contexto.getFilesDir(), nombre + ".png");
        try (FileOutputStream salida = new FileOutputStream(archivo)) {
            assertTrue(imagen.compress(Bitmap.CompressFormat.PNG, 100, salida));
        } finally { imagen.recycle(); }
    }
}
