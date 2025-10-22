package servidor;

import java.io.*;
import java.text.*;
import java.util.*;

public class LogServidor {
    private PrintWriter writer;
    private SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    public LogServidor(String filename) {
        try {
            writer = new PrintWriter(new FileWriter(filename, true), true);
        } catch (IOException e) {
            System.err.println("No se pudo crear log: " + e.getMessage());
        }
    }

    public synchronized void log(String texto) {
        String ts = df.format(new Date());
        String linea = ts + " - " + texto;
        System.out.println(linea);
        if (writer != null) writer.println(linea);
    }
}
