package servidor;

import java.io.*;
import java.net.*;

public class ManejadorCliente implements Runnable {
    private Socket socket;
    private Servidor servidor;
    private BufferedReader entrada;
    private PrintWriter salida;
    private String nombre;

    public ManejadorCliente(Socket socket, Servidor servidor) {
        this.socket = socket;
        this.servidor = servidor; // 👈 guardamos referencia al servidor
    }

    @Override
    public void run() {
        try {
            entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            salida = new PrintWriter(socket.getOutputStream(), true);

            // Primer mensaje: nombre del cliente
            salida.println("Introduce tu nombre de usuario:");
            nombre = entrada.readLine();

            servidor.agregarCliente(nombre, socket);
            servidor.enviarATodos("[Servidor] " + nombre + " se ha unido al chat.");

            String mensaje;
            while ((mensaje = entrada.readLine()) != null) {
                if (mensaje.startsWith("/privado")) {
                    String[] partes = mensaje.split(" ", 3);
                    if (partes.length >= 3) {
                        String destino = partes[1];
                        String msgPrivado = partes[2];
                        servidor.enviarPrivado(destino, "[Privado de " + nombre + "]: " + msgPrivado, salida);
                    } else {
                        salida.println("Uso correcto: /privado <usuario> <mensaje>");
                    }
                } else if (mensaje.equalsIgnoreCase("/usuarios")) {
                    salida.println("Usuarios conectados: " + servidor.getUsuariosConectados());
                } else {
                    servidor.enviarATodos(nombre + ": " + mensaje);
                }
            }

        } catch (IOException e) {
            System.out.println("Cliente desconectado: " + nombre);
        } finally {
            try {
                servidor.eliminarCliente(nombre);
                servidor.enviarATodos("[Servidor] " + nombre + " ha salido del chat.");
                socket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}