package com.alumno.reto1_decasport; // paquete de la app: donde vive esta clase

import android.content.ActivityNotFoundException; // excepcion que salta si no hay app para un intent
import android.content.Intent; // clase para pedirle a Android que abra una pantalla o app
import android.net.Uri; // clase para construir direcciones como tel:, mailto: y geo:
import android.os.Bundle; // paquete de datos que recibe onCreate (estado guardado)
import android.view.View; // clase base de todas las vistas (la usamos para cardMapa)
import android.widget.Toast; // mensajes cortos flotantes

import androidx.appcompat.app.AppCompatActivity; // clase base de nuestras pantallas

import com.google.android.material.button.MaterialButton; // boton de Material Design

// Pantalla 1: presentacion de la delegacion, es la primera que se abre
public class PresentacionActivity extends AppCompatActivity { // hereda de AppCompatActivity para ser una pantalla

    private static final double LATITUD = 43.3183; // latitud de la delegacion (cambiar por la real)
    private static final double LONGITUD = -1.9812; // longitud de la delegacion (cambiar por la real)

    private MaterialButton btnLlamar, btnEmail, btnComoLlegar, btnIniciarSesion; // variables de los 4 botones
    private View cardMapa; // variable de la zona del mapa, que tambien se puede tocar

    @Override // indicamos que reescribimos un metodo de la clase padre
    protected void onCreate(Bundle savedInstanceState) { // se ejecuta al crearse la pantalla
        super.onCreate(savedInstanceState); // primero ejecutamos el onCreate del padre (obligatorio)
        setContentView(R.layout.activity_presentacion); // cargamos el XML de esta pantalla

        btnLlamar = findViewById(R.id.btnLlamar); // enlazamos la variable con el boton Llamar del XML
        btnEmail = findViewById(R.id.btnEmail); // enlazamos con el boton Email
        btnComoLlegar = findViewById(R.id.btnComoLlegar); // enlazamos con el boton Como llegar
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion); // enlazamos con el boton Iniciar sesion
        cardMapa = findViewById(R.id.cardMapa); // enlazamos con la zona del mapa

        btnLlamar.setOnClickListener(v -> llamar()); // al pulsar Llamar ejecutamos el metodo llamar()
        btnEmail.setOnClickListener(v -> enviarEmail()); // al pulsar Email ejecutamos enviarEmail()
        btnComoLlegar.setOnClickListener(v -> abrirMapa()); // al pulsar Como llegar ejecutamos abrirMapa()
        cardMapa.setOnClickListener(v -> abrirMapa()); // tocar el mapa hace lo mismo que Como llegar
        btnIniciarSesion.setOnClickListener(v -> irALogin()); // al pulsar Iniciar sesion vamos al login
    } // fin de onCreate

    private void llamar() { // metodo del acceso directo Llamar
        Intent intent = new Intent(Intent.ACTION_DIAL, // ACTION_DIAL abre el marcador sin llamar directamente
                Uri.parse("tel:" + getString(R.string.deleg_telefono))); // tel: mas el telefono de strings.xml
        lanzar(intent); // lo lanzamos con el metodo que controla errores
    } // fin de llamar

    private void enviarEmail() { // metodo del acceso directo Email
        Intent intent = new Intent(Intent.ACTION_SENDTO, // ACTION_SENDTO abre apps de correo
                Uri.parse("mailto:" + getString(R.string.deleg_email))); // mailto: mas el email de strings.xml
        lanzar(intent); // lo lanzamos con el metodo que controla errores
    } // fin de enviarEmail

    private void abrirMapa() { // metodo del acceso directo Como llegar
        String direccion = Uri.encode(getString(R.string.deleg_direccion)); // codificamos la direccion (espacios y simbolos) para la URI
        Uri uri = Uri.parse("geo:" + LATITUD + "," + LONGITUD + "?q=" + direccion); // formato geo:lat,lng?q=direccion
        Intent intent = new Intent(Intent.ACTION_VIEW, uri); // ACTION_VIEW pide ver esa ubicacion en una app de mapas
        lanzar(intent); // lo lanzamos con el metodo que controla errores
    } // fin de abrirMapa

    private void lanzar(Intent intent) { // metodo comun que abre cualquier intent de forma segura
        try { // bloque donde puede fallar
            startActivity(intent); // intentamos abrir la app que corresponda
        } catch (ActivityNotFoundException e) { // si el movil no tiene ninguna app para eso
            Toast.makeText(this, R.string.err_sin_app, Toast.LENGTH_LONG).show(); // avisamos con un Toast largo
        } // fin del catch
    } // fin de lanzar

    private void irALogin() { // metodo del boton Iniciar sesion
        startActivity(new Intent(this, LoginActivity.class)); // abrimos LoginActivity con un intent explicito
        finish(); // cerramos esta pantalla para que atras no vuelva a la presentacion
    } // fin de irALogin
} // fin de la clase
