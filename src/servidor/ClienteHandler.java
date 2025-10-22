package servidor;

import java.io.*;
import java.net.*;

public class ClienteHandler implements Runnable {
    private Socket socket;
    private Servidor servidor;
    private PrintWriter out;
    private BufferedReader in;
    private String username;

    public ClienteHandler(Socket socket, Servidor servidor) {
        this.socket = socket;
        this.servidor = servidor;
    }

    public void send(String linea) {
        if (out != null) {
            out.println(linea);
        }
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Protocolo sencillo: primer mensaje CONNECT:<username>
            String linea = in.readLine();
            if (linea == null) {
                close();
                return;
            }
            if (linea.startsWith("CONNECT:")) {
                String user = linea.substring("CONNECT:".length()).trim();
                if (user.isEmpty() || !servidor.registerClient(user, this)) {
                    out.println("ERROR:Usuario no válido o ya conectado");
                    close();
                    return;
                }
                username = user;
                out.println("OK:Conectado");
                // enviar lista de usuarios
                send("USERLIST:" + String.join(",", servidor.getUsuarios()));
            } else {
                out.println("ERROR:Protocolo, se esperaba CONNECT");
                close();
                return;
            }

            // Loop de recepción
            while ((linea = in.readLine()) != null) {
                if (linea.startsWith("MSG_PUBLIC:")) {
                    String msg = linea.substring("MSG_PUBLIC:".length());
                    servidor.broadcast(username, msg);
                } else if (linea.startsWith("MSG_PRIVATE:")) {
                    // formato: MSG_PRIVATE:destino:mensaje
                    String rest = linea.substring("MSG_PRIVATE:".length());
                    int idx = rest.indexOf(':');
                    if (idx > 0) {
                        String destino = rest.substring(0, idx);
                        String msg = rest.substring(idx + 1);
                        servidor.sendPrivate(username, destino, msg);
                    } else {
                        out.println("ERROR:Formato privado incorrecto");
                    }
                } else if (linea.equals("GET_USERS")) {
                    send("USERLIST:" + String.join(",", servidor.getUsuarios()));
                } else if (linea.equals("DISCONNECT")) {
                    break;
                } else {
                    out.println("ERROR:Comando desconocido");
                }
            }
        } catch (IOException e) {
            // excepción de I/O: cliente desconectado abruptamente
        } finally {
            close();
        }
    }

    private void close() {
        try {
            if (username != null) {
            	servidor.removeClient(username);
            } 
            if (socket != null) {
            	socket.close();
            } 
        } catch (IOException e) {
            // ignorar
        }
    }
}
