    // ── resolver — Backtracking con métricas, modos y heurística
    public boolean resolver(int fila, int col) {

        // Contar llamada
        llamadas++;
        profundidad++;

        repaint();
        dormir();

        // Fuera del tablero
        if (fila < 0 || col < 0 ||
                fila >= laberinto.length ||
                col >= laberinto[0].length) {
            profundidad--;
            return false;
        }

        // Pared o ya visitado
        if (laberinto[fila][col] == 1 ||
                laberinto[fila][col] == 9 ||
                laberinto[fila][col] == 5) {
            profundidad--;
            return false;
        }

        // Salida encontrada
        if (laberinto[fila][col] == 2) {
            profundidad--;
            return true;
        }

        // Marcar como visitado (camino actual)
        laberinto[fila][col] = 9;
        nodos++;

        repaint();
        dormir();

        // Obtener el orden de direcciones según el modo activo
        int[][] dirs = obtenerDirecciones(fila, col);

        for (int[] d : dirs) {
            if (resolver(fila + d[0], col + d[1])) {
                profundidad--;
                return true;
            }
        }

        // ── BACKTRACKING VISUAL ───────────────────────────────
        retrocesos++;
        laberinto[fila][col] = 5;

        repaint();
        dormir();

        profundidad--;
        return false;
    }
