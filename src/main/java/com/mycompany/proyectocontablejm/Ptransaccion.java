package com.mycompany.proyectocontablejm;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.JTextField;
import javax.swing.JComboBox;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Ptransaccion extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(
                    Ptransaccion.class.getName()
            );

    private final Color AZUL = new Color(29, 67, 199);
    private final Color AZUL_OSCURO = new Color(14, 43, 104);
    private final Color AMARILLO = new Color(255, 210, 71);
    private final Color FONDO = new Color(244, 248, 255);
    private final Color BORDE = new Color(157, 193, 238);
    private final Color CORAL = new Color(232, 92, 103);
    private JTable tablaMovimientos;

    public Ptransaccion() {
        initComponents();
        decorarPantalla();
    }

    private void decorarPantalla() {
        setTitle("JM Contable | Registro de transacciones");
        setMinimumSize(new Dimension(1100, 700));
        setSize(1200, 760);

        setJMenuBar(null);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(FONDO);

        getContentPane().add(crearMenu(), BorderLayout.NORTH);
        getContentPane().add(crearContenido(), BorderLayout.CENTER);

        setLocationRelativeTo(null);

        revalidate();
        repaint();
    }

    private JPanel crearMenu() {
        JPanel barraCompleta = new JPanel(new BorderLayout());
        barraCompleta.setBackground(AZUL);
        barraCompleta.setOpaque(true);
        barraCompleta.setPreferredSize(new Dimension(1, 64));
        barraCompleta.setBorder(
                BorderFactory.createMatteBorder(0, 0, 5, 0, AMARILLO)
        );

        JMenuBar barraAzul = new JMenuBar();
        barraAzul.setBackground(AZUL);
        barraAzul.setOpaque(true);
        barraAzul.setBorder(
                BorderFactory.createEmptyBorder(0, 18, 0, 0)
        );

        JMenu[] menus = {
            MMantenimiento1, jMenu3, jMenu6, jMenu7
        };

        String[] textos = {
            "Mantenimiento",
            "Movimiento",
            "Procesos",
            "Consultas"
        };

        String[] iconos = {
            "Mantenimiento.png",
            "Movimiento.png",
            "Procesos.png",
            "Consultas_1.png"
        };

        for (int i = 0; i < menus.length; i++) {
            JMenu menu = menus[i];

            menu.setText(textos[i]);
            menu.setIcon(cargarIconoMenu(iconos[i]));
            menu.setIconTextGap(10);
            menu.setForeground(Color.WHITE);
            menu.setBackground(AZUL);
            menu.setOpaque(true);
            menu.setFont(new Font("Bahnschrift", Font.BOLD, 17));
            menu.setBorder(
                    BorderFactory.createEmptyBorder(17, 25, 17, 25)
            );

            menu.getPopupMenu().setBackground(Color.WHITE);
            menu.getPopupMenu().setBorder(
                    BorderFactory.createLineBorder(BORDE)
            );

            for (int j = 0; j < menu.getItemCount(); j++) {
                JMenuItem opcion = menu.getItem(j);

                if (opcion != null) {
                    opcion.setBackground(Color.WHITE);
                    opcion.setForeground(AZUL_OSCURO);
                    opcion.setOpaque(true);
                    opcion.setFont(
                            new Font("Bahnschrift", Font.PLAIN, 14)
                    );
                    opcion.setBorder(
                            BorderFactory.createEmptyBorder(
                                    11, 18, 11, 32
                            )
                    );
                }
            }

            barraAzul.add(menu);
        }

        barraCompleta.add(barraAzul, BorderLayout.CENTER);

        return barraCompleta;
    }

    private JPanel crearContenido() {
        JPanel contenido = new JPanel();
        contenido.setBackground(FONDO);
        contenido.setBorder(
                BorderFactory.createEmptyBorder(28, 42, 30, 42)
        );
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        JLabel ruta = new JLabel("Movimiento  /  Transacciones");
        ruta.setFont(new Font("Bahnschrift", Font.BOLD, 14));
        ruta.setForeground(AZUL);
        ruta.setAlignmentX(Component.LEFT_ALIGNMENT);

        jLabel1.setText("Registro de transacciones");
        jLabel1.setFont(new Font("Bahnschrift", Font.BOLD, 31));
        jLabel1.setForeground(AZUL_OSCURO);
        jLabel1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Registra los movimientos contables del día."
        );
        subtitulo.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        subtitulo.setForeground(new Color(93, 108, 137));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenido.add(ruta);
        contenido.add(Box.createRigidArea(new Dimension(1, 10)));
        contenido.add(jLabel1);
        contenido.add(Box.createRigidArea(new Dimension(1, 5)));
        contenido.add(subtitulo);
        contenido.add(Box.createRigidArea(new Dimension(1, 22)));
        contenido.add(crearTarjetaDocumento());
        contenido.add(Box.createRigidArea(new Dimension(1, 14)));
        contenido.add(crearTarjetaDetalle());
        contenido.add(Box.createRigidArea(new Dimension(1, 16)));
        contenido.add(crearPie());

        return contenido;
    }

    private JPanel crearTarjetaDocumento() {
        jPanel2.removeAll();
        jPanel2.setBackground(Color.WHITE);
        jPanel2.setAlignmentX(Component.LEFT_ALIGNMENT);
        jPanel2.setMaximumSize(new Dimension(2000, 205));
        jPanel2.setLayout(new GridBagLayout());
        jPanel2.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(BORDE, 18, 1),
                        BorderFactory.createEmptyBorder(17, 20, 17, 20)
                )
        );

        jLabel2.setText("Datos del documento");
        jLabel2.setFont(new Font("Bahnschrift", Font.BOLD, 21));
        jLabel2.setForeground(AZUL_OSCURO);

        jLabel9.setText("N.º documento");
        jLabel12.setText("Tipo de documento");
        jLabel13.setText("Fecha");
        jLabel14.setText("Hora");
        jLabel11.setText("Descripción");
        jLabel15.setText("Monto");

        estiloEtiqueta(jLabel9);
        estiloEtiqueta(jLabel12);
        estiloEtiqueta(jLabel13);
        estiloEtiqueta(jLabel14);
        estiloEtiqueta(jLabel11);
        estiloEtiqueta(jLabel15);

        estiloCampo(TNumero);
        estiloCampo(TDescripcion);
        estiloCampo(Thora);
        estiloCampo(TMonto);
        estiloFecha(Tfecha);
        estiloCombo(TtipoD);

        GridBagConstraints c = crearRestricciones();

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 4;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 14, 0);
        jPanel2.add(jLabel2, c);

        agregarCelda(jPanel2, jLabel9, TNumero, 0, 1, 1);
        agregarCelda(jPanel2, jLabel12, TtipoD, 1, 1, 1);
        agregarCelda(jPanel2, jLabel13, Tfecha, 2, 1, 1);
        agregarCelda(jPanel2, jLabel14, Thora, 3, 1, 1);

        agregarCelda(jPanel2, jLabel11, TDescripcion, 0, 2, 3);
        agregarCelda(jPanel2, jLabel15, TMonto, 3, 2, 1);

        return jPanel2;
    }

   private JPanel crearTarjetaDetalle() {
    jPanel3.removeAll();
    jPanel3.setBackground(Color.WHITE);
    jPanel3.setAlignmentX(Component.LEFT_ALIGNMENT);
    jPanel3.setMaximumSize(new Dimension(2000, 420));
    jPanel3.setLayout(new GridBagLayout());
    jPanel3.setBorder(
            BorderFactory.createCompoundBorder(
                    new RoundedBorder(BORDE, 18, 1),
                    BorderFactory.createEmptyBorder(17, 20, 17, 20)
            )
    );

    jLabel3.setText("Detalle de la transacción");
    jLabel3.setFont(new Font("Bahnschrift", Font.BOLD, 21));
    jLabel3.setForeground(AZUL_OSCURO);

    jLabel5.setText("N.º cuenta");
    jLabel6.setText("Cuenta contable");
    jLabel4.setText("Débito");
    jLabel7.setText("Crédito");
    jLabel8.setText("Comentario");

    estiloEtiqueta(jLabel5);
    estiloEtiqueta(jLabel6);
    estiloEtiqueta(jLabel4);
    estiloEtiqueta(jLabel7);
    estiloEtiqueta(jLabel8);

    estiloCampo(TNcuenta);
    estiloCampo(TCuenta);
    estiloCampo(Tdebito1);
    estiloCampo(Tcredito);
    estiloCampo(TComentario);

    Talinea.setText("+ Agregar línea");
    decorarBotonBorde(Talinea, AZUL);

    GridBagConstraints c = crearRestricciones();

    c.gridx = 0;
    c.gridy = 0;
    c.gridwidth = 6;
    c.weightx = 1;
    c.insets = new Insets(0, 0, 14, 0);
    jPanel3.add(jLabel3, c);

    agregarCelda(jPanel3, jLabel5, TNcuenta, 0, 1, 1);
    agregarCelda(jPanel3, jLabel6, TCuenta, 1, 1, 1);
    agregarCelda(jPanel3, jLabel4, Tdebito1, 2, 1, 1);
    agregarCelda(jPanel3, jLabel7, Tcredito, 3, 1, 1);
    agregarCelda(jPanel3, jLabel8, TComentario, 4, 1, 1);

    c.gridx = 5;
    c.gridy = 3;
    c.weightx = 0.25;
    c.insets = new Insets(25, 8, 0, 0);
    c.fill = GridBagConstraints.HORIZONTAL;
    jPanel3.add(Talinea, c);

    JLabel tituloTabla = new JLabel("Movimientos agregados");
    tituloTabla.setFont(new Font("Bahnschrift", Font.BOLD, 17));
    tituloTabla.setForeground(AZUL_OSCURO);

    c.gridx = 0;
    c.gridy = 4;
    c.gridwidth = 6;
    c.weightx = 1;
    c.insets = new Insets(20, 0, 8, 0);
    jPanel3.add(tituloTabla, c);

    DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{
                "N.º doc.",
                "Sec.",
                "Cuenta contable",
                "Valor débito",
                "Valor crédito",
                "Comentario"
            },
            0
    ) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    tablaMovimientos = new JTable(modelo);

    tablaMovimientos.setFont(
            new Font("Bahnschrift", Font.PLAIN, 13)
    );
    tablaMovimientos.setForeground(new Color(35, 46, 75));
    tablaMovimientos.setBackground(Color.WHITE);
    tablaMovimientos.setRowHeight(25);
    tablaMovimientos.setShowGrid(false);
    tablaMovimientos.setIntercellSpacing(new Dimension(0, 0));
    tablaMovimientos.setSelectionBackground(
            new Color(231, 240, 255)
    );
    tablaMovimientos.setSelectionForeground(AZUL_OSCURO);

    tablaMovimientos.getTableHeader().setFont(
            new Font("Bahnschrift", Font.BOLD, 13)
    );
    tablaMovimientos.getTableHeader().setBackground(AZUL_OSCURO);
    tablaMovimientos.getTableHeader().setForeground(Color.WHITE);
    tablaMovimientos.getTableHeader().setReorderingAllowed(false);

    DefaultTableCellRenderer centrado =
            new DefaultTableCellRenderer();

    centrado.setHorizontalAlignment(SwingConstants.CENTER);

    for (int columna = 0;
            columna < tablaMovimientos.getColumnCount();
            columna++) {

        tablaMovimientos.getColumnModel()
                .getColumn(columna)
                .setCellRenderer(centrado);
    }

    JScrollPane scrollTabla = new JScrollPane(tablaMovimientos);
    scrollTabla.setPreferredSize(new Dimension(1, 115));
    scrollTabla.setBorder(
            BorderFactory.createLineBorder(
                    new Color(210, 220, 240)
            )
    );

    c.gridx = 0;
    c.gridy = 5;
    c.gridwidth = 6;
    c.weightx = 1;
    c.weighty = 1;
    c.fill = GridBagConstraints.BOTH;
    c.insets = new Insets(0, 0, 0, 0);
    jPanel3.add(scrollTabla, c);

    return jPanel3;
}

    private JPanel crearPie() {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(FONDO);
        pie.setAlignmentX(Component.LEFT_ALIGNMENT);
        pie.setMaximumSize(new Dimension(2000, 46));

        JLabel obligatorio = new JLabel("* Campos obligatorios");
        obligatorio.setFont(new Font("Bahnschrift", Font.ITALIC, 13));
        obligatorio.setForeground(new Color(93, 108, 137));

        BtGuardar.setText("Guardar");
        decorarBotonAzul(BtGuardar);

        jButton2.setText("Limpiar");
        decorarBotonBorde(jButton2, AZUL);

        BtVolver.setText("Volver");
        decorarBotonBorde(BtVolver, CORAL);

        JPanel botones = new JPanel();
        botones.setBackground(FONDO);
        botones.add(BtGuardar);
        botones.add(Box.createRigidArea(new Dimension(8, 1)));
        botones.add(jButton2);
        botones.add(Box.createRigidArea(new Dimension(8, 1)));
        botones.add(BtVolver);

        pie.add(obligatorio, BorderLayout.WEST);
        pie.add(botones, BorderLayout.EAST);

        return pie;
    }

    private GridBagConstraints crearRestricciones() {
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 1;
        c.insets = new Insets(4, 0, 4, 10);
        return c;
    }

    private void agregarCelda(
            JPanel panel,
            JLabel etiqueta,
            Component campo,
            int columna,
            int fila,
            int ancho
    ) {
        GridBagConstraints c = crearRestricciones();

        c.gridx = columna;
        c.gridy = fila * 2;
        c.gridwidth = ancho;
        c.insets = new Insets(5, 0, 3, 10);
        panel.add(etiqueta, c);

        c.gridy = (fila * 2) + 1;
        c.insets = new Insets(0, 0, 5, 10);
        panel.add(campo, c);
    }

    private void estiloEtiqueta(JLabel etiqueta) {
        etiqueta.setFont(new Font("Bahnschrift", Font.BOLD, 13));
        etiqueta.setForeground(AZUL_OSCURO);
    }

    private void estiloCampo(JTextField campo) {
        campo.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
        campo.setForeground(new Color(35, 46, 75));
        campo.setBackground(Color.WHITE);
        campo.setCaretColor(AZUL_OSCURO);
        campo.setPreferredSize(new Dimension(130, 35));
        campo.setBorder(new RoundedBorder(BORDE, 9, 1));
    }

    private void estiloCombo(JComboBox<String> combo) {
        combo.setUI(new BasicComboBoxUI());
        combo.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
        combo.setForeground(new Color(35, 46, 75));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(150, 35));
        combo.setBorder(new RoundedBorder(BORDE, 9, 1));
    }

    private void estiloFecha(
            com.toedter.calendar.JDateChooser fecha
    ) {
        fecha.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
        fecha.setPreferredSize(new Dimension(150, 35));
        fecha.setBorder(new RoundedBorder(BORDE, 9, 1));
    }

    private void decorarBotonAzul(JButton boton) {
        boton.setFont(new Font("Bahnschrift", Font.BOLD, 14));
        boton.setForeground(Color.WHITE);
        boton.setBackground(AZUL);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setPreferredSize(new Dimension(130, 39));
        boton.setUI(new ColorButtonUI(AZUL));
        boton.setBorder(new RoundedBorder(AZUL, 10, 1));
    }

    private void decorarBotonBorde(JButton boton, Color color) {
        boton.setFont(new Font("Bahnschrift", Font.BOLD, 14));
        boton.setForeground(color);
        boton.setBackground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setPreferredSize(new Dimension(130, 39));
        boton.setUI(new ColorButtonUI(Color.WHITE));
        boton.setBorder(new RoundedBorder(color, 10, 2));
    }

    private ImageIcon cargarIconoMenu(String nombreArchivo) {
        File archivo = new File(
                "src/main/java/com/mycompany/proyectocontablejm/"
                + nombreArchivo
        );

        if (!archivo.exists()) {
            return null;
        }

        try {
            BufferedImage original = ImageIO.read(archivo);

            java.awt.Image imagen = original.getScaledInstance(
                    27, 27, java.awt.Image.SCALE_SMOOTH
            );

            BufferedImage iconoBlanco = new BufferedImage(
                    27,
                    27,
                    BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g = iconoBlanco.createGraphics();
            g.drawImage(imagen, 0, 0, null);
            g.dispose();

            for (int y = 0; y < 27; y++) {
                for (int x = 0; x < 27; x++) {
                    int pixel = iconoBlanco.getRGB(x, y);
                    int alpha = (pixel >> 24) & 255;

                    iconoBlanco.setRGB(
                            x,
                            y,
                            (alpha << 24) | 0xFFFFFF
                    );
                }
            }

            return new ImageIcon(iconoBlanco);

        } catch (IOException e) {
            return null;
        }
    }

    private static class ColorButtonUI extends BasicButtonUI {

        private final Color fondo;

        ColorButtonUI(Color fondo) {
            this.fondo = fondo;
        }

        @Override
        public void update(Graphics g, JComponent componente) {
            AbstractButton boton = (AbstractButton) componente;
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(fondo);
            g2.fillRoundRect(
                    1,
                    1,
                    componente.getWidth() - 3,
                    componente.getHeight() - 3,
                    18,
                    18
            );

            g2.dispose();
            paint(g, componente);
        }
    }

    private static class RoundedBorder extends AbstractBorder {

        private final Color color;
        private final int radio;
        private final int grosor;

        RoundedBorder(Color color, int radio, int grosor) {
            this.color = color;
            this.radio = radio;
            this.grosor = grosor;
        }

        @Override
        public Insets getBorderInsets(Component componente) {
            return new Insets(
                    grosor + 5,
                    grosor + 9,
                    grosor + 5,
                    grosor + 9
            );
        }

        @Override
        public Insets getBorderInsets(
                Component componente,
                Insets insets
        ) {
            insets.set(
                    grosor + 5,
                    grosor + 9,
                    grosor + 5,
                    grosor + 9
            );

            return insets;
        }

        @Override
        public void paintBorder(
                Component componente,
                Graphics g,
                int x,
                int y,
                int ancho,
                int alto
        ) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);
            g2.setStroke(
                    new BasicStroke(
                            grosor,
                            BasicStroke.CAP_ROUND,
                            BasicStroke.JOIN_ROUND
                    )
            );

            int ajuste = Math.max(1, (grosor + 1) / 2);
            int anchoBorde = ancho - (ajuste * 2) - 1;
            int altoBorde = alto - (ajuste * 2) - 1;

            if (anchoBorde > 0 && altoBorde > 0) {
                g2.drawRoundRect(
                        x + ajuste,
                        y + ajuste,
                        anchoBorde,
                        altoBorde,
                        radio,
                        radio
                );
            }

            g2.dispose();
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        BtGuardar = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        TNcuenta = new javax.swing.JTextField();
        TCuenta = new javax.swing.JTextField();
        Tcredito = new javax.swing.JTextField();
        Tdebito1 = new javax.swing.JTextField();
        TComentario = new javax.swing.JTextField();
        Talinea = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        BtVolver = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        Tfecha = new com.toedter.calendar.JDateChooser();
        jLabel9 = new javax.swing.JLabel();
        TNumero = new javax.swing.JTextField();
        TDescripcion = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        TtipoD = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        Thora = new javax.swing.JTextField();
        TMonto = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jMenuBar2 = new javax.swing.JMenuBar();
        MMantenimiento1 = new javax.swing.JMenu();
        MmUsuario1 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        MnTransacciones1 = new javax.swing.JMenuItem();
        jMenu6 = new javax.swing.JMenu();
        jMenuItem8 = new javax.swing.JMenuItem();
        jMenuItem9 = new javax.swing.JMenuItem();
        jMenu7 = new javax.swing.JMenu();
        jMenuItem10 = new javax.swing.JMenuItem();
        jMenuItem11 = new javax.swing.JMenuItem();

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        BtGuardar.setBackground(new java.awt.Color(0, 65, 69));
        BtGuardar.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        BtGuardar.setForeground(new java.awt.Color(255, 255, 255));
        BtGuardar.setText("Guarda");
        BtGuardar.addActionListener(this::BtGuardarActionPerformed);

        jButton2.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        jButton2.setText("Limpiar");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jLabel3.setText("Detalle de la transaccion");

        TNcuenta.addActionListener(this::TNcuentaActionPerformed);

        TCuenta.addActionListener(this::TCuentaActionPerformed);

        TComentario.addActionListener(this::TComentarioActionPerformed);

        Talinea.setText("+Agregar");
        Talinea.addActionListener(this::TalineaActionPerformed);

        jLabel4.setText("Debito");

        jLabel5.setText("N. Cuenta");

        jLabel6.setText("Cuenta contable");

        jLabel7.setText("Credito");

        jLabel8.setText("Comentario");

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "N. Documento", "Sec.", "Cuenta", "Débito", "Crédito", "Comentario"
            }
        ));
        jScrollPane2.setViewportView(jTable2);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(TNcuenta, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(103, 103, 103)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(28, 28, 28))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(TCuenta, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(Tdebito1, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(Tcredito, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addComponent(TComentario, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                                        .addComponent(Talinea))))))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane2)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel5)
                        .addComponent(jLabel6)
                        .addComponent(jLabel7)
                        .addComponent(jLabel8)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TComentario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Tcredito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Tdebito1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TCuenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TNcuenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Talinea))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        BtVolver.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        BtVolver.setText("Volver");
        BtVolver.addActionListener(this::BtVolverActionPerformed);

        jLabel1.setText("Registro de transacciones");

        jLabel2.setText("Datos del documento");

        jLabel9.setText("N. Documento");

        jLabel11.setText("Descripcion");

        TtipoD.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel12.setText("Tipo de documento");

        jLabel13.setText("Fecha");

        jLabel14.setText("Hora");

        jLabel15.setText("Monto");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel2Layout.createSequentialGroup()
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(TNumero, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(37, 37, 37)
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(TtipoD, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(41, 41, 41)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(Tfecha, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(82, 82, 82)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, 135, Short.MAX_VALUE)
                                .addComponent(Thora)))
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(525, 525, 525))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(TDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(305, 305, 305)))
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(TMonto)
                                .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, 135, Short.MAX_VALUE)))))
                .addContainerGap(49, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(14, 14, 14)
                        .addComponent(jLabel13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(jLabel12))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(TNumero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(TtipoD, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(Tfecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel14)
                        .addGap(14, 14, 14)
                        .addComponent(Thora, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel15))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(TDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(TMonto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(17, 17, 17))
        );

        jMenuBar2.setBackground(new java.awt.Color(0, 102, 102));
        jMenuBar2.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));
        jMenuBar2.setForeground(new java.awt.Color(0, 102, 102));

        MMantenimiento1.setText("Mantenimiento");

        MmUsuario1.setText("Usuario");
        MmUsuario1.addActionListener(this::MmUsuario1ActionPerformed);
        MMantenimiento1.add(MmUsuario1);

        jMenuItem3.setText("Catalogo de cuentas");
        MMantenimiento1.add(jMenuItem3);

        jMenuBar2.add(MMantenimiento1);

        jMenu3.setText("Movimiento");

        MnTransacciones1.setText("Transacciones");
        jMenu3.add(MnTransacciones1);

        jMenuBar2.add(jMenu3);

        jMenu6.setText("Procesos");

        jMenuItem8.setText("Cierre diario");
        jMenu6.add(jMenuItem8);

        jMenuItem9.setText("Cierre fiscal");
        jMenu6.add(jMenuItem9);

        jMenuBar2.add(jMenu6);

        jMenu7.setText("Consultas");

        jMenuItem10.setText("Catalogo y transacciones");
        jMenu7.add(jMenuItem10);

        jMenuItem11.setText("Balanzas y estados financieros");
        jMenu7.add(jMenuItem11);

        jMenuBar2.add(jMenu7);

        setJMenuBar(jMenuBar2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGap(34, 34, 34)
                                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(538, 538, 538)
                                .addComponent(BtGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(BtVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtGuardar)
                    .addComponent(jButton2)
                    .addComponent(BtVolver))
                .addGap(13, 13, 13))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtGuardarActionPerformed

    }//GEN-LAST:event_BtGuardarActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed

    }//GEN-LAST:event_jButton2ActionPerformed

    private void TNcuentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TNcuentaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TNcuentaActionPerformed

    private void TCuentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TCuentaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TCuentaActionPerformed

    private void TComentarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TComentarioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TComentarioActionPerformed

    private void TalineaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_TalineaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_TalineaActionPerformed

    private void BtVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtVolverActionPerformed
        this.dispose();
    }//GEN-LAST:event_BtVolverActionPerformed

    private void MmUsuario1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmUsuario1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MmUsuario1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Ptransaccion().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtGuardar;
    private javax.swing.JButton BtVolver;
    private javax.swing.JMenu MMantenimiento1;
    private javax.swing.JMenuItem MmUsuario1;
    private javax.swing.JMenuItem MnTransacciones1;
    private javax.swing.JTextField TComentario;
    private javax.swing.JTextField TCuenta;
    private javax.swing.JTextField TDescripcion;
    private javax.swing.JTextField TMonto;
    private javax.swing.JTextField TNcuenta;
    private javax.swing.JTextField TNumero;
    private javax.swing.JButton Talinea;
    private javax.swing.JTextField Tcredito;
    private javax.swing.JTextField Tdebito1;
    private com.toedter.calendar.JDateChooser Tfecha;
    private javax.swing.JTextField Thora;
    private javax.swing.JComboBox<String> TtipoD;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu6;
    private javax.swing.JMenu jMenu7;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JMenuItem jMenuItem10;
    private javax.swing.JMenuItem jMenuItem11;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem8;
    private javax.swing.JMenuItem jMenuItem9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    // End of variables declaration//GEN-END:variables
}
