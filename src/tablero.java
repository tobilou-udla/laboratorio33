    // ── paintComponent — RETO 4: Visualización avanzada ──────
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        int filas = laberinto.length;
        int cols  = laberinto[0].length;

        // ── Dibujar celdas ────────────────────────────────────
        for (int fila = 0; fila < filas; fila++) {
            for (int col = 0; col < cols; col++) {

                switch (laberinto[fila][col]) {
                    case 0: g.setColor(Color.WHITE);       break;
                    case 1: g.setColor(Color.BLACK);       break;
                    case 2: g.setColor(Color.BLUE);        break;
                    case 9: g.setColor(Color.GREEN);       break;
                    case 5: g.setColor(Color.RED);         break;
                    default: g.setColor(Color.LIGHT_GRAY); break;
                }

                g.fillRect(col * TAM, fila * TAM, TAM, TAM);
                g.setColor(Color.GRAY);
                g.drawRect(col * TAM, fila * TAM, TAM, TAM);
            }
        }

        // ── HUD de métricas (RETO 4) ──────────────────────────
        int hudY     = filas * TAM + 4;
        int panelW   = cols  * TAM;
        int hudH     = 68;

        // Fondo semitransparente
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, hudY, panelW, hudH);

        // Texto de métricas
        g.setFont(new Font("Monospaced", Font.BOLD, 13));

        String[] modoNom = { "Original ↑→↓←", "Derecha primero →↓←↑",
                              "Abajo primero ↓→←↑", "Heurística Manhattan" };
        String modo = (modoOrden >= 0 && modoOrden < modoNom.length)
                      ? modoNom[modoOrden] : "?";

        String[] lineas = {
            "Llamadas: "    + llamadas   + "    Retrocesos: " + retrocesos,
            "Profundidad: " + profundidad + "    Nodos: "     + nodos,
            "Modo: "        + modo
        };

        int lineH = 18;
        for (int i = 0; i < lineas.length; i++) {
            // Sombra
            g.setColor(Color.BLACK);
            g.drawString(lineas[i], 9, hudY + 18 + i * lineH + 1);
            // Texto
            g.setColor(Color.YELLOW);
            g.drawString(lineas[i], 8, hudY + 18 + i * lineH);
        }
    }
