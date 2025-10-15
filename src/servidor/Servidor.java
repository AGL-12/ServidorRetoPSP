package servidor;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Servidor {

    private int puerto;
    private ServerSocket servidorSocket;
    private ExecutorService pool;
    private Map<String, Socket> clientesConectados = new ConcurrentHashMap<>();

    public Servidor(int puerto) {
        this.puerto = puerto;
    }

    public void iniciar() {
        try {
            servidorSocket = new ServerSocket(puerto);
            pool = Executors.newCachedThreadPool();
            System.out.println("Servidor iniciado en el puerto " + puerto);

            while (true) {
                Socket clienteSocket = servidorSocket.accept();
                System.out.println("Nuevo cliente conectado: " + clienteSocket.getInetAddress());
                pool.execute(new ManejadorCliente(clienteSocket, this)); // 👈 Le paso la referencia del servidor
            }

        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }

    // Métodos accesibles para ManejadorCliente 👇
    public void agregarCliente(String nombre, Socket socket) {
        clientesConectados.put(nombre, socket);
    }

    public void eliminarCliente(String nombre) {
        clientesConectados.remove(nombre);
    }

    public void enviarATodos(String mensaje) {
        for (Socket cliente : clientesConectados.values()) {
            try {
                PrintWriter out = new PrintWriter(cliente.getOutputStream(), true);
                out.println(mensaje);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void enviarPrivado(String destino, String mensaje, PrintWriter salida) {
        Socket clienteDestino = clientesConectados.get(destino);
        if (clienteDestino != null) {
            try {
                PrintWriter out = new PrintWriter(clienteDestino.getOutputStream(), true);
                out.println(mensaje);
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            salida.println("Usuario " + destino + " no encontrado.");
        }
    }

    public Set<String> getUsuariosConectados() {
        return clientesConectados.keySet();
    }

    public static void main(String[] args) {
        Servidor servidor = new Servidor(5000);
        servidor.iniciar();
    }
}