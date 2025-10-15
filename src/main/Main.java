package main;

import servidor.Servidor;

public class Main {
    public static void main(String[] args) {
        Servidor servidor = new Servidor(5000);
        servidor.iniciar();
    }
}
