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
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 *
 * @author 2723g
 */
public class MantenimientoUsuario extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(
                    MantenimientoUsuario.class.getName()
            );

    private final Color AZUL = new Color(29, 67, 199);
    private final Color AZUL_OSCURO = new Color(18, 48, 126);
    private final Color AZUL_HOVER = new Color(48, 90, 220);
    private final Color AMARILLO = new Color(255, 210, 71);
    private final Color FONDO = new Color(246, 249, 255);
    private final Color CORAL = new Color(232, 92, 103);
    private final Color BORDE = new Color(151, 190, 255);
    private String nivel;
    private JPanel barraSuperior;

    public MantenimientoUsuario(String nivel) {
        initComponents();
        decorarVentana();
        this.nivel = nivel;
    }

    private void decorarVentana() {
        setTitle("JM Contable | Mantenimiento de usuarios");
        setMinimumSize(new Dimension(1050, 680));
        setSize(1120, 720);

        crearMenu();
        crearContenido();

        setLocationRelativeTo(null);
    }

   private void crearMenu() {
    barraSuperior = new JPanel(new BorderLayout());
    barraSuperior.setBackground(AZUL);
    barraSuperior.setPreferredSize(new Dimension(1, 75));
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

    JMenuItem catalogoMantenimiento = crearOpcion("Catálogo de cuentas");
    catalogoMantenimiento.addActionListener(evt -> {
        CatalogoCuentas ventana = new CatalogoCuentas();
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    });

    JMenuItem transacciones = crearOpcion("Transacciones");

    JMenuItem diario = crearOpcion("Cierre diario");
    JMenuItem fiscal = crearOpcion("Cierre fiscal");

    // Opciones de CONSULTAS
    JMenuItem catalogoConsultas = crearOpcion("Catálogo de cuentas");
    catalogoConsultas.addActionListener(evt -> {
        CatalogoCuentas ventana = new CatalogoCuentas();
        ventana.setLocationRelativeTo(this);
        ventana.setVisible(true);
    });

    JMenuItem porFecha = crearOpcion("Transacciones por fecha");
    porFecha.addActionListener(evt -> {
        JOptionPane.showMessageDialog(
                this,
                "La consulta por fecha estará disponible próximamente.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        );
    });

    JMenuItem porRango = crearOpcion(
            "Transacciones por rango de fechas"
    );
    porRango.addActionListener(evt -> {
        JOptionPane.showMessageDialog(
                this,
                "La consulta por rango de fechas estará disponible próximamente.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        );
    });

    JMenuItem porDocumento = crearOpcion(
            "Transacciones por documento"
    );
    porDocumento.addActionListener(evt -> {
        JOptionPane.showMessageDialog(
                this,
                "La consulta por documento estará disponible próximamente.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        );
    });

    JMenuItem porTipo = crearOpcion(
            "Transacciones por tipo de documento"
    );
    porTipo.addActionListener(evt -> {
        JOptionPane.showMessageDialog(
                this,
                "La consulta por tipo de documento estará disponible próximamente.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        );
    });

    JMenuItem balanzaGeneral = crearOpcion(
            "Balanza general (Activos, Pasivos y Capital)"
    );
    balanzaGeneral.addActionListener(evt -> {
        JOptionPane.showMessageDialog(
                this,
                "La balanza general estará disponible próximamente.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        );
    });

    JMenuItem balanzaComprobacion = crearOpcion(
            "Balanza de comprobación"
    );
    balanzaComprobacion.addActionListener(evt -> {
        JOptionPane.showMessageDialog(
                this,
                "La balanza de comprobación estará disponible próximamente.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        );
    });

    JMenuItem gastos = crearOpcion(
            "Resumen de gastos generales"
    );
    gastos.addActionListener(evt -> {
        JOptionPane.showMessageDialog(
                this,
                "El resumen de gastos estará disponible próximamente.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        );
    });

    JMenuItem ganancias = crearOpcion(
            "Estado de ganancias y pérdidas"
    );
    ganancias.addActionListener(evt -> {
        JOptionPane.showMessageDialog(
                this,
                "El estado de ganancias y pérdidas estará disponible próximamente.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        );
    });

    mantenimiento.add(inicio);
    mantenimiento.add(catalogoMantenimiento);

    movimiento.add(transacciones);

    procesos.add(diario);
    procesos.add(fiscal);

    consultas.add(catalogoConsultas);
    consultas.addSeparator();
    consultas.add(porFecha);
    consultas.add(porRango);
    consultas.add(porDocumento);
    consultas.add(porTipo);
    consultas.addSeparator();
    consultas.add(balanzaGeneral);
    consultas.add(balanzaComprobacion);
    consultas.add(gastos);
    consultas.add(ganancias);

    barra.add(mantenimiento);
    barra.add(movimiento);
    barra.add(procesos);
    barra.add(consultas);

    JPanel rellenoAzul = new JPanel();
    rellenoAzul.setBackground(AZUL);
    rellenoAzul.setOpaque(true);

    barraSuperior.add(barra, BorderLayout.WEST);
    barraSuperior.add(rellenoAzul, BorderLayout.CENTER);

    setJMenuBar(null);
}
    private JMenu crearMenu(String texto, String icono) {
        JMenu menu = new JMenu(texto);

        menu.setIcon(cargarIconoMenu(icono));
        menu.setIconTextGap(12);
        menu.setForeground(Color.WHITE);
        menu.setBackground(AZUL);
        menu.setOpaque(true);
        menu.setFont(new Font("Bahnschrift", Font.BOLD, 18));
        menu.setBorder(
                BorderFactory.createEmptyBorder(20, 28, 20, 28)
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

        JPanel fondo = new JPanel(new BorderLayout(0, 18));
        fondo.setBackground(FONDO);
        fondo.setBorder(
                BorderFactory.createEmptyBorder(28, 38, 28, 38)
        );

        JLabel titulo = new JLabel("Mantenimiento de usuarios");
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 31));
        titulo.setForeground(AZUL_OSCURO);

        JPanel tarjetas = new JPanel(new GridLayout(1, 2, 25, 0));
        tarjetas.setBackground(FONDO);

        crearTarjetaAcceso();
        crearTarjetaPersonal();

        tarjetas.add(jPanel3);
        tarjetas.add(jPanel2);

        JPanel botones = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 14, 0)
        );
        botones.setBackground(FONDO);

        estiloBoton(MGuardar, AZUL, Color.WHITE, false);
        estiloBoton(MModificar, Color.WHITE, AZUL, true);
        estiloBoton(MEliminar, Color.WHITE, CORAL, true);
        estiloBoton(
                MSalir,
                new Color(237, 241, 248),
                AZUL_OSCURO,
                true
        );

        botones.add(MGuardar);
        botones.add(MModificar);
        botones.add(MEliminar);
        botones.add(MSalir);

        fondo.add(titulo, BorderLayout.NORTH);
        fondo.add(tarjetas, BorderLayout.CENTER);
        fondo.add(botones, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);
        raiz.add(barraSuperior, BorderLayout.NORTH);
        raiz.add(fondo, BorderLayout.CENTER);

        setContentPane(raiz);

        revalidate();
        repaint();
    }

    private void crearTarjetaAcceso() {
        jPanel3.removeAll();
        jPanel3.setLayout(new GridBagLayout());
        jPanel3.setBackground(Color.WHITE);
        jPanel3.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(BORDE, 22, 1),
                        BorderFactory.createEmptyBorder(25, 30, 25, 30)
                )
        );

        jLabel4.setText("Acceso de la cuenta");
        estiloTituloTarjeta(jLabel4);

        jLabel1.setText("Usuario");
        jLabel2.setText("Contraseña");
        jLabel3.setText("Tipo de usuario");

        estiloEtiqueta(jLabel1);
        estiloEtiqueta(jLabel2);
        estiloEtiqueta(jLabel3);

        estiloCampo(MUsuario);
        estiloCampo(MPassword);

        ADM.setText("Administrador");
        ADM.setFont(new Font("Bahnschrift", Font.BOLD, 15));
        ADM.setBackground(Color.WHITE);

        Normal.setText("Normal");
        Normal.setFont(new Font("Bahnschrift", Font.BOLD, 15));
        Normal.setBackground(Color.WHITE);

        JPanel tipos = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 36, 0)
        );
        tipos.setBackground(Color.WHITE);
        tipos.add(ADM);
        tipos.add(Normal);

        agregarComponente(jPanel3, jLabel4, 0, 0, 0);
        agregarCampo(jPanel3, jLabel1, MUsuario, 1);
        agregarCampo(jPanel3, jLabel2, MPassword, 3);
        agregarComponente(jPanel3, jLabel3, 0, 5, 18);
        agregarComponente(jPanel3, tipos, 0, 6, 4);
    }

    private void crearTarjetaPersonal() {
        jPanel2.removeAll();
        jPanel2.setLayout(new GridBagLayout());
        jPanel2.setBackground(Color.WHITE);
        jPanel2.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(BORDE, 22, 1),
                        BorderFactory.createEmptyBorder(25, 30, 25, 30)
                )
        );

        JLabel titulo = new JLabel("Información personal");
        estiloTituloTarjeta(titulo);

        jLabel5.setText("Nombre");
        jLabel6.setText("Apellido");
        jLabel7.setText("Correo");

        estiloEtiqueta(jLabel5);
        estiloEtiqueta(jLabel6);
        estiloEtiqueta(jLabel7);

        estiloCampo(MNombre);
        estiloCampo(MApellido);
        estiloCampo(MCorreo);

        agregarComponente(jPanel2, titulo, 0, 0, 0);
        agregarCampo(jPanel2, jLabel5, MNombre, 1);
        agregarCampo(jPanel2, jLabel6, MApellido, 3);
        agregarCampo(jPanel2, jLabel7, MCorreo, 5);
    }

    private void agregarCampo(
            JPanel panel, JLabel etiqueta, JComponent campo, int fila
    ) {
        agregarComponente(panel, etiqueta, 0, fila, 20);
        agregarComponente(panel, campo, 0, fila + 1, 4);
    }

    private void agregarComponente(
            JPanel panel,
            Component componente,
            int columna,
            int fila,
            int espacioArriba
    ) {
        GridBagConstraints posicion = new GridBagConstraints();

        posicion.gridx = columna;
        posicion.gridy = fila;
        posicion.weightx = 1;
        posicion.fill = GridBagConstraints.HORIZONTAL;
        posicion.anchor = GridBagConstraints.WEST;
        posicion.insets = new Insets(espacioArriba, 0, 0, 0);

        panel.add(componente, posicion);
    }

    private void estiloTituloTarjeta(JLabel etiqueta) {
        etiqueta.setFont(new Font("Bahnschrift", Font.BOLD, 24));
        etiqueta.setForeground(AZUL_OSCURO);
    }

    private void estiloEtiqueta(JLabel etiqueta) {
        etiqueta.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        etiqueta.setForeground(AZUL_OSCURO);
    }

    private void estiloCampo(JComponent campo) {
        if (campo instanceof JPasswordField password) {
            password.setUI(
                    new javax.swing.plaf.basic.BasicPasswordFieldUI()
            );
            password.setCaretColor(AZUL_OSCURO);

        } else if (campo instanceof JTextField texto) {
            texto.setUI(
                    new javax.swing.plaf.basic.BasicTextFieldUI()
            );
            texto.setCaretColor(AZUL_OSCURO);
        }

        campo.setOpaque(true);
        campo.setBackground(Color.WHITE);
        campo.setForeground(new Color(35, 46, 75));
        campo.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        campo.setPreferredSize(new Dimension(300, 46));
        campo.setBorder(
                new RoundedBorder(
                        new Color(82, 146, 240),
                        13,
                        2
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
        boton.setFont(new Font("Bahnschrift", Font.BOLD, 15));
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setPreferredSize(new Dimension(130, 42));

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
                    0, 0,
                    componente.getWidth() - 1,
                    componente.getHeight() - 1,
                    13, 13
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
                    + (areaTexto.width - medida.stringWidth(texto)) / 2;

            int y = areaTexto.y
                    + (areaTexto.height - medida.getHeight()) / 2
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
                    grosor + 8, grosor + 12,
                    grosor + 8, grosor + 12
            );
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
            g2.setStroke(new BasicStroke(grosor));

            g2.drawRoundRect(
                    x + grosor / 2,
                    y + grosor / 2,
                    ancho - grosor,
                    alto - grosor,
                    radio,
                    radio
            );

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

        buttonGroup1 = new javax.swing.ButtonGroup();
        jPanel1 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        MUsuario = new javax.swing.JTextField();
        jSeparator1 = new javax.swing.JSeparator();
        jLabel2 = new javax.swing.JLabel();
        jSeparator2 = new javax.swing.JSeparator();
        jLabel3 = new javax.swing.JLabel();
        ADM = new javax.swing.JRadioButton();
        Normal = new javax.swing.JRadioButton();
        MPassword = new javax.swing.JPasswordField();
        jPanel2 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        MNombre = new javax.swing.JTextField();
        jSeparator3 = new javax.swing.JSeparator();
        MApellido = new javax.swing.JTextField();
        jSeparator4 = new javax.swing.JSeparator();
        MCorreo = new javax.swing.JTextField();
        MGuardar = new javax.swing.JButton();
        jSeparator5 = new javax.swing.JSeparator();
        MSalir = new javax.swing.JButton();
        MModificar = new javax.swing.JButton();
        MEliminar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(19, 25, 30));

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel4.setBackground(new java.awt.Color(0, 69, 65));
        jLabel4.setFont(new java.awt.Font("Bahnschrift", 1, 21)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 69, 65));
        jLabel4.setText("Mantenimiento de usuario");

        jLabel1.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 69, 65));
        jLabel1.setText("User");

        MUsuario.setFont(new java.awt.Font("Bahnschrift", 0, 14)); // NOI18N
        MUsuario.setBorder(null);
        MUsuario.addActionListener(this::MUsuarioActionPerformed);

        jLabel2.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 69, 65));
        jLabel2.setText("Password");

        jLabel3.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 69, 65));
        jLabel3.setText("Tipo de usuario");

        buttonGroup1.add(ADM);
        ADM.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        ADM.setText("ADM");
        ADM.addActionListener(this::ADMActionPerformed);

        buttonGroup1.add(Normal);
        Normal.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        Normal.setText("Normal");

        MPassword.setFont(new java.awt.Font("Bahnschrift", 0, 14)); // NOI18N
        MPassword.setBorder(null);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jSeparator2)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(MUsuario)
                    .addComponent(jSeparator1)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(ADM, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(Normal, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(MPassword, javax.swing.GroupLayout.DEFAULT_SIZE, 282, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addComponent(jLabel4)))
                .addContainerGap(41, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(63, 63, 63)
                .addComponent(jLabel4)
                .addGap(39, 39, 39)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(MUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(MPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(ADM)
                    .addComponent(Normal))
                .addContainerGap(83, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel5.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 69, 65));
        jLabel5.setText("Nombre");

        jLabel6.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 69, 65));
        jLabel6.setText("Apellido");

        jLabel7.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 69, 65));
        jLabel7.setText("Correo");

        MNombre.setFont(new java.awt.Font("Bahnschrift", 0, 14)); // NOI18N
        MNombre.setBorder(null);
        MNombre.addActionListener(this::MNombreActionPerformed);

        MApellido.setFont(new java.awt.Font("Bahnschrift", 0, 14)); // NOI18N
        MApellido.setBorder(null);

        MCorreo.setFont(new java.awt.Font("Bahnschrift", 0, 14)); // NOI18N
        MCorreo.setBorder(null);

        MGuardar.setBackground(new java.awt.Color(0, 65, 69));
        MGuardar.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        MGuardar.setForeground(new java.awt.Color(255, 255, 255));
        MGuardar.setText("Guardar");
        MGuardar.addActionListener(this::MGuardarActionPerformed);

        MSalir.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        MSalir.setText("Salir");
        MSalir.addActionListener(this::MSalirActionPerformed);

        MModificar.setBackground(new java.awt.Color(0, 65, 69));
        MModificar.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        MModificar.setForeground(new java.awt.Color(255, 255, 255));
        MModificar.setText("Modificar");
        MModificar.setEnabled(false);
        MModificar.addActionListener(this::MModificarActionPerformed);

        MEliminar.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        MEliminar.setText("Eliminar");
        MEliminar.setEnabled(false);
        MEliminar.addActionListener(this::MEliminarActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(40, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(MModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(MSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(MNombre, javax.swing.GroupLayout.DEFAULT_SIZE, 282, Short.MAX_VALUE)
                    .addComponent(jSeparator3)
                    .addComponent(MApellido)
                    .addComponent(jSeparator4)
                    .addComponent(MCorreo)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(MGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(MEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jSeparator5))
                .addGap(31, 31, 31))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(75, 75, 75)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(MNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator3, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(MApellido, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator4, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(MCorreo, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator5, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(MGuardar)
                    .addComponent(MEliminar))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(MModificar)
                    .addComponent(MSalir))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(0, 0, 0))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void ADMActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ADMActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ADMActionPerformed

    private void MNombreActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MNombreActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MNombreActionPerformed

    private void MSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MSalirActionPerformed
        this.dispose();
    }//GEN-LAST:event_MSalirActionPerformed

    private void MGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MGuardarActionPerformed
        //para jenni de mercy: guardar datos
        String usuario = MUsuario.getText().trim();
        String password = new String(MPassword.getPassword()).trim();
        String nombre = MNombre.getText().trim();
        String apellido = MApellido.getText().trim();
        String correo = MCorreo.getText().trim();
    
        // guardar tipo de usuario
        String nivel = "";
        if (ADM.isSelected()) {
            nivel = "Admin"; // O "ADM", asegúrate que coincida con lo que evalúa tu Login
        } else if (Normal.isSelected()) {
            nivel = "Normal";
        }
        if (usuario.isEmpty() || password.isEmpty() || nivel.isEmpty() || 
                nombre.isEmpty() || apellido.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No dejar nada vacio.");
            return;
        }
        if (!apellido.matches("[\\p{L} ]+") || !nombre.matches("[\\p{L} ]+")) {
            JOptionPane.showMessageDialog(this, "El nombre y el apellido solo pueden contener letras.");
            return;
        }

        //guardar en txt
        File archivo = new File("./GuardadoDatos/Usuarios.txt");
        try {
            if (archivo.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(archivo));
                String linea;
                while ((linea = br.readLine()) != null) {
                    String[] datos = linea.split(" - ");
                    if (datos[0].trim().equalsIgnoreCase(usuario)) {
                        br.close();
                        JOptionPane.showMessageDialog(this,"El usuario ya existe.","Error",JOptionPane.ERROR_MESSAGE);
                        return;
                    }
            }
            br.close();
            }
            try (FileWriter fw = new FileWriter(archivo, true);PrintWriter pw = new PrintWriter(fw)) {
                pw.println(usuario + " - " + password + " - " + nivel + " - " + nombre + " - " + apellido + " - " + correo);
                JOptionPane.showMessageDialog(this,"Usuario guardado correctamente.");
                limpiarCampos();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,"Error al guardar el usuario: " + e.getMessage());
        }
    }//GEN-LAST:event_MGuardarActionPerformed

    private void MModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MModificarActionPerformed
        String usuario = MUsuario.getText().trim();
        String password = MPassword.getText().trim();
        String nombre = MNombre.getText().trim();
        String apellido = MApellido.getText().trim();
        String correo = MCorreo.getText().trim();
        String nivel = ADM.isSelected() ? "Admin" : (Normal.isSelected() ? "Normal" : "");
        
        if (usuario.isEmpty() || password.isEmpty() || nivel.isEmpty() || 
            nombre.isEmpty() || apellido.isEmpty() || correo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Favor completar todos los campos.");
            return;
        }
        File archivo = new File("./GuardadoDatos/Usuarios.txt");
        if (!archivo.exists()) {
            JOptionPane.showMessageDialog(this, "Ese tal usuario se encuentra entre nosotros?");
            return;
        }
        ArrayList<String> lineas = new ArrayList<>();
        boolean encontrado = false;

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
        String linea;
        while ((linea = br.readLine()) != null) {
            if (linea.trim().isEmpty()) continue;
            String[] datos = linea.split(" - ");
            
            // Si coincide el usuario, conserva datos[0] intacto y actualiza el resto
            if (datos.length > 0 && datos[0].trim().equalsIgnoreCase(usuario)) {
                lineas.add(datos[0] + " - " + password + " - " + nivel + " - " + nombre + " - " + apellido + " - " + correo);
                encontrado = true;
            } else {
                lineas.add(linea);
            }
        }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al leer archivo: " + e.getMessage());
            return;
        }
        if (!encontrado) {
            JOptionPane.showMessageDialog(this, "El usuario no existe. Boton equivocado, dale a crear :)");
            return;
        }
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo, false))) {
            for (String l : lineas) {
                pw.println(l);
        }
            JOptionPane.showMessageDialog(this, "Usuario modificado correctamente.");
            limpiarCampos();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al modificar: " + e.getMessage());
        }
    }//GEN-LAST:event_MModificarActionPerformed

    private void MEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MEliminarActionPerformed
        String usuario = MUsuario.getText().trim();
        File archivo = new File("./GuardadoDatos/Usuarios.txt");
        ArrayList<String> lineas = new ArrayList<>();
        boolean encontrado = false;
        try {
            BufferedReader br = new BufferedReader(new FileReader(archivo));
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] datos = linea.split(" - ", -1);
                if (datos[0].trim().equalsIgnoreCase(usuario)) {
                    encontrado = true;
                } else {
                    lineas.add(linea);
                }
            }
            br.close();
            if (!encontrado) {
                JOptionPane.showMessageDialog(this, "El usuario no existe.");
                return;
            }
            try (FileWriter fw = new FileWriter(archivo, false);PrintWriter pw = new PrintWriter(fw)) {
                for (String registro : lineas) {
                    pw.println(registro);
                }
            }
            JOptionPane.showMessageDialog(this, "Usuario eliminado correctamente.");
            limpiarCampos();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error al eliminar el usuario: " + e.getMessage());
        }
    }//GEN-LAST:event_MEliminarActionPerformed

    private void MUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MUsuarioActionPerformed
       String usuario = MUsuario.getText().trim();
        File archivo = new File("./GuardadoDatos/Usuarios.txt");
        boolean encontrado = false;
        try{
            BufferedReader brd = new BufferedReader(new FileReader(archivo));
            String linea;
            
            while((linea = brd.readLine())!= null){
                
                String[] dato = linea.split(" - ",-1);
                //if(dato)
                
                if(dato[0].equals(usuario)){
                    MPassword.setText(dato[1]);
                    if ("Admin".equals(dato[2])) {
                            ADM.setSelected(true);
                    } else {
                            Normal.setSelected(true);
                    }
                    MNombre.setText(dato[3]);
                    MApellido.setText(dato[4]);
                    MCorreo.setText(dato[5]);
                    encontrado = true;
                    MEliminar.setEnabled(true);
                    MModificar.setEnabled(true);
                    MGuardar.setEnabled(false);
                    break;
                }
            }
         brd.close();
        }catch(IOException e){
            System.out.println("Error: " + e);
        }
    }//GEN-LAST:event_MUsuarioActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new MantenimientoUsuario("Admin").setVisible(true));
    }
    
    private void limpiarCampos() {
        MUsuario.setText("");
        MPassword.setText("");
        MNombre.setText("");
        MApellido.setText("");
        MCorreo.setText("");
        buttonGroup1.clearSelection();
        MUsuario.requestFocus();
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JRadioButton ADM;
    private javax.swing.JTextField MApellido;
    private javax.swing.JTextField MCorreo;
    private javax.swing.JButton MEliminar;
    private javax.swing.JButton MGuardar;
    private javax.swing.JButton MModificar;
    private javax.swing.JTextField MNombre;
    private javax.swing.JPasswordField MPassword;
    private javax.swing.JButton MSalir;
    private javax.swing.JTextField MUsuario;
    private javax.swing.JRadioButton Normal;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private javax.swing.JSeparator jSeparator3;
    private javax.swing.JSeparator jSeparator4;
    private javax.swing.JSeparator jSeparator5;
    // End of variables declaration//GEN-END:variables
}
