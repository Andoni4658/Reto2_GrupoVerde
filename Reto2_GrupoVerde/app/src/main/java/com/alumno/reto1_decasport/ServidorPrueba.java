package com.alumno.reto1_decasport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorPrueba {

    public static void main(String[] args) throws IOException {
        // Abrimos el puerto 5000 (el mismo que usa la app)
        ServerSocket servidor = new ServerSocket(5000);
        System.out.println("Servidor de prueba escuchando en el puerto 5000");

        while (true) {
            Socket cliente = servidor.accept();          // espera a que se conecte la app
            new Thread(() -> atender(cliente)).start();  // un hilo por cada cliente
        }
    }

    // Lee los mensajes del cliente y contesta uno por uno
    private static void atender(Socket cliente) {
        try (BufferedReader entrada = new BufferedReader(new InputStreamReader(cliente.getInputStream()));
             PrintWriter salida = new PrintWriter(cliente.getOutputStream(), true)) {

            String linea;
            while ((linea = entrada.readLine()) != null) {
                String[] p = linea.split("\\|");         // COMANDO|dato1|dato2
                String respuesta;

                if (p[0].equals("LOGIN") && p.length == 3) {
                    // Usuarios de prueba (el servidor real lo comprobara en Postgres)
                    if (p[1].equals("admin") && p[2].equals("admin")) respuesta = "OK|ADMIN";
                    else if (p[1].equals("user") && p[2].equals("user")) respuesta = "OK|USUARIO";
                    else respuesta = "ERROR|Usuario o password incorrectos";
                } else {
                    respuesta = "ERROR|Comando desconocido";
                }
                salida.println(respuesta);               // mandamos la respuesta a la app
            }
        } catch (IOException e) {
            System.out.println("Cliente desconectado");
        }
    }
}