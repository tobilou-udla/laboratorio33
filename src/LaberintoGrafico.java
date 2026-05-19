import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class LaberintoGrafico extends JPanel {

    // -- Laberintos predefinidos --------------------------------

    // 5x5  (RETO 1)
    private static final int[][] LAB_5X5 = {
        {0, 0, 1, 0, 0},
        {1, 0, 1, 0, 1},
        {0, 0, 0, 0, 1},
        {0, 1, 1, 1, 0},
        {0, 0, 0, 1, 2}
    };

    // 6x6 original
    private static final int[][] LAB_6X6 = {
        {0, 1, 0, 0, 0, 0},
        {0, 1, 0, 1, 1, 0},
        {0, 0, 0, 0, 1, 0},
        {1, 1, 1, 0, 1, 0},
        {0, 0, 0, 0, 0, 0},
        {0, 1, 1, 1, 1, 2}
    };

    // 10x10  (RETO 1 / 4 / 5)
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

    // 20x20  (RETO 1)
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

    // Imposible: meta rodeada de paredes (RETO 3)
    private static final int[][] LAB_IMPOSIBLE = {
        {0, 0, 0, 0, 0, 0},
        {0, 1, 1, 1, 1, 0},
        {0, 1, 0, 0, 1, 0},
        {0, 1, 0, 2, 1, 0},
        {0, 1, 1, 1, 1, 0},
        {0, 0, 0, 0, 0, 0}
    };

    // -- Estado del laberinto activo ---------------------------
    int[][] laberinto;
    int TAM;

    // -- Metricas ----------------------------------------------
    int  llamadas    = 0;
    int  retrocesos  = 0;
    int  profundidad = 0;
    int  nodos       = 0;
    long inicio;
    long fin;

    // -- Modo de exploracion -----------------------------------
    // 0 = arriba / derecha / abajo / izquierda (original)
    // 1 = derecha primero
    // 2 = abajo primero
    // 3 = heuristica Manhattan
    int modoOrden = 0;

    // -- Posicion de la meta -----------------------------------
    int metaFila = -1;
    int metaCol  = -1;

    // -- Constructor -------------------------------------------
    LaberintoGrafico(int[][] plantilla, int tam, int modo) {
        this.laberinto = copiar(plantilla);
        this.TAM       = tam;
        this.modoOrden = modo;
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

    // -- Lanzador de ventana de laberinto ----------------------
    private static LaberintoGrafico crearVentana(String titulo, int[][] lab, int tam, int modo) {
        JFrame ventana = new JFrame(titulo);
        LaberintoGrafico panel = new LaberintoGrafico(lab, tam, modo);
        ventana.add(panel);
        int ancho = lab[0].length * tam + 20;
        int alto  = lab.length    * tam + 100;
        ventana.setSize(ancho, alto);
        ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
        return panel;
    }

    // ==========================================================
    //  MENU GUI
    // ==========================================================
    private static void mostrarMenu() {

        // -- Colores y fuentes ---------------------------------
        Color BG        = new Color(18, 18, 30);
        Color PANEL_BG  = new Color(28, 28, 45);
        Color ACCENT    = new Color(99, 179, 237);
        Color BTN_BG    = new Color(49, 130, 206);
        Color BTN_HOV   = new Color(66, 153, 225);
        Color BTN_TXT   = Color.WHITE;
        Color TBL_HEAD  = new Color(44, 82, 130);
        Color TBL_ROW1  = new Color(35, 35, 55);
        Color TBL_ROW2  = new Color(28, 28, 45);
        Color TXT_WHITE = Color.WHITE;
        Color TXT_GRAY  = new Color(160, 174, 192);
        Font  FONT_BIG  = new Font("Monospaced", Font.BOLD, 20);
        Font  FONT_MED  = new Font("Monospaced", Font.BOLD, 13);
        Font  FONT_SM   = new Font("Monospaced", Font.PLAIN, 12);

        // -- Ventana principal ---------------------------------
        JFrame frame = new JFrame("Laboratorio - Backtracking");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(700, 620);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);

        // Panel raiz con fondo oscuro
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);
        frame.setContentPane(root);

        // -- Titulo --------------------------------------------
        JLabel titulo = new JLabel("  BACKTRACKING - Laberinto", SwingConstants.LEFT);
        titulo.setFont(FONT_BIG);
        titulo.setForeground(ACCENT);
        titulo.setBorder(BorderFactory.createEmptyBorder(18, 24, 10, 0));
        titulo.setBackground(BG);
        titulo.setOpaque(true);
        root.add(titulo, BorderLayout.NORTH);

        // -- Panel central: botones izq + tabla der ------------
        JPanel centro = new JPanel(new BorderLayout(16, 0));
        centro.setBackground(BG);
        centro.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        root.add(centro, BorderLayout.CENTER);

        // -- Panel de botones ----------------------------------
        JPanel panelBtns = new JPanel();
        panelBtns.setLayout(new BoxLayout(panelBtns, BoxLayout.Y_AXIS));
        panelBtns.setBackground(PANEL_BG);
        panelBtns.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        String[] nombres = {
            "RETO 1 - Impacto del tamano",
            "RETO 2 - Orden de exploracion",
            "RETO 3 - Laberinto imposible",
            "RETO 4 - Visualizacion avanzada",
            "RETO 5 - Heuristica Manhattan"
        };
        String[] descrips = {
            "Compara 5x5, 10x10 y 20x20",
            "Cambia el orden de exploracion",
            "Sin solucion: explosion de llamadas",
            "HUD en pantalla con metricas",
            "Prioriza movimientos hacia la meta"
        };

        JLabel lbRetos = new JLabel("Selecciona un reto:");
        lbRetos.setFont(FONT_MED);
        lbRetos.setForeground(TXT_GRAY);
        lbRetos.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelBtns.add(lbRetos);
        panelBtns.add(Box.createVerticalStrut(10));

        JButton[] btns = new JButton[5];
        for (int i = 0; i < 5; i++) {
            final int reto = i + 1;
            JButton btn = new JButton("<html><b>" + nombres[i] + "</b><br>"
                    + "<font size='2' color='#a0aec0'>" + descrips[i] + "</font></html>");
            btn.setFont(FONT_SM);
            btn.setBackground(BTN_BG);
            btn.setForeground(BTN_TXT);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.setMaximumSize(new Dimension(280, 54));
            btn.setPreferredSize(new Dimension(280, 54));
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { btn.setBackground(BTN_HOV); }
                public void mouseExited(MouseEvent e)  { btn.setBackground(BTN_BG);  }
            });
            btns[i] = btn;
            panelBtns.add(btn);
            panelBtns.add(Box.createVerticalStrut(8));
        }

        centro.add(panelBtns, BorderLayout.WEST);

        // -- Panel de tabla ------------------------------------
        JPanel panelTabla = new JPanel(new BorderLayout(0, 8));
        panelTabla.setBackground(PANEL_BG);
        panelTabla.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        JLabel lbResultados = new JLabel("Resultados:");
        lbResultados.setFont(FONT_MED);
        lbResultados.setForeground(TXT_GRAY);
        panelTabla.add(lbResultados, BorderLayout.NORTH);

        String[] cols = { "Descripcion", "Llamadas", "Retrocesos", "Nodos", "Tiempo (ms)", "Solucion" };
        DefaultTableModel modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabla = new JTable(modelo) {
            // Filas alternadas
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row))
                    c.setBackground(row % 2 == 0 ? TBL_ROW1 : TBL_ROW2);
                c.setForeground(TXT_WHITE);
                return c;
            }
        };
        tabla.setFont(FONT_SM);
        tabla.setRowHeight(24);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setBackground(TBL_ROW1);
        tabla.setForeground(TXT_WHITE);
        tabla.setSelectionBackground(new Color(66, 153, 225, 120));
        tabla.getTableHeader().setFont(FONT_MED);
        tabla.getTableHeader().setBackground(TBL_HEAD);
        tabla.getTableHeader().setForeground(TXT_WHITE);
        tabla.getTableHeader().setReorderingAllowed(false);

        // Anchos de columnas
        int[] anchos = { 180, 70, 80, 60, 90, 65 };
        for (int i = 0; i < anchos.length; i++)
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBackground(PANEL_BG);
        scroll.getViewport().setBackground(TBL_ROW1);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 90)));
        panelTabla.add(scroll, BorderLayout.CENTER);

        // Boton limpiar tabla
        JButton btnLimpiar = new JButton("Limpiar tabla");
        btnLimpiar.setFont(FONT_SM);
        btnLimpiar.setBackground(new Color(80, 80, 110));
        btnLimpiar.setForeground(TXT_WHITE);
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setBorderPainted(false);
        btnLimpiar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLimpiar.addActionListener(e -> modelo.setRowCount(0));
        panelTabla.add(btnLimpiar, BorderLayout.SOUTH);

        centro.add(panelTabla, BorderLayout.CENTER);

        // -- Barra de estado abajo -----------------------------
        JLabel status = new JLabel("  Listo. Elige un reto para comenzar.");
        status.setFont(FONT_SM);
        status.setForeground(TXT_GRAY);
        status.setBackground(new Color(12, 12, 22));
        status.setOpaque(true);
        status.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 0));
        root.add(status, BorderLayout.SOUTH);

        frame.setVisible(true);

        // -- Acciones de cada boton ----------------------------

        // RETO 1
        btns[0].addActionListener(e -> {
            btns[0].setEnabled(false);
            status.setText("  Ejecutando RETO 1...");
            new Thread(() -> {
                int[][][] labs = { LAB_5X5, LAB_10X10, LAB_20X20 };
                int[]   tams   = { 80, 60, 30 };
                String[] noms  = { "5x5", "10x10", "20x20" };
                for (int i = 0; i < labs.length; i++) {
                    final int fi = i;
                    LaberintoGrafico panel =
                        crearVentana("RETO 1 - " + noms[fi], labs[fi], tams[fi], 0);
                    panel.inicio = System.nanoTime();
                    boolean sol  = panel.resolver(0, 0);
                    panel.fin    = System.nanoTime();
                    panel.repaint();
                    double ms = (panel.fin - panel.inicio) / 1_000_000.0;
                    final String[] fila = {
                        "R1 Laberinto " + noms[fi],
                        String.valueOf(panel.llamadas),
                        String.valueOf(panel.retrocesos),
                        String.valueOf(panel.nodos),
                        String.format("%.3f", ms),
                        sol ? "SI" : "NO"
                    };
                    SwingUtilities.invokeLater(() -> modelo.addRow(fila));
                    try { Thread.sleep(2000); } catch (InterruptedException ex) {}
                }
                SwingUtilities.invokeLater(() -> {
                    btns[0].setEnabled(true);
                    status.setText("  RETO 1 completado.");
                });
            }).start();
        });

        // RETO 2
        btns[1].addActionListener(e -> {
            btns[1].setEnabled(false);
            status.setText("  Ejecutando RETO 2...");
            new Thread(() -> {
                String[] modos = { "Original", "Derecha primero", "Abajo primero" };
                for (int m = 0; m < 3; m++) {
                    final int fm = m;
                    LaberintoGrafico panel =
                        crearVentana("RETO 2 - " + modos[fm], LAB_6X6, 80, fm);
                    panel.inicio = System.nanoTime();
                    boolean sol  = panel.resolver(0, 0);
                    panel.fin    = System.nanoTime();
                    panel.repaint();
                    double ms = (panel.fin - panel.inicio) / 1_000_000.0;
                    final String[] fila = {
                        "R2 " + modos[fm],
                        String.valueOf(panel.llamadas),
                        String.valueOf(panel.retrocesos),
                        String.valueOf(panel.nodos),
                        String.format("%.3f", ms),
                        sol ? "SI" : "NO"
                    };
                    SwingUtilities.invokeLater(() -> modelo.addRow(fila));
                    try { Thread.sleep(3000); } catch (InterruptedException ex) {}
                }
                SwingUtilities.invokeLater(() -> {
                    btns[1].setEnabled(true);
                    status.setText("  RETO 2 completado.");
                });
            }).start();
        });

        // RETO 3
        btns[2].addActionListener(e -> {
            btns[2].setEnabled(false);
            status.setText("  Ejecutando RETO 3 - Laberinto imposible...");
            new Thread(() -> {
                LaberintoGrafico panel =
                    crearVentana("RETO 3 - Imposible", LAB_IMPOSIBLE, 80, 0);
                panel.inicio = System.nanoTime();
                boolean sol  = panel.resolver(0, 0);
                panel.fin    = System.nanoTime();
                panel.repaint();
                double ms = (panel.fin - panel.inicio) / 1_000_000.0;
                final String[] fila = {
                    "R3 Imposible (explosion)",
                    String.valueOf(panel.llamadas),
                    String.valueOf(panel.retrocesos),
                    String.valueOf(panel.nodos),
                    String.format("%.3f", ms),
                    sol ? "SI" : "NO"
                };
                SwingUtilities.invokeLater(() -> {
                    modelo.addRow(fila);
                    btns[2].setEnabled(true);
                    status.setText("  RETO 3 completado. Sin solucion - " + panel.llamadas + " llamadas.");
                });
            }).start();
        });

        // RETO 4
        btns[3].addActionListener(e -> {
            btns[3].setEnabled(false);
            status.setText("  Ejecutando RETO 4 - Visualizacion avanzada...");
            new Thread(() -> {
                LaberintoGrafico panel =
                    crearVentana("RETO 4 - Visualizacion avanzada", LAB_10X10, 60, 0);
                panel.inicio = System.nanoTime();
                boolean sol  = panel.resolver(0, 0);
                panel.fin    = System.nanoTime();
                panel.repaint();
                double ms = (panel.fin - panel.inicio) / 1_000_000.0;
                final String[] fila = {
                    "R4 Visualizacion 10x10",
                    String.valueOf(panel.llamadas),
                    String.valueOf(panel.retrocesos),
                    String.valueOf(panel.nodos),
                    String.format("%.3f", ms),
                    sol ? "SI" : "NO"
                };
                SwingUtilities.invokeLater(() -> {
                    modelo.addRow(fila);
                    btns[3].setEnabled(true);
                    status.setText("  RETO 4 completado.");
                });
            }).start();
        });

        // RETO 5
        btns[4].addActionListener(e -> {
            btns[4].setEnabled(false);
            status.setText("  Ejecutando RETO 5 - Heuristica Manhattan...");
            new Thread(() -> {
                // Con heuristica
                LaberintoGrafico panel =
                    crearVentana("RETO 5 - Heuristica Manhattan", LAB_10X10, 60, 3);
                panel.inicio = System.nanoTime();
                boolean sol  = panel.resolver(0, 0);
                panel.fin    = System.nanoTime();
                panel.repaint();
                double ms = (panel.fin - panel.inicio) / 1_000_000.0;
                final String[] fila1 = {
                    "R5 Manhattan (heuristica)",
                    String.valueOf(panel.llamadas),
                    String.valueOf(panel.retrocesos),
                    String.valueOf(panel.nodos),
                    String.format("%.3f", ms),
                    sol ? "SI" : "NO"
                };
                SwingUtilities.invokeLater(() -> modelo.addRow(fila1));
                try { Thread.sleep(1500); } catch (InterruptedException ex) {}

                // Sin heuristica (comparativa)
                LaberintoGrafico panelBase =
                    crearVentana("RETO 5 - Sin heuristica (comparativa)", LAB_10X10, 60, 0);
                panelBase.inicio = System.nanoTime();
                boolean sol2     = panelBase.resolver(0, 0);
                panelBase.fin    = System.nanoTime();
                panelBase.repaint();
                double ms2 = (panelBase.fin - panelBase.inicio) / 1_000_000.0;
                final String[] fila2 = {
                    "R5 Original (sin heuristica)",
                    String.valueOf(panelBase.llamadas),
                    String.valueOf(panelBase.retrocesos),
                    String.valueOf(panelBase.nodos),
                    String.format("%.3f", ms2),
                    sol2 ? "SI" : "NO"
                };
                SwingUtilities.invokeLater(() -> {
                    modelo.addRow(fila2);
                    btns[4].setEnabled(true);
                    status.setText("  RETO 5 completado. Compara las dos filas en la tabla.");
                });
            }).start();
        });
    }

    // -- main --------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> mostrarMenu());
    }

    // -- paintComponent: dibuja laberinto + HUD de metricas ---
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        int filas = laberinto.length;
        int cols  = laberinto[0].length;

        // Dibujar celdas
        for (int fila = 0; fila < filas; fila++) {
            for (int col = 0; col < cols; col++) {

                switch (laberinto[fila][col]) {
                    case 0:  g.setColor(Color.WHITE);      break;
                    case 1:  g.setColor(Color.BLACK);      break;
                    case 2:  g.setColor(Color.BLUE);       break;
                    case 9:  g.setColor(Color.GREEN);      break;
                    case 5:  g.setColor(Color.RED);        break;
                    default: g.setColor(Color.LIGHT_GRAY); break;
                }

                g.fillRect(col * TAM, fila * TAM, TAM, TAM);
                g.setColor(Color.GRAY);
                g.drawRect(col * TAM, fila * TAM, TAM, TAM);
            }
        }

        // HUD de metricas al pie del panel
        int hudY   = filas * TAM + 4;
        int panelW = cols  * TAM;
        int hudH   = 72;

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, hudY, panelW, hudH);

        g.setFont(new Font("Monospaced", Font.BOLD, 13));

        String[] modoNom = {
            "Original: arriba/der/abajo/izq",
            "Derecha primero",
            "Abajo primero",
            "Heuristica Manhattan"
        };
        String modo = (modoOrden >= 0 && modoOrden < modoNom.length)
                      ? modoNom[modoOrden] : "?";

        String[] lineas = {
            "Llamadas: "    + llamadas    + "   Retrocesos: " + retrocesos,
            "Profundidad: " + profundidad + "   Nodos: "      + nodos,
            "Modo: "        + modo
        };

        int lineH = 20;
        for (int i = 0; i < lineas.length; i++) {
            g.setColor(Color.BLACK);
            g.drawString(lineas[i], 9, hudY + 20 + i * lineH + 1);
            g.setColor(Color.YELLOW);
            g.drawString(lineas[i], 8, hudY + 20 + i * lineH);
        }
    }

    // -- resolver: backtracking con metricas, modos y heuristica
    public boolean resolver(int fila, int col) {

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

        // Marcar como visitado
        laberinto[fila][col] = 9;
        nodos++;

        repaint();
        dormir();

        // Obtener orden de direcciones segun modo activo
        int[][] dirs = obtenerDirecciones(fila, col);

        for (int[] d : dirs) {
            if (resolver(fila + d[0], col + d[1])) {
                profundidad--;
                return true;
            }
        }

        // BACKTRACKING VISUAL
        retrocesos++;
        laberinto[fila][col] = 5;

        repaint();
        dormir();

        profundidad--;
        return false;
    }

    // =========================================================
    //  METODOS AUXILIARES
    //
    //  distanciaManhattan(f, c) - RETO 5
    //    Calcula la distancia Manhattan desde (f,c) hasta la meta.
    //    Se usa para ordenar las direcciones de exploracion
    //    priorizando la que mas acerca al agente a la salida.
    //
    //  obtenerDirecciones(f, c) - RETO 2 y RETO 5
    //    Devuelve las 4 direcciones posibles en el orden
    //    determinado por modoOrden:
    //      0 -> original  : arriba, derecha, abajo, izquierda
    //      1 -> derecha primero
    //      2 -> abajo primero
    //      3 -> Manhattan : ordena dinamicamente por distancia a meta
    // =========================================================

    // Distancia Manhattan al objetivo
    private int distanciaManhattan(int fila, int col) {
        return Math.abs(fila - metaFila) + Math.abs(col - metaCol);
    }

    // Selector de orden de direcciones
    private int[][] obtenerDirecciones(int fila, int col) {

        int[] df = { -1,  0, +1,  0 };
        int[] dc = {  0, +1,  0, -1 };

        switch (modoOrden) {

            // Modo 0: original  arriba / derecha / abajo / izquierda
            case 0:
            default:
                return new int[][] {
                    {-1,  0},   // arriba
                    { 0, +1},   // derecha
                    {+1,  0},   // abajo
                    { 0, -1}    // izquierda
                };

            // Modo 1: derecha primero
            case 1:
                return new int[][] {
                    { 0, +1},   // derecha
                    {+1,  0},   // abajo
                    { 0, -1},   // izquierda
                    {-1,  0}    // arriba
                };

            // Modo 2: abajo primero
            case 2:
                return new int[][] {
                    {+1,  0},   // abajo
                    { 0, +1},   // derecha
                    { 0, -1},   // izquierda
                    {-1,  0}    // arriba
                };

            // Modo 3: heuristica Manhattan (RETO 5)
            // Ordena las 4 direcciones de menor a mayor distancia
            // Manhattan al destino -> el algoritmo va directo hacia la meta
            case 3: {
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

    // -- dormir: pausa adaptativa segun tamano del laberinto --
    public void dormir() {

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
