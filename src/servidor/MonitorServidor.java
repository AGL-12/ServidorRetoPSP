package servidor;

public class MonitorServidor implements Runnable {
    private Servidor servidor;
    private int intervaloSegs;

    public MonitorServidor(Servidor servidor, int intervaloSegs) {
        this.servidor = servidor;
        this.intervaloSegs = intervaloSegs;
    }

    @Override
    public void run() {
        while (true) {
            try {
                Thread.sleep(intervaloSegs * 1000L);
            } catch (InterruptedException e) {
                break;
            }
            String ultimo = servidor.getUltimoMensaje();
            int num = servidor.getNumClientes();
            long tiempo = servidor.getTiempoActivoSegs();
            System.out.println(String.format("[ESTADISTICAS] Conectados=%d | TiempoActivo=%ds | UltimoMensaje=%s", num, tiempo, ultimo));
        }
    }
}
