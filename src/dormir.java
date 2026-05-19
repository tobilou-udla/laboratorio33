    // ── dormir — pausa adaptativa según tamaño del laberinto ─
    public void dormir() {

        // Laberintos grandes no necesitan tanta pausa para ser legibles
        int ms;
        int filas = laberinto.length;

        if      (filas <= 5)  ms = 150;
        else if (filas <= 10) ms = 80;
        else                  ms = 20;

        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}
