    // =========================================================
    //  MÉTODOS AUXILIARES
    //
    //  distanciaManhattan(f, c) — RETO 5
    //    Calcula la distancia Manhattan desde (f,c) hasta la meta.
    //    Se usa para ordenar las direcciones de exploración
    //    priorizando la que más acerca al agente a la salida.
    //
    //  obtenerDirecciones(f, c) — RETO 2 y RETO 5
    //    Devuelve las 4 direcciones posibles en el orden
    //    determinado por modoOrden:
    //      0 → original  : arriba, derecha, abajo, izquierda
    //      1 → derecha primero : derecha, abajo, izquierda, arriba
    //      2 → abajo primero   : abajo, derecha, izquierda, arriba
    //      3 → Manhattan : ordena dinámicamente por distancia a meta
    // =========================================================

    // ── Distancia Manhattan al objetivo ──────────────────────
    private int distanciaManhattan(int fila, int col) {
        return Math.abs(fila - metaFila) + Math.abs(col - metaCol);
    }

    // ── Selector de orden de direcciones ─────────────────────
    private int[][] obtenerDirecciones(int fila, int col) {

        // [deltaFila, deltaCol] para: arriba, derecha, abajo, izquierda
        int[] df = { -1,  0, +1,  0 };
        int[] dc = {  0, +1,  0, -1 };

        switch (modoOrden) {

            // ── Modo 0: original  ↑ → ↓ ←
            case 0:
            default:
                return new int[][] {
                    {-1,  0},   // arriba
                    { 0, +1},   // derecha
                    {+1,  0},   // abajo
                    { 0, -1}    // izquierda
                };

            // ── Modo 1: derecha primero  → ↓ ← ↑
            case 1:
                return new int[][] {
                    { 0, +1},   // derecha
                    {+1,  0},   // abajo
                    { 0, -1},   // izquierda
                    {-1,  0}    // arriba
                };

            // ── Modo 2: abajo primero  ↓ → ← ↑
            case 2:
                return new int[][] {
                    {+1,  0},   // abajo
                    { 0, +1},   // derecha
                    { 0, -1},   // izquierda
                    {-1,  0}    // arriba
                };

            // ── Modo 3: heurística Manhattan (RETO 5) ─────────
            // Ordena las 4 direcciones de menor a mayor distancia
            // Manhattan al destino → el algoritmo va directo hacia la meta
            case 3: {
                // Construir lista de (distancia, df, dc)
                Integer[] idx = {0, 1, 2, 3};
                Arrays.sort(idx, (a, b) -> {
                    int da = distanciaManhattan(fila + df[a], col + dc[a]);
                    int db = distanciaManhattan(fila + df[b], col + dc[b]);
                    return Integer.compare(da, db);
                });
                int[][] dirs = new int[4][2];
                for (int i = 0; i < 4; i++) {
                    dirs[i][0] = df[idx[i]];
                    dirs[i][1] = dc[idx[i]];
                }
                return dirs;
            }
        }
    }
