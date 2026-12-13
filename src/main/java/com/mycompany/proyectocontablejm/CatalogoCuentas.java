package com.mycompany.proyectocontablejm;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author 2723g
 */
public class CatalogoCuentas extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(
                    CatalogoCuentas.class.getName()
            );
    private String nivel;
    private final Color AZUL = new Color(29, 67, 199);
    private final Color AZUL_OSCURO = new Color(18, 48, 126);
    private final Color AZUL_HOVER = new Color(48, 90, 220);
    private final Color AMARILLO = new Color(255, 210, 71);
    private final Color FONDO = new Color(246, 249, 255);
    private final Color CORAL = new Color(232, 92, 103);
    private final Color BORDE = new Color(151, 190, 255);

    private JPanel barraSuperior;

    public CatalogoCuentas() {
        initComponents();
        cargarTabla();
        this.nivel = nivel;
        Fecha_Creacion_Cta.setText(
                java.time.LocalDate.now().format(
                        java.time.format.DateTimeFormatter.ofPattern(
                                "dd/MM/yyyy"
                        )
                )
        );

        Hora_Creacion_Cta.setText(
                java.time.LocalTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern(
                                "HH:mm:ss"
                        )
                )
        );

        Balance_Cta.setText("0.00");
        Balance_Cta.setEnabled(true);
        Balance_Cta.setEditable(false);

        decorarVentana();
    }

    private void decorarVentana() {
        setTitle("JM Contable | Catálogo de cuentas");
        setMinimumSize(new Dimension(1050, 660));
        setSize(1180, 720);

        crearMenu();
        crearContenido();
        decorarTabla();

        setLocationRelativeTo(null);
    }

    private void crearMenu() {
        barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(AZUL);
        barraSuperior.setPreferredSize(new Dimension(1, 60));
        barraSuperior.setBorder(
                BorderFactory.createMatteBorder(0, 0, 5, 0, AMARILLO)
        );

        JMenuBar barra = new JMenuBar();
        barra.setBackground(AZUL);
        barra.setOpaque(true);
        barra.setBorder(BorderFactory.createEmptyBorder());

        JMenu mantenimiento = crearMenu(
                "Mantenimiento", "Mantenimiento.png"
        );
        JMenu movimiento = crearMenu(
                "Movimiento", "Movimiento.png"
        );
        JMenu procesos = crearMenu(
                "Procesos", "Procesos.png"
        );
        JMenu consultas = crearMenu(
                "Consultas", "Consultas_1.png"
        );

        JMenuItem inicio = crearOpcion("Panel principal");
        inicio.addActionListener(evt -> {
            PanelPrincipal ventana = new PanelPrincipal(nivel);
            ventana.setLocationRelativeTo(this);
            ventana.setVisible(true);
            dispose();
        });

        JMenuItem usuarios = crearOpcion("Usuarios");
        usuarios.addActionListener(evt -> {
            MantenimientoUsuario ventana =
                    new MantenimientoUsuario(nivel);

            ventana.setLocationRelativeTo(this);
            ventana.setVisible(true);
        });

        JMenuItem transacciones = crearOpcion("Transacciones");
        JMenuItem diario = crearOpcion("Cierre diario");
        JMenuItem fiscal = crearOpcion("Cierre fiscal");
        JMenuItem catalogoTransacciones = crearOpcion(
                "Catálogo y transacciones"
        );
        JMenuItem balanzas = crearOpcion(
                "Balanzas y estados financieros"
        );

        mantenimiento.add(inicio);
        mantenimiento.add(usuarios);

        movimiento.add(transacciones);

        procesos.add(diario);
        procesos.add(fiscal);

        consultas.add(catalogoTransacciones);
        consultas.add(balanzas);

        barra.add(mantenimiento);
        barra.add(movimiento);
        barra.add(procesos);
        barra.add(consultas);

        barraSuperior.add(barra, BorderLayout.WEST);

        // Quita el menú viejo generado por NetBeans.
        setJMenuBar(null);
    }

    private JMenu crearMenu(String texto, String icono) {
        JMenu menu = new JMenu(texto);

        menu.setIcon(cargarIconoMenu(icono));
        menu.setIconTextGap(12);
        menu.setForeground(Color.WHITE);
        menu.setBackground(AZUL);
        menu.setOpaque(true);
        menu.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        menu.setBorder(
                BorderFactory.createEmptyBorder(15, 24, 15, 24)
        );

        menu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                menu.setBackground(AZUL_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                menu.setBackground(AZUL);
            }
        });

        menu.getPopupMenu().setBackground(Color.WHITE);
        menu.getPopupMenu().setBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 220, 245)
                )
        );

        return menu;
    }

    private JMenuItem crearOpcion(String texto) {
        JMenuItem opcion = new JMenuItem(texto);

        opcion.setBackground(Color.WHITE);
        opcion.setForeground(AZUL_OSCURO);
        opcion.setOpaque(true);
        opcion.setFont(new Font("Bahnschrift", Font.PLAIN, 15));
        opcion.setBorder(
                BorderFactory.createEmptyBorder(12, 20, 12, 35)
        );

        opcion.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                opcion.setBackground(new Color(231, 240, 255));
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                opcion.setBackground(Color.WHITE);
            }
        });

        return opcion;
    }

    private void crearContenido() {
        getContentPane().removeAll();

        JPanel fondo = new JPanel(new BorderLayout(0, 12));
        fondo.setBackground(FONDO);
        fondo.setBorder(
                BorderFactory.createEmptyBorder(18, 28, 16, 28)
        );

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(FONDO);

        jLabel15.setText("Catálogo de cuentas");
        jLabel15.setFont(new Font("Bahnschrift", Font.BOLD, 27));
        jLabel15.setForeground(AZUL_OSCURO);

        jLabel21.setText(
                "Administra las cuentas contables del sistema."
        );
        jLabel21.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
        jLabel21.setForeground(new Color(99, 112, 140));

        JPanel encabezadoIzquierdo = new JPanel();
        encabezadoIzquierdo.setBackground(FONDO);
        encabezadoIzquierdo.setLayout(
                new BoxLayout(
                        encabezadoIzquierdo,
                        BoxLayout.Y_AXIS
                )
        );

        encabezadoIzquierdo.add(jLabel15);
        encabezadoIzquierdo.add(
                Box.createRigidArea(new Dimension(1, 4))
        );
        encabezadoIzquierdo.add(jLabel21);

        jLabel20.setText("Mantenimiento");
        jLabel20.setFont(new Font("Bahnschrift", Font.BOLD, 13));
        jLabel20.setForeground(AZUL_OSCURO);

        jLabel22.setText("/ Catálogo de cuentas");
        jLabel22.setFont(new Font("Bahnschrift", Font.PLAIN, 13));
        jLabel22.setForeground(new Color(125, 135, 156));

        JPanel ruta = new JPanel(new FlowLayout(
                FlowLayout.RIGHT, 7, 3
        ));
        ruta.setBackground(FONDO);
        ruta.add(jLabel20);
        ruta.add(jLabel22);

        encabezado.add(encabezadoIzquierdo, BorderLayout.WEST);
        encabezado.add(ruta, BorderLayout.EAST);

        crearTarjetaDatos();
        crearTarjetaTabla();
        crearPie();

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setBackground(FONDO);
        centro.add(jPanel3, BorderLayout.NORTH);
        centro.add(jPanel1, BorderLayout.CENTER);

        fondo.add(encabezado, BorderLayout.NORTH);
        fondo.add(centro, BorderLayout.CENTER);
        fondo.add(jPanel9, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.add(barraSuperior, BorderLayout.NORTH);
        raiz.add(fondo, BorderLayout.CENTER);

        setContentPane(raiz);

        revalidate();
        repaint();
    }

    private void crearTarjetaDatos() {
        jPanel3.removeAll();
        jPanel3.setLayout(new BorderLayout(18, 0));
        jPanel3.setBackground(Color.WHITE);
        jPanel3.setPreferredSize(new Dimension(1, 285));
        jPanel3.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(BORDE, 18, 1),
                        BorderFactory.createEmptyBorder(13, 18, 13, 18)
                )
        );

        JPanel datos = new JPanel(new GridBagLayout());
        datos.setBackground(Color.WHITE);

        jLabel1.setText("Datos de la cuenta");
        jLabel1.setFont(new Font("Bahnschrift", Font.BOLD, 21));
        jLabel1.setForeground(AZUL_OSCURO);

        Creando_modificando.setFont(
                new Font("Bahnschrift", Font.BOLD, 12)
        );
        Creando_modificando.setForeground(AZUL);

        jLabel11.setVisible(false);

        JPanel tituloDatos = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 14, 0
        ));
        tituloDatos.setBackground(Color.WHITE);
        tituloDatos.add(jLabel1);
        tituloDatos.add(Creando_modificando);

        jLabel2.setText("Número de cuenta *");
        jLabel4.setText("Descripción *");
        jLabel3.setText("Nivel *");
        jLabel5.setText("Tipo de cuenta *");
        jLabel10.setText("Cuenta padre *");
        jLabel12.setText("Grupo *");
        jLabel9.setText("Fecha de creación *");
        jLabel14.setText("Hora de creación *");

        estiloEtiqueta(jLabel2);
        estiloEtiqueta(jLabel4);
        estiloEtiqueta(jLabel3);
        estiloEtiqueta(jLabel5);
        estiloEtiqueta(jLabel10);
        estiloEtiqueta(jLabel12);
        estiloEtiqueta(jLabel9);
        estiloEtiqueta(jLabel14);

        JLabel etiquetaOrigen = new JLabel("Origen");
        estiloEtiqueta(etiquetaOrigen);

        estiloCampo(Nro_Cta);
        estiloCampo(Descripcion_Cta);
        estiloCampo(Cta_Padre);
        estiloCampo(Fecha_Creacion_Cta);
        estiloCampo(Hora_Creacion_Cta);
        estiloCampo(Origen_Cta);
        estiloCampo(Nivel_Cta);
        estiloCombo(Tipo_Cta);
        estiloCombo(Grupo_Cta);

        agregarGrid(datos, tituloDatos, 0, 0, 3, 0);

        agregarDato(datos, jLabel2, Nro_Cta, 0, 1);
        agregarDato(datos, jLabel4, Descripcion_Cta, 1, 1);
        agregarDato(datos, jLabel3, Nivel_Cta, 2, 1);

        agregarDato(datos, jLabel5, Tipo_Cta, 0, 2);
        agregarDato(datos, jLabel10, Cta_Padre, 1, 2);
        agregarDato(datos, jLabel12, Grupo_Cta, 2, 2);

        agregarDato(datos, jLabel9, Fecha_Creacion_Cta, 0, 3);
        agregarDato(datos, jLabel14, Hora_Creacion_Cta, 1, 3);
        agregarDato(datos, etiquetaOrigen, Origen_Cta, 2, 3);

        JPanel saldos = new JPanel(new GridBagLayout());
        saldos.setBackground(Color.WHITE);
        saldos.setPreferredSize(new Dimension(250, 1));
        saldos.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 1, 0, 0,
                                new Color(210, 220, 240)
                        ),
                        BorderFactory.createEmptyBorder(
                                0, 18, 0, 0
                        )
                )
        );

        jLabel7.setText("Saldos");
        jLabel7.setFont(new Font("Bahnschrift", Font.BOLD, 21));
        jLabel7.setForeground(AZUL_OSCURO);

        jLabel16.setText("Débito acumulado:");
        jLabel17.setText("Crédito acumulado:");
        estiloEtiqueta(jLabel16);
        estiloEtiqueta(jLabel17);

        estiloCampo(Debito_Acum_Cta);
        estiloCampo(Credito_Acum_Cta);

        Debito_Acum_Cta.setHorizontalAlignment(
                SwingConstants.RIGHT
        );
        Credito_Acum_Cta.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        jPanel8.removeAll();
        jPanel8.setLayout(new BorderLayout());
        jPanel8.setBackground(AZUL);
        jPanel8.setPreferredSize(new Dimension(215, 36));
        jPanel8.setBorder(new RoundedBorder(AZUL, 9, 1));

        jLabel18.setText("Balance:");
        jLabel18.setForeground(Color.WHITE);
        jLabel18.setFont(new Font("Bahnschrift", Font.BOLD, 14));
        jLabel18.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));

        Balance_Cta.setOpaque(false);
        Balance_Cta.setBackground(AZUL);
        Balance_Cta.setForeground(Color.WHITE);
        Balance_Cta.setDisabledTextColor(Color.WHITE);
        Balance_Cta.setHorizontalAlignment(SwingConstants.RIGHT);
        Balance_Cta.setFont(
                new Font("Bahnschrift", Font.BOLD, 15)
        );
        Balance_Cta.setBorder(
                BorderFactory.createEmptyBorder(0, 5, 0, 12)
        );

        jPanel8.add(jLabel18, BorderLayout.WEST);
        jPanel8.add(Balance_Cta, BorderLayout.CENTER);

        agregarGrid(saldos, jLabel7, 0, 0, 1, 0);
        agregarDato(saldos, jLabel16, Debito_Acum_Cta, 0, 1);
        agregarDato(saldos, jLabel17, Credito_Acum_Cta, 0, 2);
        agregarGrid(saldos, jPanel8, 0, 6, 1, 10);

        jPanel3.add(datos, BorderLayout.CENTER);
        jPanel3.add(saldos, BorderLayout.EAST);
    }

    private void crearTarjetaTabla() {
        jPanel1.removeAll();
        jPanel1.setLayout(new BorderLayout(0, 8));
        jPanel1.setBackground(Color.WHITE);
        jPanel1.setMinimumSize(new Dimension(1, 190));
        jPanel1.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(BORDE, 18, 1),
                        BorderFactory.createEmptyBorder(13, 14, 13, 14)
                )
        );

        jLabel8.setText("Cuentas registradas");
        jLabel8.setFont(new Font("Bahnschrift", Font.BOLD, 21));
        jLabel8.setForeground(AZUL_OSCURO);

        jScrollPane2.setBorder(
                BorderFactory.createLineBorder(
                        new Color(210, 220, 240)
                )
        );
        jScrollPane2.setPreferredSize(new Dimension(1, 125));

        jPanel1.add(jLabel8, BorderLayout.NORTH);
        jPanel1.add(jScrollPane2, BorderLayout.CENTER);
    }

    private void crearPie() {
        jPanel9.removeAll();
        jPanel9.setLayout(new BorderLayout());
        jPanel9.setBackground(FONDO);
        jPanel9.setBorder(
                BorderFactory.createEmptyBorder(4, 0, 0, 0)
        );

        jLabel6.setText("* Campos obligatorios");
        jLabel6.setFont(new Font("Bahnschrift", Font.ITALIC, 14));
        jLabel6.setForeground(new Color(99, 112, 140));

        BtGuardar.setText("Guardar");

        estiloBoton(BtGuardar, AZUL, Color.WHITE, false);
        estiloBoton(jButton2, Color.WHITE, AZUL, true);
        estiloBoton(BtVolver, Color.WHITE, CORAL, true);

        JPanel botones = new JPanel(new FlowLayout(
                FlowLayout.RIGHT, 16, 0
        ));
        botones.setBackground(FONDO);
        botones.add(BtGuardar);
        botones.add(jButton2);
        botones.add(BtVolver);

        jPanel9.add(jLabel6, BorderLayout.WEST);
        jPanel9.add(botones, BorderLayout.EAST);
    }

    private void decorarTabla() {
        Tabla_catalogo.setFont(
                new Font("Bahnschrift", Font.PLAIN, 14)
        );
        Tabla_catalogo.setForeground(new Color(35, 46, 75));
        Tabla_catalogo.setBackground(Color.WHITE);
        Tabla_catalogo.setRowHeight(24);
        Tabla_catalogo.setShowGrid(false);
        Tabla_catalogo.setIntercellSpacing(new Dimension(0, 0));
        Tabla_catalogo.setSelectionBackground(
                new Color(231, 240, 255)
        );
        Tabla_catalogo.setSelectionForeground(AZUL_OSCURO);

        Tabla_catalogo.getTableHeader().setFont(
                new Font("Bahnschrift", Font.BOLD, 14)
        );
        Tabla_catalogo.getTableHeader().setBackground(AZUL_OSCURO);
        Tabla_catalogo.getTableHeader().setForeground(Color.WHITE);
        Tabla_catalogo.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centrado =
                new DefaultTableCellRenderer();

        centrado.setHorizontalAlignment(SwingConstants.CENTER);

        for (int columna = 0;
                columna < Tabla_catalogo.getColumnCount();
                columna++) {

            Tabla_catalogo.getColumnModel()
                    .getColumn(columna)
                    .setCellRenderer(centrado);
        }
    }

    private void agregarDato(
            JPanel panel,
            JLabel etiqueta,
            JComponent campo,
            int columna,
            int fila
    ) {
        agregarGrid(panel, etiqueta, columna, fila * 2, 1, 8);
        agregarGrid(
                panel,
                campo,
                columna,
                (fila * 2) + 1,
                1,
                2
        );
    }

    private void agregarGrid(
            JPanel panel,
            Component componente,
            int columna,
            int fila,
            int ancho,
            int espacioArriba
    ) {
        GridBagConstraints posicion = new GridBagConstraints();

        posicion.gridx = columna;
        posicion.gridy = fila;
        posicion.gridwidth = ancho;
        posicion.weightx = 1;
        posicion.fill = GridBagConstraints.HORIZONTAL;
        posicion.anchor = GridBagConstraints.WEST;
        posicion.insets = new Insets(
                espacioArriba, 0, 0, 12
        );

        panel.add(componente, posicion);
    }

    private void estiloEtiqueta(JLabel etiqueta) {
        etiqueta.setFont(new Font("Bahnschrift", Font.BOLD, 13));
        etiqueta.setForeground(AZUL_OSCURO);
    }

    private void estiloCampo(JComponent campo) {
        if (campo instanceof JTextField texto) {
            texto.setUI(
                    new javax.swing.plaf.basic.BasicTextFieldUI()
            );
            texto.setCaretColor(AZUL_OSCURO);
            texto.setDisabledTextColor(AZUL_OSCURO);
        }

        campo.setOpaque(true);
        campo.setBackground(Color.WHITE);
        campo.setForeground(new Color(35, 46, 75));
        campo.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
        campo.setPreferredSize(new Dimension(170, 34));
        campo.setBorder(
                new RoundedBorder(
                        new Color(82, 146, 240),
                        9,
                        1
                )
        );
    }

    private void estiloCombo(JComboBox<String> combo) {
    combo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI());
    combo.setOpaque(true);
    combo.setBackground(Color.WHITE);
    combo.setForeground(new Color(35, 46, 75));
    combo.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
    combo.setPreferredSize(new Dimension(170, 34));
    combo.setBorder(
            new RoundedBorder(
                    new Color(82, 146, 240),
                    9,
                    1
            )
    );
}

    private void estiloBoton(
            JButton boton,
            Color fondo,
            Color letra,
            boolean conBorde
    ) {
        boton.setUI(new ColorButtonUI(letra));
        boton.setBackground(fondo);
        boton.setForeground(letra);
        boton.setFont(new Font("Bahnschrift", Font.BOLD, 14));
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setPreferredSize(new Dimension(120, 38));

        if (conBorde) {
            boton.setBorder(new RoundedBorder(letra, 13, 2));
        } else {
            boton.setBorder(
                    BorderFactory.createEmptyBorder(2, 16, 2, 16)
            );
        }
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

            Image imagen = original.getScaledInstance(
                    31, 31, Image.SCALE_SMOOTH
            );

            BufferedImage iconoBlanco = new BufferedImage(
                    31, 31, BufferedImage.TYPE_INT_ARGB
            );

            Graphics2D g = iconoBlanco.createGraphics();
            g.drawImage(imagen, 0, 0, null);
            g.dispose();

            for (int y = 0; y < 31; y++) {
                for (int x = 0; x < 31; x++) {
                    int pixel = iconoBlanco.getRGB(x, y);
                    int transparencia = (pixel >> 24) & 255;

                    iconoBlanco.setRGB(
                            x, y,
                            (transparencia << 24) | 0xFFFFFF
                    );
                }
            }

            return new ImageIcon(iconoBlanco);

        } catch (IOException e) {
            return null;
        }
    }

    private static class ColorButtonUI extends BasicButtonUI {

        private final Color colorDeshabilitado;

        public ColorButtonUI(Color colorDeshabilitado) {
            this.colorDeshabilitado = colorDeshabilitado;
        }

        @Override
        public void update(Graphics g, JComponent componente) {
            AbstractButton boton = (AbstractButton) componente;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(boton.getBackground());
            g2.fillRoundRect(
                    0,
                    0,
                    componente.getWidth() - 1,
                    componente.getHeight() - 1,
                    13,
                    13
            );

            g2.dispose();

            paint(g, componente);
        }

        @Override
        protected void paintText(
                Graphics g,
                AbstractButton boton,
                Rectangle areaTexto,
                String texto
        ) {
            g.setFont(boton.getFont());

            FontMetrics medida = g.getFontMetrics();

            int x = areaTexto.x
                    + (areaTexto.width
                    - medida.stringWidth(texto)) / 2;

            int y = areaTexto.y
                    + (areaTexto.height
                    - medida.getHeight()) / 2
                    + medida.getAscent();

            if (boton.isEnabled()) {
                g.setColor(boton.getForeground());
            } else {
                g.setColor(colorDeshabilitado);
            }

            g.drawString(texto, x, y);
        }
    }

    private static class RoundedBorder extends AbstractBorder {

    private final Color color;
    private final int radio;
    private final int grosor;

    public RoundedBorder(Color color, int radio, int grosor) {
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

        jMenuBar1 = new javax.swing.JMenuBar();
        MMantenimiento = new javax.swing.JMenu();
        MmUsuario = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        MnTransacciones = new javax.swing.JMenuItem();
        jMenu4 = new javax.swing.JMenu();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem5 = new javax.swing.JMenuItem();
        jMenu5 = new javax.swing.JMenu();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenuItem7 = new javax.swing.JMenuItem();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel19 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        Grupo_Cta = new javax.swing.JComboBox<>();
        Nro_Cta = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        Descripcion_Cta = new javax.swing.JTextField();
        Cta_Padre = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        Tipo_Cta = new javax.swing.JComboBox<>();
        Nivel_Cta = new javax.swing.JSpinner();
        Origen_Cta = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        Fecha_Creacion_Cta = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        Hora_Creacion_Cta = new javax.swing.JTextField();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel16 = new javax.swing.JLabel();
        Debito_Acum_Cta = new javax.swing.JTextField();
        Credito_Acum_Cta = new javax.swing.JTextField();
        jLabel17 = new javax.swing.JLabel();
        jPanel8 = new javax.swing.JPanel();
        jLabel18 = new javax.swing.JLabel();
        Balance_Cta = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        Creando_modificando = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        BtGuardar = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        BtVolver = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        Tabla_catalogo = new javax.swing.JTable();
        jLabel8 = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jPanel11 = new javax.swing.JPanel();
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
        jMenu1 = new javax.swing.JMenu();
        jMenu8 = new javax.swing.JMenu();
        jMenu9 = new javax.swing.JMenu();
        jMenu10 = new javax.swing.JMenu();
        jMenu11 = new javax.swing.JMenu();
        jMenu12 = new javax.swing.JMenu();
        jMenu13 = new javax.swing.JMenu();

        MMantenimiento.setText("Mantenimiento");

        MmUsuario.setText("Usuario");
        MmUsuario.addActionListener(this::MmUsuarioActionPerformed);
        MMantenimiento.add(MmUsuario);

        jMenuItem2.setText("Catalogo de cuentas");
        MMantenimiento.add(jMenuItem2);

        jMenuBar1.add(MMantenimiento);

        jMenu2.setText("Movimiento");

        MnTransacciones.setText("Transacciones");
        jMenu2.add(MnTransacciones);

        jMenuBar1.add(jMenu2);

        jMenu4.setText("Procesos");

        jMenuItem4.setText("Cierre diario");
        jMenu4.add(jMenuItem4);

        jMenuItem5.setText("Cierre fiscal");
        jMenu4.add(jMenuItem5);

        jMenuBar1.add(jMenu4);

        jMenu5.setText("Consultas");

        jMenuItem6.setText("Catalogo y transacciones");
        jMenu5.add(jMenuItem6);

        jMenuItem7.setText("Balanzas y estados financieros");
        jMenu5.add(jMenuItem7);

        jMenuBar1.add(jMenu5);

        jLabel19.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(204, 204, 204));
        jLabel19.setText("/ Panel principal");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 102, 102)));
        jPanel3.setForeground(new java.awt.Color(0, 102, 102));

        jLabel2.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel2.setText("Número de la cuenta:");

        jLabel3.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel3.setText("Nivel:");

        jLabel4.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel4.setText("Descripción:");

        jLabel5.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel5.setText("Tipo de cuenta:");

        Grupo_Cta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Activo", "Pasivo", "Capital", "Ingresos", "Costos", "Gastos" }));
        Grupo_Cta.addActionListener(this::Grupo_CtaActionPerformed);

        Nro_Cta.setText("0");
        Nro_Cta.setToolTipText("");
        Nro_Cta.setBorder(javax.swing.BorderFactory.createTitledBorder(""));
        Nro_Cta.addActionListener(this::Nro_CtaActionPerformed);

        jLabel10.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel10.setText("Cuenta padre:");

        Cta_Padre.setEditable(false);
        Cta_Padre.addActionListener(this::Cta_PadreActionPerformed);

        jLabel12.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel12.setText("Grupo:");

        Tipo_Cta.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "General", "Detalle" }));

        Nivel_Cta.setModel(new javax.swing.SpinnerNumberModel(0, 0, 6, 1));
        Nivel_Cta.setEnabled(false);

        Origen_Cta.setEditable(false);

        jLabel1.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 102, 102));
        jLabel1.setText("Datos de la cuenta");

        jLabel9.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel9.setText("Fecha de creación:");

        Fecha_Creacion_Cta.setEditable(false);

        jLabel14.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel14.setText("Hora de creación:");

        Hora_Creacion_Cta.setEditable(false);

        jSeparator2.setOrientation(javax.swing.SwingConstants.VERTICAL);

        jLabel16.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel16.setText("Débito acumulado:");

        Debito_Acum_Cta.setEditable(false);
        Debito_Acum_Cta.setText("0.00");
        Debito_Acum_Cta.setToolTipText("");
        Debito_Acum_Cta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                Debito_Acum_CtaKeyReleased(evt);
            }
        });

        Credito_Acum_Cta.setEditable(false);
        Credito_Acum_Cta.setText("0.00");
        Credito_Acum_Cta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                Credito_Acum_CtaKeyReleased(evt);
            }
        });

        jLabel17.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        jLabel17.setText("Crédito acumulado:");

        jPanel8.setBackground(new java.awt.Color(0, 153, 153));

        jLabel18.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(255, 255, 255));
        jLabel18.setText("Balance:");

        Balance_Cta.setBackground(new java.awt.Color(0, 153, 153));
        Balance_Cta.setForeground(new java.awt.Color(255, 255, 255));
        Balance_Cta.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jLabel18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 56, Short.MAX_VALUE)
                .addComponent(Balance_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel8Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel18)
                    .addComponent(Balance_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        jLabel7.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 102, 102));
        jLabel7.setText("Saldo de la cuenta");

        jLabel11.setFont(new java.awt.Font("Bahnschrift", 0, 10)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(51, 51, 51));
        jLabel11.setText("Campos obligatorios");

        Creando_modificando.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        Creando_modificando.setText("Creando...");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel2)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(Nro_Cta, javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel5)
                                        .addComponent(Tipo_Cta, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(Fecha_Creacion_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(35, 35, 35)
                                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(Hora_Creacion_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel14)
                                            .addGroup(jPanel3Layout.createSequentialGroup()
                                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                    .addComponent(jLabel4)
                                                    .addComponent(Descripcion_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                    .addComponent(Cta_Padre, javax.swing.GroupLayout.PREFERRED_SIZE, 198, javax.swing.GroupLayout.PREFERRED_SIZE))
                                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                                        .addGap(32, 32, 32)
                                                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                            .addComponent(jLabel3)
                                                            .addComponent(Nivel_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                                                        .addGap(7, 7, 7)
                                                        .addComponent(Grupo_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                            .addGroup(jPanel3Layout.createSequentialGroup()
                                                .addComponent(jLabel10)
                                                .addGap(155, 155, 155)
                                                .addComponent(jLabel12))))
                                    .addGroup(jPanel3Layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(Creando_modificando, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                        .addGap(18, 18, 18)
                        .addComponent(Origen_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(77, 77, 77)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel7)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel16)
                            .addComponent(jLabel17))
                        .addGap(45, 45, 45)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(Credito_Acum_Cta, javax.swing.GroupLayout.DEFAULT_SIZE, 140, Short.MAX_VALUE)
                            .addComponent(Debito_Acum_Cta)))
                    .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(64, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1)
                            .addComponent(Creando_modificando))
                        .addGap(3, 3, 3)
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel2)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel4)
                                .addComponent(jLabel3)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(Descripcion_Cta, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(Nivel_Cta, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Nro_Cta, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(24, 24, 24)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(jLabel10)
                            .addComponent(jLabel12))
                        .addGap(1, 1, 1)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(Tipo_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Cta_Padre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Grupo_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Origen_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(jLabel14))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(Fecha_Creacion_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Hora_Creacion_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 235, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(46, 46, 46)
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel16)
                            .addComponent(Debito_Acum_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(22, 22, 22)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel17)
                            .addComponent(Credito_Acum_Cta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(29, 29, 29)
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(12, Short.MAX_VALUE))
        );

        jLabel13.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(204, 204, 204));

        BtGuardar.setBackground(new java.awt.Color(0, 65, 69));
        BtGuardar.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        BtGuardar.setForeground(new java.awt.Color(255, 255, 255));
        BtGuardar.setText("Guarda");
        BtGuardar.addActionListener(this::BtGuardarActionPerformed);

        jButton2.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        jButton2.setText("Limpiar");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        BtVolver.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        BtVolver.setText("Volver");
        BtVolver.addActionListener(this::BtVolverActionPerformed);

        jLabel6.setBackground(new java.awt.Color(204, 204, 204));
        jLabel6.setFont(new java.awt.Font("Bahnschrift", 2, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(153, 153, 153));
        jLabel6.setText("Campos obligatorios.");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(BtGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(BtVolver, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BtGuardar)
                    .addComponent(jButton2)
                    .addComponent(BtVolver)
                    .addComponent(jLabel6))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 102, 102)));

        Tabla_catalogo.setForeground(new java.awt.Color(0, 102, 102));
        Tabla_catalogo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "No. Cuenta", "Descripcion", "Tipo", "Nivel", "Padre", "Grupo", "Debito", "Credito", "Balance", "Fecha", "Hora"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        Tabla_catalogo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                Tabla_catalogoMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(Tabla_catalogo);

        jLabel8.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 102, 102));
        jLabel8.setText("Cuentas registradas");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 1039, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(11, Short.MAX_VALUE)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        jPanel10.setBackground(new java.awt.Color(19, 25, 30));

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 25, Short.MAX_VALUE)
        );

        jLabel15.setFont(new java.awt.Font("Bahnschrift", 1, 28)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 69, 65));
        jLabel15.setText("Catálogo de cuentas.");

        jLabel20.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(0, 69, 65));
        jLabel20.setText("Mantenimiento");

        jLabel21.setFont(new java.awt.Font("Bahnschrift", 0, 14)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(51, 51, 51));
        jLabel21.setText("Crea y consulta las cuentas del sistema.");

        jLabel22.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(204, 204, 204));
        jLabel22.setText("/ Catálogo de cuentas.");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(1298, 1298, 1298)
                .addComponent(jLabel13))
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15)
                    .addComponent(jLabel21, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addComponent(jLabel20)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jLabel22))
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
            .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(jLabel22))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel15, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel21)
                .addGap(18, 18, 18)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabel13)
                .addGap(18, 18, 18)
                .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0))
        );

        jPanel11.setBackground(new java.awt.Color(19, 25, 30));

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 25, Short.MAX_VALUE)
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

        jMenuItem10.setText("Catalogo de cuentas");
        jMenu7.add(jMenuItem10);

        jMenuItem11.setText("Transacciones por fecha");
        jMenuItem11.addActionListener(this::jMenuItem11ActionPerformed);
        jMenu7.add(jMenuItem11);

        jMenu1.setText("Transacciones por rango de fechas");
        jMenu7.add(jMenu1);

        jMenu8.setText("Transacciones por documentos");
        jMenu7.add(jMenu8);

        jMenu9.setText("Transacciones por tipo de documentos");
        jMenu7.add(jMenu9);

        jMenu10.setText("Balanza general (Activos, Pasivos y Capital)");
        jMenu7.add(jMenu10);

        jMenu11.setText("Balanza por comprobacion");
        jMenu7.add(jMenu11);

        jMenu12.setText("Resumen de gastos generales");
        jMenu7.add(jMenu12);

        jMenu13.setText("Estado de ganacias y perdidad");
        jMenu7.add(jMenu13);

        jMenuBar2.add(jMenu7);

        setJMenuBar(jMenuBar2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 1141, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(13, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void MmUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmUsuarioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MmUsuarioActionPerformed

    private void MmUsuario1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmUsuario1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MmUsuario1ActionPerformed

    private void Nro_CtaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Nro_CtaActionPerformed
         AutocompletadoCtaPadre();        
    }//GEN-LAST:event_Nro_CtaActionPerformed

    private void Grupo_CtaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Grupo_CtaActionPerformed
        String grupo = String.valueOf(Grupo_Cta.getSelectedItem()).trim();
        if (grupo.equals("Activo") || grupo.equals("Costos") || grupo.equals("Gastos")) {
            Origen_Cta.setText("Débito");
        } else {
            Origen_Cta.setText("Crédito");
        }

        if (Creando_modificando.getText().equals("Creando...")) {
            switch (grupo) {
                case "Activo":
                    Nro_Cta.setText("1");
                    break;
                case "Pasivo":
                    Nro_Cta.setText("2");
                    break;
                case "Capital":
                    Nro_Cta.setText("3");
                    break;
                case "Ingresos":
                    Nro_Cta.setText("4");
                    break;
                case "Gastos":
                    Nro_Cta.setText("5");
                    break;
                case "Costos":
                    Nro_Cta.setText("6");
                    break;
                default:
                    Nro_Cta.setText("");
                    Origen_Cta.setText("");
                    break;
            }
        
            AutocompletadoCtaPadre();
        }
    }//GEN-LAST:event_Grupo_CtaActionPerformed

    private void BtGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtGuardarActionPerformed
        String NoCuenta = Nro_Cta.getText().trim();
        String Descripcion = Descripcion_Cta.getText().trim();
        String Tipo = String.valueOf(Tipo_Cta.getSelectedItem());
        int Nivel = ((Number) Nivel_Cta.getValue()).intValue();
        String CtaPadre = Cta_Padre.getText().trim();
        String Grupo = String.valueOf(Grupo_Cta.getSelectedItem());
        String fecha = Fecha_Creacion_Cta.getText();
        String hora = Hora_Creacion_Cta.getText();
        String debito = Debito_Acum_Cta.getText();
        String credito = Credito_Acum_Cta.getText();
        String balance = Balance_Cta.getText();
        
        File archivo = new File("./GuardadoDatos/CatologoCuentas.txt");
        ArrayList<String> lineas = new ArrayList<>();
        boolean encontrado = false;
        try { // aqui empieza modificado
            if (archivo.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(archivo));
                String linea;
                while ((linea = br.readLine()) != null) {
                    if (linea.trim().isEmpty()) continue;
                    String[] datos = linea.split(" - ", -1);
                    if (datos[0].trim().equalsIgnoreCase(NoCuenta)) {
                        lineas.add(datos[0] + " - " + Descripcion + " - " + Tipo + " - " + Nivel
                        + " - " + CtaPadre + " - " + Grupo + " - " + fecha + " - " + hora
                        + " - " + debito + " - " + credito + " - " + balance);
                        encontrado = true;
                    } else{
                        lineas.add(linea);
                    }
                }
                br.close();
            } // aqui termina modificado
    
            if (!encontrado) { //aqui empieza guardado si ni existe
                         lineas.add(NoCuenta+ " - " + Descripcion + " - " + Tipo + " - " + Nivel
                        + " - " + CtaPadre + " - " + Grupo + " - " + fecha + " - " + hora
                        + " - " + debito + " - " + credito + " - " + balance);
            } // aqui termina guardado
    
            try (PrintWriter pw = new PrintWriter(new FileWriter(archivo, false))) {
                for (String l : lineas) {
                    pw.println(l);
                }
                if (pw.checkError()) {
                    throw new IOException("Error al escribir el archivo.");
                }
            }
    
            if (encontrado) {
                JOptionPane.showMessageDialog(this, "Cuenta modificada correctamente.");
            } else {
                JOptionPane.showMessageDialog(this, "Cuenta guardada correctamente.");
            }
            LimpiarCampos();
            cargarTabla();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar la cuenta: " + e.getMessage());
        }    
    }//GEN-LAST:event_BtGuardarActionPerformed

    private void Debito_Acum_CtaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Debito_Acum_CtaKeyReleased

    }//GEN-LAST:event_Debito_Acum_CtaKeyReleased

    private void Credito_Acum_CtaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Credito_Acum_CtaKeyReleased

    }//GEN-LAST:event_Credito_Acum_CtaKeyReleased

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
       LimpiarCampos();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void Tabla_catalogoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_Tabla_catalogoMouseClicked
        int fila = Tabla_catalogo.getSelectedRow(); //codigo que me autorrellena las casillas si toco la tabla
        if (fila != -1) {
            Nro_Cta.setText(Tabla_catalogo.getValueAt(fila, 0).toString());
            Descripcion_Cta.setText(Tabla_catalogo.getValueAt(fila, 1).toString());
            Tipo_Cta.setSelectedItem(Tabla_catalogo.getValueAt(fila, 2).toString());
            Nivel_Cta.setValue(Integer.parseInt(Tabla_catalogo.getValueAt(fila, 3).toString()));
            Cta_Padre.setText(Tabla_catalogo.getValueAt(fila, 4).toString());
            Grupo_Cta.setSelectedItem(Tabla_catalogo.getValueAt(fila, 5).toString().trim());
            Debito_Acum_Cta.setText(Tabla_catalogo.getValueAt(fila, 6).toString());
            Credito_Acum_Cta.setText(Tabla_catalogo.getValueAt(fila, 7).toString());
            Balance_Cta.setText(Tabla_catalogo.getValueAt(fila, 8).toString());
            Fecha_Creacion_Cta.setText(Tabla_catalogo.getValueAt(fila, 9).toString());
            Hora_Creacion_Cta.setText(Tabla_catalogo.getValueAt(fila, 10).toString());
            
            Creando_modificando.setText("Modificando...");
            String grupo = String.valueOf(Grupo_Cta.getSelectedItem());
            if(grupo.equals("Activo") || grupo.equals("Costos") || grupo.equals("Gastos")){
                Origen_Cta.setText("Débito");
            }else{
                Origen_Cta.setText("Crédito");
            }
        }

    }//GEN-LAST:event_Tabla_catalogoMouseClicked

    private void BtVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtVolverActionPerformed
        this.dispose();
    }//GEN-LAST:event_BtVolverActionPerformed

    private void Cta_PadreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Cta_PadreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_Cta_PadreActionPerformed

    private void jMenuItem11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem11ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem11ActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new CatalogoCuentas().setVisible(true));
        
    }
    private void cargarTabla() {
        File archivo = new File( "./GuardadoDatos/CatologoCuentas.txt");
        DefaultTableModel modelo = (DefaultTableModel) Tabla_catalogo.getModel();
        try (Scanner lector = new Scanner(archivo, "UTF-8")) {
            modelo.setRowCount(0); 
            int numeroLinea = 0;
            
            while (lector.hasNextLine()) {
                String linea = lector.nextLine();
                numeroLinea++;
                if (linea.trim().isEmpty()) {
                    continue;
                }
                String[] datos = linea.split(" - ", -1);
                modelo.addRow(new Object[]{
                    datos[0], //numero
                    datos[1], //descripcion
                    datos[2], //tipo
                    datos[3], //nivel
                    datos[4], //padre
                    datos[5], //grupo
                    datos[8], //debito
                    datos[9], //credito
                    datos[10], //balance
                    datos[6], //fecha
                    datos[7] //hora
                });
            }
            if (lector.ioException() != null) {
                throw lector.ioException();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "No se pudo leer el archivo: " + e.getMessage());
        }
    }
    private void LimpiarCampos(){
        Nro_Cta.setText("");
        Descripcion_Cta.setText("");
        Tipo_Cta.setSelectedIndex(0);
        Nivel_Cta.setValue(0);
        Origen_Cta.setText("");
        Cta_Padre.setText("");
        Grupo_Cta.setSelectedIndex(0);
        Fecha_Creacion_Cta.setText(java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        Hora_Creacion_Cta.setText(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        Balance_Cta.setText("0.00");
        Debito_Acum_Cta.setText("0.00");
        Credito_Acum_Cta.setText("0.00");
        Creando_modificando.setText("Creando...");
        
        
    }
    private void AutocompletadoCtaPadre(){//autocompletado de la cuenta padre y el nivel
        String NoCuenta = Nro_Cta.getText().trim();
        String padre = "0";
        int nivel = 1;
        for (int i = 0; i < Tabla_catalogo.getRowCount(); i++) {
            String cuenta = Tabla_catalogo.getValueAt(i, 0).toString();
            String tipo = Tabla_catalogo.getValueAt(i, 2).toString();
            if (NoCuenta.startsWith(cuenta) && !NoCuenta.equals(cuenta) && tipo.equals("General") && (padre.equals("0") || cuenta.length() > padre.length())) {
                padre = cuenta;
                nivel = Integer.parseInt(
                    Tabla_catalogo.getValueAt(i, 3).toString()) + 1;
            }
        }
        Cta_Padre.setText(padre);
        Nivel_Cta.setValue(nivel);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField Balance_Cta;
    private javax.swing.JButton BtGuardar;
    private javax.swing.JButton BtVolver;
    private javax.swing.JLabel Creando_modificando;
    private javax.swing.JTextField Credito_Acum_Cta;
    private javax.swing.JTextField Cta_Padre;
    private javax.swing.JTextField Debito_Acum_Cta;
    private javax.swing.JTextField Descripcion_Cta;
    private javax.swing.JTextField Fecha_Creacion_Cta;
    private javax.swing.JComboBox<String> Grupo_Cta;
    private javax.swing.JTextField Hora_Creacion_Cta;
    private javax.swing.JMenu MMantenimiento;
    private javax.swing.JMenu MMantenimiento1;
    private javax.swing.JMenuItem MmUsuario;
    private javax.swing.JMenuItem MmUsuario1;
    private javax.swing.JMenuItem MnTransacciones;
    private javax.swing.JMenuItem MnTransacciones1;
    private javax.swing.JSpinner Nivel_Cta;
    private javax.swing.JTextField Nro_Cta;
    private javax.swing.JTextField Origen_Cta;
    private javax.swing.JTable Tabla_catalogo;
    private javax.swing.JComboBox<String> Tipo_Cta;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu10;
    private javax.swing.JMenu jMenu11;
    private javax.swing.JMenu jMenu12;
    private javax.swing.JMenu jMenu13;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenu jMenu6;
    private javax.swing.JMenu jMenu7;
    private javax.swing.JMenu jMenu8;
    private javax.swing.JMenu jMenu9;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JMenuItem jMenuItem10;
    private javax.swing.JMenuItem jMenuItem11;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JMenuItem jMenuItem6;
    private javax.swing.JMenuItem jMenuItem7;
    private javax.swing.JMenuItem jMenuItem8;
    private javax.swing.JMenuItem jMenuItem9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    // End of variables declaration//GEN-END:variables
}
