import javax.swing.*;
import java.awt.*;
import java.util.*;

public class LaberintoGrafico extends JPanel {

    // =========================================================
    //  SELECTOR DE RETO  (cambiar entre 1 y 5)
    // =========================================================
    private static final int RETO = 1;

    // ── Laberintos predefinidos ────────────────────────────────

    // 5×5  (RETO 1)
    private static final int[][] LAB_5X5 = {
        {0, 0, 1, 0, 0},
        {1, 0, 1, 0, 1},
        {0, 0, 0, 0, 1},
        {0, 1, 1, 1, 0},
        {0, 0, 0, 1, 2}
    };

    // 6×6 original
    private static final int[][] LAB_6X6 = {
        {0, 1, 0, 0, 0, 0},
        {0, 1, 0, 1, 1, 0},
        {0, 0, 0, 0, 1, 0},
        {1, 1, 1, 0, 1, 0},
        {0, 0, 0, 0, 0, 0},
        {0, 1, 1, 1, 1, 2}
    };

    // 10×10  (RETO 1 / 4 / 5)
    private static final int[][] LAB_10X10 = {
        {0, 0, 1, 0, 0, 0, 1, 0, 0, 0},
        {1, 0, 1, 0, 1, 0, 1, 0, 1, 0},
        {0, 0, 0, 0, 1, 0, 0, 0, 1, 0},
        {0, 1, 1, 1, 1, 1, 1, 0, 1, 0},
        {0, 0, 0, 0, 0, 0, 1, 0, 0, 0},
        {1, 1, 1, 1, 0, 1, 1, 1, 1, 0},
        {0, 0, 0, 1, 0, 0, 0, 0, 1, 0},
        {0, 1, 0, 1, 1, 1, 0, 1, 1, 0},
        {0, 1, 0, 0, 0, 1, 0, 0, 0, 0},
        {0, 1, 1, 1, 0, 1, 1, 1, 1, 2}
    };

    // 20×20  (RETO 1)
    private static final int[][] LAB_20X20 = {
        {0,0,0,1,0,0,0,0,0,1,0,0,0,1,0,0,0,0,0,0},
        {1,1,0,1,0,1,1,1,0,1,0,1,0,1,0,1,1,1,1,0},
        {0,0,0,0,0,0,0,1,0,0,0,1,0,0,0,0,0,0,1,0},
        {0,1,1,1,1,1,0,1,1,1,0,1,1,1,1,1,1,0,1,0},
        {0,0,0,0,0,1,0,0,0,1,0,0,0,0,0,0,1,0,1,0},
        {1,1,1,1,0,1,1,1,0,1,1,1,1,1,0,1,1,0,1,0},
        {0,0,0,1,0,0,0,1,0,0,0,0,0,1,0,0,0,0,1,0},
        {0,1,0,1,1,1,0,1,1,1,1,1,0,1,1,1,1,0,1,0},
        {0,1,0,0,0,1,0,0,0,0,0,1,0,0,0,0,1,0,1,0},
        {0,1,1,1,0,1,1,1,1,1,0,1,0,1,1,0,1,0,0,0},
        {0,0,0,1,0,0,0,0,0,1,0,0,0,1,0,0,1,1,1,0},
        {1,1,0,1,1,1,1,1,0,1,1,1,0,1,0,1,0,0,1,0},
        {0,1,0,0,0,0,0,1,0,0,0,1,0,0,0,1,0,1,0,0},
        {0,1,1,1,1,1,0,1,1,1,0,1,1,1,0,1,0,1,1,0},
        {0,0,0,0,0,1,0,0,0,1,0,0,0,1,0,0,0,0,1,0},
        {1,1,1,1,0,1,1,1,0,1,1,1,0,1,1,1,1,0,1,0},
        {0,0,0,1,0,0,0,1,0,0,0,1,0,0,0,0,1,0,0,0},
        {0,1,0,1,1,1,0,0,0,1,0,1,1,1,1,0,1,1,1,0},
        {0,1,0,0,0,0,0,1,0,1,0,0,0,0,1,0,0,0,0,0},
        {0,1,1,1,1,1,1,1,0,1,1,1,1,0,1,1,1,1,1,2}
    };

    // Imposible: meta rodeada de paredes  (RETO 3)
    private static final int[][] LAB_IMPOSIBLE = {
        {0, 0, 0, 0, 0, 0},
        {0, 1, 1, 1, 1, 0},
        {0, 1, 0, 0, 1, 0},
        {0, 1, 0, 2, 1, 0},
        {0, 1, 1, 1, 1, 0},
        {0, 0, 0, 0, 0, 0}
    };

    // ── Estado del laberinto activo ────────────────────────────
    int[][] laberinto;
    int TAM;

    // ── Métricas ───────────────────────────────────────────────
    int  llamadas       = 0;
    int  retrocesos     = 0;
    int  profundidad    = 0;
    int  nodos          = 0;
    long inicio;
    long fin;

    // ── Modo de exploración ────────────────────────────────────
    // 0 = arriba/derecha/abajo/izquierda (original)
    // 1 = derecha primero
    // 2 = abajo primero
    // 3 = heurística Manhattan
    int modoOrden = 0;

    // ── Posición de la meta ────────────────────────────────────
    int metaFila = -1;
    int metaCol  = -1;

    // ── Constructor ───────────────────────────────────────────
    LaberintoGrafico(int[][] plantilla, int tam, int modo) {
        // Copia profunda para no contaminar el array estático
        this.laberinto = copiar(plantilla);
        this.TAM       = tam;
        this.modoOrden = modo;
        // Localizar la meta
        for (int f = 0; f < laberinto.length; f++)
            for (int c = 0; c < laberinto[0].length; c++)
                if (laberinto[f][c] == 2) { metaFila = f; metaCol = c; }
    }

    private static int[][] copiar(int[][] src) {
        int[][] dst = new int[src.length][src[0].length];
        for (int i = 0; i < src.length; i++)
            dst[i] = Arrays.copyOf(src[i], src[i].length);
        return dst;
    }

    // ── Lanzador de ventana ───────────────────────────────────
    private static LaberintoGrafico crearVentana(String titulo, int[][] lab, int tam, int modo) {
        JFrame ventana = new JFrame(titulo);
        LaberintoGrafico panel = new LaberintoGrafico(lab, tam, modo);
        ventana.add(panel);
        int ancho = lab[0].length * tam + 20;
        int alto  = lab.length    * tam + 80;   // espacio extra para HUD
        ventana.setSize(ancho, alto);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
        return panel;
    }

    // ── main ──────────────────────────────────────────────────
    public static void main(String[] args) throws InterruptedException {

        switch (RETO) {

            // ── RETO 1: impacto del tamaño ─────────────────────
            case 1: {
                int[][][] labs = { LAB_5X5, LAB_10X10, LAB_20X20 };
                int[]   tams   = { 80,       60,        30        };
                String[] noms  = { "5×5",   "10×10",   "20×20"   };

                for (int i = 0; i < labs.length; i++) {
                    System.out.println("\n========================================");
                    System.out.println(" RETO 1 — Laberinto " + noms[i]);
                    System.out.println("========================================");
                    LaberintoGrafico panel =
                        crearVentana("RETO 1 — " + noms[i], labs[i], tams[i], 0);
                    panel.inicio = System.nanoTime();
                    boolean sol  = panel.resolver(0, 0);
                    panel.fin    = System.nanoTime();
                    panel.repaint();
                    System.out.println("  Solución encontrada : " + sol);
                    System.out.println("  Llamadas recursivas : " + panel.llamadas);
                    System.out.println("  Retrocesos          : " + panel.retrocesos);
                    System.out.printf ("  Tiempo              : %.3f ms%n",
                                       (panel.fin - panel.inicio) / 1_000_000.0);
                    // Pausa entre ventanas para que el usuario pueda observar
                    Thread.sleep(2000);
                }
                break;
            }

            // ── RETO 2: orden de exploración ──────────────────
            case 2: {
                String[] modos = { "Original (↑→↓←)", "Derecha primero (→↓←↑)", "Abajo primero (↓→←↑)" };
                for (int m = 0; m < 3; m++) {
                    System.out.println("\n========================================");
                    System.out.println(" RETO 2 — Modo " + m + ": " + modos[m]);
                    System.out.println("========================================");
                    LaberintoGrafico panel =
                        crearVentana("RETO 2 — " + modos[m], LAB_6X6, 80, m);
                    panel.inicio = System.nanoTime();
                    boolean sol  = panel.resolver(0, 0);
                    panel.fin    = System.nanoTime();
                    panel.repaint();
                    System.out.println("  Solución encontrada : " + sol);
                    System.out.println("  Llamadas recursivas : " + panel.llamadas);
                    System.out.println("  Retrocesos          : " + panel.retrocesos);
                    System.out.printf ("  Tiempo              : %.3f ms%n",
                                       (panel.fin - panel.inicio) / 1_000_000.0);
                    Thread.sleep(3000);
                }
                break;
            }

            // ── RETO 3: laberinto imposible ────────────────────
            case 3: {
                System.out.println("\n========================================");
                System.out.println(" RETO 3 — Laberinto IMPOSIBLE");
                System.out.println("========================================");
                LaberintoGrafico panel =
                    crearVentana("RETO 3 — Imposible", LAB_IMPOSIBLE, 80, 0);
                panel.inicio = System.nanoTime();
                boolean sol  = panel.resolver(0, 0);
                panel.fin    = System.nanoTime();
                panel.repaint();
                System.out.println("  Solución encontrada : " + sol);
                System.out.println("  >> EXPLOSIÓN DE LLAMADAS <<");
                System.out.println("  Llamadas recursivas : " + panel.llamadas);
                System.out.println("  Retrocesos          : " + panel.retrocesos);
                System.out.printf ("  Tiempo              : %.3f ms%n",
                                   (panel.fin - panel.inicio) / 1_000_000.0);
                break;
            }

            // ── RETO 4: visualización avanzada ────────────────
            case 4: {
                System.out.println("\n========================================");
                System.out.println(" RETO 4 — Visualización avanzada 10×10");
                System.out.println("========================================");
                LaberintoGrafico panel =
                    crearVentana("RETO 4 — Visualización avanzada", LAB_10X10, 60, 0);
                panel.inicio = System.nanoTime();
                boolean sol  = panel.resolver(0, 0);
                panel.fin    = System.nanoTime();
                panel.repaint();
                System.out.println("  Solución encontrada : " + sol);
                System.out.println("  Llamadas recursivas : " + panel.llamadas);
                System.out.println("  Retrocesos          : " + panel.retrocesos);
                System.out.println("  Nodos explorados    : " + panel.nodos);
                System.out.printf ("  Tiempo              : %.3f ms%n",
                                   (panel.fin - panel.inicio) / 1_000_000.0);
                break;
            }

            // ── RETO 5: heurística Manhattan ──────────────────
            case 5: {
                System.out.println("\n========================================");
                System.out.println(" RETO 5 — Heurística Manhattan 10×10");
                System.out.println("========================================");
                LaberintoGrafico panel =
                    crearVentana("RETO 5 — Heurística Manhattan", LAB_10X10, 60, 3);
                panel.inicio = System.nanoTime();
                boolean sol  = panel.resolver(0, 0);
                panel.fin    = System.nanoTime();
                panel.repaint();
                System.out.println("  Solución encontrada : " + sol);
                System.out.println("  Llamadas recursivas : " + panel.llamadas);
                System.out.println("  Retrocesos          : " + panel.retrocesos);
                System.out.println("  Nodos explorados    : " + panel.nodos);
                System.out.printf ("  Tiempo              : %.3f ms%n",
                                   (panel.fin - panel.inicio) / 1_000_000.0);

                // Comparar con modo estándar
                System.out.println("\n  --- Comparativa modo original (modoOrden=0) ---");
                LaberintoGrafico panelBase =
                    crearVentana("RETO 5 — Comparativa (sin heurística)", LAB_10X10, 60, 0);
                panelBase.inicio = System.nanoTime();
                boolean sol2     = panelBase.resolver(0, 0);
                panelBase.fin    = System.nanoTime();
                panelBase.repaint();
                System.out.println("  Solución encontrada : " + sol2);
                System.out.println("  Llamadas recursivas : " + panelBase.llamadas);
                System.out.println("  Retrocesos          : " + panelBase.retrocesos);
                System.out.printf ("  Tiempo              : %.3f ms%n",
                                   (panelBase.fin - panelBase.inicio) / 1_000_000.0);
                break;
            }

            default:
                System.out.println("RETO inválido. Usa un valor entre 1 y 5.");
        }
    }
