package main;

import servidor.Servidor;

public class Main {
    public static void main(String[] args) {
        int puerto = 5555; // puerto por defecto
        int maxClientes = 2; // límite por defecto
        int estadisticaSegs = 300; // cada X segundos mostrar stats
        Servidor servidor = new Servidor(puerto, maxClientes, estadisticaSegs);
        servidor.start();
    }
}
