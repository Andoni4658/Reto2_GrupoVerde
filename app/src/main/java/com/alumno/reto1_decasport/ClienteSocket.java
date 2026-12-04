package com.alumno.reto1_decasport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ClienteSocket {

    private static ClienteSocket instancia;      // una única conexión para toda la app
    private static String host = "10.0.2.2";     // 10.0.2.2 = tu PC desde el emulador
    private static final int PUERTO = 5000;      // el mismo que use el servidor

    private Socket socket;
    private BufferedReader entrada;              // lo que llega del servidor
    private PrintWriter salida;                  // lo que mandamos al servidor

    private ClienteSocket() { }

    // Devuelve siempre la misma instancia
    public static synchronized ClienteSocket get() {
        if (instancia == null) instancia = new ClienteSocket();
        return instancia;
    }

    // Cambia la IP del servidor (para el móvil real); cierra la conexión anterior
    public static synchronized void setHost(String nuevoHost) {
        if (!nuevoHost.equals(host)) {
            host = nuevoHost;
            if (instancia != null) instancia.cerrar();
        }
    }

    // Manda una línea al servidor y devuelve su respuesta.
    // IMPORTANTE: llamarlo SIEMPRE desde un hilo aparte, nunca desde el principal.
    public synchronized String enviar(String comando) throws IOException {
        if (socket == null || socket.isClosed()) conectar();
        try {
            salida.println(comando);
            if (salida.checkError()) throw new IOException("Error al enviar");
            String respuesta = entrada.readLine();   // espera una línea de respuesta
            if (respuesta == null) throw new IOException("El servidor cerró la conexión");
            return respuesta;
        } catch (IOException e) {
            cerrar();                                // si falla, la próxima vez reconecta
            throw e;
        }
    }

    // Abre la conexión con tiempos límite para que la app no se quede colgada
    private void conectar() throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, PUERTO), 3000); // 3 s para conectar
        socket.setSoTimeout(5000);                                  // 5 s para leer respuesta
        entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
    }

    // Cierra la conexión
    public synchronized void cerrar() {
        try { if (socket != null) socket.close(); } catch (IOException ignorada) { }
        socket = null;
    }
}