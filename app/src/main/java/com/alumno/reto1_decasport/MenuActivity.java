package com.alumno.reto1_decasport; // paquete de la app: donde vive esta clase

import android.content.Intent; // para abrir otras pantallas
import android.media.MediaPlayer; // para el sonido de bienvenida
import android.os.Bundle; // paquete de datos de onCreate y para pasar datos al perfil
import android.provider.Settings; // para sacar el sonido de notificacion del movil
import android.view.View; // clase base de las vistas (bloques) y para ocultar con GONE
import android.view.animation.AnimationUtils; // para cargar la animacion de entrada
import android.widget.TextView; // textos de la pantalla
import android.widget.Toast; // mensajes cortos flotantes

import androidx.appcompat.app.AppCompatActivity; // clase base de nuestras pantallas

import com.google.android.material.button.MaterialButton; // boton de Material
import com.google.android.material.dialog.MaterialAlertDialogBuilder; // dialogo de confirmacion

public class MenuActivity extends AppCompatActivity { // pantalla del menu principal

    private MediaPlayer sonido; // reproductor del sonido de bienvenida
    private final java.util.concurrent.ExecutorService hilo = java.util.concurrent.Executors.newSingleThreadExecutor(); // SQLite en segundo plano
    private String usuario; // comercial que ha iniciado sesion
    private boolean esAdmin; // true si es comercial/administrador
    private TextView tvResumen, tvAgendaSub; // textos que cambian con las visitas de hoy

    @Override // reescribimos un metodo de la clase padre
    protected void onCreate(Bundle savedInstanceState) { // se ejecuta al crearse la pantalla
        super.onCreate(savedInstanceState); // ejecutamos el onCreate del padre (obligatorio)
        setContentView(R.layout.activity_menu); // cargamos el XML del menu

        usuario = getIntent().getStringExtra("usuario"); // usuario que mando el login
        String rol = getIntent().getStringExtra("rol"); // rol que mando el login
        esAdmin = RepositorioLocal.esAdmin(rol); // true si es administrador/comercial

        TextView tvBienvenida = findViewById(R.id.tvBienvenida); // texto del saludo
        TextView tvSubtitulo = findViewById(R.id.tvSubtitulo); // texto bajo el saludo
        tvResumen = findViewById(R.id.tvResumen); // franja con los datos de hoy
        View cardAgenda = findViewById(R.id.cardAgenda); // bloque Agenda
        View cardPartners = findViewById(R.id.cardPartners); // bloque Partners
        View cardPedidos = findViewById(R.id.cardPedidos); // bloque Pedidos
        View cardEnviar = findViewById(R.id.cardEnviar); // bloque Enviar
        TextView tvAgendaTitulo = findViewById(R.id.tvAgendaTitulo); // titulo del bloque 1
        tvAgendaSub = findViewById(R.id.tvAgendaSub); // subtitulo del bloque 1
        TextView tvPartnersTitulo = findViewById(R.id.tvPartnersTitulo); // titulo del bloque 2
        TextView tvPartnersSub = findViewById(R.id.tvPartnersSub); // subtitulo del bloque 2
        TextView tvPedidosTitulo = findViewById(R.id.tvPedidosTitulo); // titulo del bloque 3
        TextView tvPedidosSub = findViewById(R.id.tvPedidosSub); // subtitulo del bloque 3
        MaterialButton btnGestion = findViewById(R.id.btnGestion); // boton de gestion
        MaterialButton btnSalir = findViewById(R.id.btnSalir); // boton cerrar sesion

        if (esAdmin) { // si entra un comercial/administrador
            tvBienvenida.setText(getString(R.string.menu_saludo, conMayuscula(usuario))); // Hola, Marko
            int numero = numeroComercial(usuario); // posicion del comercial en la lista de admins
            if (numero > 0) { // si el usuario esta en la lista de comerciales
                tvSubtitulo.setText(getString(R.string.menu_subtitulo, numero)); // Comercial n X - Gipuzkoa
            } else { // si es el admin generico
                tvSubtitulo.setText(R.string.menu_subtitulo_admin); // Administrador - Gipuzkoa
            } // fin del if del numero
            tvResumen.setText(getString(R.string.menu_resumen, // rellenamos la franja de resumen
                    RepositorioLocal.pedidosPendientes(), // numero de pedidos pendientes
                    RepositorioLocal.contarClientes("Oportunidad"), // numero de oportunidades
                    0)); // visitas de hoy: se cuentan de SQLite en onResume()

            cardAgenda.setOnClickListener(v -> { // Agenda: abre la pantalla 11
                Intent agenda = new Intent(this, AgendaActivity.class); // intent explicito hacia la agenda
                agenda.putExtra(PartnerPantalla.USUARIO, usuario); // le pasamos el comercial de la sesion
                startActivity(agenda); // abrimos la agenda
            }); // fin del clic en Agenda
            cardPartners.setOnClickListener(v -> {
                // Pasa la sesión al listado para rellenar el comercial en los nuevos partners.
                Intent partners = new Intent(this, PartnersActivity.class);
                partners.putExtra(PartnerPantalla.USUARIO, usuario);
                startActivity(partners);
            });
            // Pedidos: empieza un pedido nuevo (como en el mockup). Primero se elige el partner
            // en un dialogo y despues se abre el catalogo. Antes abria la lista del Reto 1.
            cardPedidos.setOnClickListener(v -> ElegirPartner.mostrar(this, usuario));
            cardEnviar.setOnClickListener(v -> { // Enviar: abre la pantalla 13 (enviar a la delegacion)
                Intent enviar = new Intent(this, EnviarActivity.class); // intent explicito hacia la pantalla 13
                enviar.putExtra(PartnerPantalla.USUARIO, usuario); // le pasamos el comercial de la sesion
                startActivity(enviar); // abrimos la pantalla
            }); // fin del clic en Enviar
            btnGestion.setOnClickListener(v -> { // Gestion: consultas, altas, bajas y modificaciones
                Intent gestion = new Intent(this, GestionActivity.class); // intent explicito hacia gestion
                gestion.putExtra(PartnerPantalla.USUARIO, usuario); // le pasamos el comercial de la sesion
                startActivity(gestion); // abrimos la pantalla
            }); // fin del clic en Gestion
        } else { // si entra un cliente
            tvBienvenida.setText(getString(R.string.menu_saludo, RepositorioLocal.CLIENTE_ACTUAL)); // Hola, nombre del cliente
            tvSubtitulo.setText(R.string.menu_subtitulo_cliente); // texto Cliente
            tvResumen.setVisibility(View.GONE); // el cliente no ve el resumen (ocultamos el texto)
            ((View) tvResumen.getParent()).setVisibility(View.GONE); // ocultamos tambien la tarjeta que lo contiene
            btnGestion.setVisibility(View.GONE); // el cliente no ve el boton de gestion
            cardEnviar.setVisibility(View.GONE); // el cliente no ve el bloque Enviar

            tvAgendaTitulo.setText(R.string.menu_perfil); // bloque 1 pasa a ser Mi perfil
            tvAgendaSub.setText(R.string.menu_perfil_sub); // subtitulo de Mi perfil
            tvPartnersTitulo.setText(R.string.menu_catalogo); // bloque 2 pasa a ser Catalogo
            tvPartnersSub.setText(R.string.menu_catalogo_sub); // subtitulo de Catalogo
            tvPedidosTitulo.setText(R.string.menu_mis_pedidos); // bloque 3 pasa a ser Mis pedidos
            tvPedidosSub.setText(R.string.menu_mis_pedidos_sub); // subtitulo de Mis pedidos

            cardAgenda.setOnClickListener(v -> abrirPerfil()); // bloque 1: abre la ficha del cliente
            cardPartners.setOnClickListener(v -> abrir(StockActivity.class, rol)); // bloque 2: catalogo de productos
            cardPedidos.setOnClickListener(v -> abrir(PedidosActivity.class, rol)); // bloque 3: sus pedidos
        } // fin del if de roles

        btnSalir.setOnClickListener(v -> confirmarSalida()); // cerrar sesion pide confirmacion

        findViewById(R.id.layoutBotones).startAnimation( // animacion de entrada del menu
                AnimationUtils.loadAnimation(this, android.R.anim.fade_in)); // aparece poco a poco

        sonido = MediaPlayer.create(this, Settings.System.DEFAULT_NOTIFICATION_URI); // sonido de bienvenida (puede ser null)
        if (sonido != null) sonido.start(); // si existe lo reproducimos
    } // fin de onCreate

    private int numeroComercial(String usuario) { // devuelve el numero de comercial segun la lista de admins
        if (usuario == null) return -1; // sin usuario no hay numero
        for (int i = 0; i < RepositorioLocal.ADMINS.length; i++) { // recorremos la lista de comerciales
            if (RepositorioLocal.ADMINS[i].equalsIgnoreCase(usuario)) return i + 1; // posicion + 1 (empieza en 1)
        } // fin del for
        return -1; // si no esta en la lista (admin generico)
    } // fin de numeroComercial

    private String conMayuscula(String texto) { // pone la primera letra en mayuscula
        if (texto == null || texto.isEmpty()) return ""; // si esta vacio devolvemos vacio
        return texto.substring(0, 1).toUpperCase() + texto.substring(1); // marko pasa a Marko
    } // fin de conMayuscula

    private void abrir(Class<?> pantalla, String rol) { // abre una pantalla pasandole el rol
        Intent intent = new Intent(this, pantalla); // intent explicito hacia esa pantalla
        intent.putExtra("rol", rol); // le pasamos el rol
        startActivity(intent); // abrimos la pantalla
    } // fin de abrir

    private void proximamente() { // aviso para las pantallas que aun no estan hechas
        Toast.makeText(this, R.string.menu_proximamente, Toast.LENGTH_SHORT).show(); // mensaje corto
    } // fin de proximamente

    private void abrirPerfil() { // abre la ficha del cliente que ha iniciado sesion
        Cliente c = RepositorioLocal.fichaCliente(); // buscamos su ficha
        if (c == null) return; // si no existe, no hacemos nada

        Bundle datos = new Bundle(); // paquete de datos para la pantalla de detalle
        datos.putString("nombre", c.nombre); // nombre del cliente
        datos.putString("email", c.email); // email del cliente
        datos.putString("tipo", c.tipo); // tipo del cliente
        datos.putBoolean("modoPerfil", true); // avisamos de que es modo perfil
        datos.putString("resumen", "Pedidos realizados: " + RepositorioLocal.pedidosDeCliente().size() // texto con numero de pedidos
                + "\nTotal en pedidos: " + String.format("%.2f EUR", RepositorioLocal.totalPedidosCliente())); // y total gastado

        Intent intent = new Intent(this, DetalleClienteActivity.class); // intent hacia la pantalla de detalle
        intent.putExtras(datos); // metemos el paquete de datos
        startActivity(intent); // abrimos la pantalla
    } // fin de abrirPerfil

    private void confirmarSalida() { // pregunta antes de cerrar sesion
        new MaterialAlertDialogBuilder(this) // creamos el dialogo
                .setTitle(R.string.btn_cerrar_sesion) // titulo: Cerrar sesion
                .setMessage(R.string.menu_seguro_salir) // mensaje: Seguro que quieres salir
                .setPositiveButton(R.string.menu_salir, (dialogo, boton) -> { // boton Salir
                    startActivity(new Intent(this, LoginActivity.class)); // volvemos al login
                    finish(); // cerramos el menu
                }) // fin del boton Salir
                .setNegativeButton(R.string.menu_cancelar, null) // boton Cancelar: no hace nada
                .show(); // mostramos el dialogo
    } // fin de confirmarSalida

    @Override // reescribimos onResume
    protected void onResume() { // se ejecuta al abrir el menu y cada vez que se vuelve a el (p. ej. desde la agenda)
        super.onResume(); // ejecutamos el onResume del padre (obligatorio)
        if (!esAdmin || usuario == null) return; // el cliente no tiene agenda: no hay nada que contar
        String idComercial = usuario.trim().toLowerCase(java.util.Locale.ROOT); // marko: asi se guarda en la tabla visitas
        hilo.execute(() -> { // la consulta a SQLite se hace en segundo plano
            int visitas = PartnersDb.obtener(this).contarVisitas(idComercial, java.time.LocalDate.now()); // visitas de hoy
            runOnUiThread(() -> { // volvemos al hilo principal para tocar la pantalla
                if (isDestroyed()) return; // si el menu ya se cerro, no hacemos nada
                tvResumen.setText(getString(R.string.menu_resumen, // rellenamos otra vez la franja de resumen
                        RepositorioLocal.pedidosPendientes(), // numero de pedidos pendientes
                        RepositorioLocal.contarClientes("Oportunidad"), // numero de oportunidades
                        visitas)); // visitas de hoy, leidas de SQLite
                tvAgendaSub.setText(getResources().getQuantityString(R.plurals.menu_visitas_hoy, visitas, visitas)); // "3 visitas hoy"
            }); // fin de runOnUiThread
        }); // fin de la tarea en segundo plano
    } // fin de onResume

    @Override // reescribimos onPause
    protected void onPause() { // se ejecuta si la pantalla se pausa
        super.onPause(); // ejecutamos el onPause del padre
        if (sonido != null && sonido.isPlaying()) sonido.pause(); // pausamos el sonido si suena
    } // fin de onPause

    @Override // reescribimos onDestroy
    protected void onDestroy() { // se ejecuta al cerrar la pantalla
        super.onDestroy(); // ejecutamos el onDestroy del padre
        hilo.shutdown(); // cerramos el hilo de SQLite
        if (sonido != null) { // si hay sonido cargado
            sonido.release(); // liberamos su memoria
            sonido = null; // dejamos la variable vacia
        } // fin del if
    } // fin de onDestroy
} // fin de la clase