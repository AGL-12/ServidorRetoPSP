package servidor;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class Servidor {
    private int puerto;
    private int maxClientes;
    private ServerSocket serverSocket;
    private final Map<String, ClienteHandler> clientes = new HashMap<>();
    private final List<String> mensajesLog = new ArrayList<>();
    private final LogServidor logger;
    private final int estadisticaSegs;
    private long inicio;

    public Servidor(int puerto, int maxClientes, int estadisticaSegs) {
        this.puerto = puerto;
        this.maxClientes = maxClientes;
        this.logger = new LogServidor("servidor_log.txt");
        this.estadisticaSegs = estadisticaSegs;
    }

    public void start() {
        inicio = System.currentTimeMillis();
        try {
            serverSocket = new ServerSocket(puerto);
            logger.log("Servidor arrancado en puerto " + puerto);
            System.out.println("Servidor arrancado en puerto " + puerto);

            // Monitor de estadísticas
            MonitorServidor monitor = new MonitorServidor(this, estadisticaSegs);
            new Thread(monitor).start();
//TODO Revisar para quitar los while true y continue
            while (true) {
                Socket socket = serverSocket.accept();
                synchronized (this) {
                    if (clientes.size() >= maxClientes) {
                        PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                        out.println("ERROR:Servidor lleno. Rechazando conexión.");
                        logger.log("Rechazada conexión desde " + socket.getInetAddress());
                        socket.close();
                        continue;
                    }
                }
                // Crear handler para el cliente
                ClienteHandler handler = new ClienteHandler(socket, this);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            logger.log("Error en servidor: " + e.getMessage());
            e.printStackTrace();
        } finally {
            stop();
        }
    }

    public synchronized boolean registerClient(String username, ClienteHandler handler) {
        if (clientes.containsKey(username)) return false;
        clientes.put(username, handler);
        logger.log("Usuario entró: " + username);
        broadcastSistema("++ " + username + " se ha conectado ++");
        return true;
    }

    public synchronized void removeClient(String username) {
        if (username == null) return;
        clientes.remove(username);
        logger.log("Usuario salió: " + username);
        broadcastSistema("-- " + username + " se ha desconectado --");
    }

    public synchronized void broadcast(String from, String mensaje) {
        String full = String.format("PUBLIC:%s:%s", from, mensaje);
        mensajesLog.add(full);
        logger.log("Publico de " + from + ": " + mensaje);
        for (ClienteHandler ch : clientes.values()) {
            ch.send(full);
        }
    }

    public synchronized void sendPrivate(String from, String to, String mensaje) {
        String fullToSender = String.format("PRIVATE:%s:%s:%s", from, to, mensaje);
        mensajesLog.add(fullToSender);
        logger.log("Privado de " + from + " a " + to + ": " + mensaje);
        ClienteHandler destino = clientes.get(to);
        ClienteHandler emisor = clientes.get(from);
        if (destino != null) {
            destino.send("PRIVATE_FROM:" + from + ":" + mensaje);
            if (emisor != null) emisor.send("PRIVATE_TO:" + to + ":" + mensaje);
        } else {
            if (emisor != null) emisor.send("ERROR:Usuario destino no encontrado: " + to);
        }
    }

    public synchronized void broadcastSistema(String mensaje) {
        for (ClienteHandler ch : clientes.values()) {
            ch.send("SISTEMA:" + mensaje);
        }
    }

    public synchronized String getUltimoMensaje() {
        if (mensajesLog.isEmpty()) return "Ninguno";
        return mensajesLog.get(mensajesLog.size() - 1);
    }

    public synchronized int getNumClientes() {
        return clientes.size();
    }

    public long getTiempoActivoSegs() {
        return (System.currentTimeMillis() - inicio) / 1000;
    }

    public synchronized Set<String> getUsuarios() {
        return new HashSet<>(clientes.keySet());
    }

    public void stop() {
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException e) {
            // ignorar
        }
    }
}
