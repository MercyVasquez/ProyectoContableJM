package com.mycompany.proyectocontablejm;

import com.mycompany.proyectocontablejm.PanelPrincipal;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;

public class Login extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(Login.class.getName());

    private final Color AZUL = new Color(29, 67, 199);
    private final Color AZUL_OSCURO = new Color(18, 48, 126);
    private final Color AMARILLO = new Color(255, 210, 71);
    private final Color GRIS_TEXTO = new Color(99, 112, 140);

    public Login() {
        initComponents();
        cargarLogo();
        decorarLogin();
    }

    private void cargarLogo() {
        java.net.URL ruta = getClass().getResource(
                "/com/mycompany/proyectocontablejm/LogoSinL.png"
        );

        ImageIcon original = null;

        if (ruta != null) {
            original = new ImageIcon(ruta);
        } else {
            File archivo = new File(
                    "src/main/java/com/mycompany/proyectocontablejm/LogoSinL.png"
            );

            if (archivo.exists()) {
                original = new ImageIcon(archivo.getAbsolutePath());
            }
        }

        if (original == null || original.getIconWidth() <= 0) {
            jLabel5.setIcon(null);
            jLabel5.setText("JM");
            jLabel5.setFont(new Font("Bahnschrift", Font.BOLD, 58));
            jLabel5.setForeground(AZUL_OSCURO);
            jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
            return;
        }

        jLabel5.setIcon(crearLogoRecortado(original, 285, 175));
        jLabel5.setText("");
        jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel5.setVerticalAlignment(SwingConstants.BOTTOM);
    }

    private ImageIcon crearLogoRecortado(
            ImageIcon iconoOriginal,
            int anchoMaximo,
            int altoMaximo
    ) {
        int anchoOriginal = iconoOriginal.getIconWidth();
        int altoOriginal = iconoOriginal.getIconHeight();

        BufferedImage imagenOriginal = new BufferedImage(
                anchoOriginal,
                altoOriginal,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = imagenOriginal.createGraphics();
        g2.drawImage(iconoOriginal.getImage(), 0, 0, null);
        g2.dispose();

        int minimoX = anchoOriginal;
        int minimoY = altoOriginal;
        int maximoX = -1;
        int maximoY = -1;

        for (int y = 0; y < altoOriginal; y++) {
            for (int x = 0; x < anchoOriginal; x++) {
                int pixel = imagenOriginal.getRGB(x, y);

                int alpha = (pixel >> 24) & 0xff;
                int rojo = (pixel >> 16) & 0xff;
                int verde = (pixel >> 8) & 0xff;
                int azul = pixel & 0xff;

                boolean esBlanco = rojo > 245 && verde > 245 && azul > 245;
                boolean tieneColor = alpha > 10 && !esBlanco;

                if (tieneColor) {
                    minimoX = Math.min(minimoX, x);
                    minimoY = Math.min(minimoY, y);
                    maximoX = Math.max(maximoX, x);
                    maximoY = Math.max(maximoY, y);
                }
            }
        }

        if (maximoX == -1 || maximoY == -1) {
            return iconoOriginal;
        }

        int anchoRecorte = maximoX - minimoX + 1;
        int altoRecorte = maximoY - minimoY + 1;

        BufferedImage imagenRecortada = imagenOriginal.getSubimage(
                minimoX,
                minimoY,
                anchoRecorte,
                altoRecorte
        );

        double escala = Math.min(
                (double) anchoMaximo / anchoRecorte,
                (double) altoMaximo / altoRecorte
        );

        int anchoFinal = (int) (anchoRecorte * escala);
        int altoFinal = (int) (altoRecorte * escala);

        Image imagenFinal = imagenRecortada.getScaledInstance(
                anchoFinal,
                altoFinal,
                Image.SCALE_SMOOTH
        );

        return new ImageIcon(imagenFinal);
    }

    private void decorarLogin() {
        setTitle("JM Contable");
        setMinimumSize(new Dimension(1050, 680));
        setSize(1150, 720);

        crearContenido();

        setLocationRelativeTo(null);
    }

    private void crearContenido() {
        getContentPane().removeAll();

        JPanel raiz = new JPanel(new GridLayout(1, 2));
        raiz.setBackground(Color.WHITE);

        crearLadoIzquierdo();

        FondoAzulPanel ladoDerecho = new FondoAzulPanel();
        ladoDerecho.setLayout(new GridBagLayout());

        crearTarjetaLogin();

        GridBagConstraints posicion = new GridBagConstraints();
        posicion.gridx = 0;
        posicion.gridy = 0;
        posicion.weightx = 1;
        posicion.weighty = 1;
        posicion.anchor = GridBagConstraints.CENTER;

        ladoDerecho.add(jPanel2, posicion);

        raiz.add(jPanel1);
        raiz.add(ladoDerecho);

        setContentPane(raiz);

        revalidate();
        repaint();
    }

    private void crearLadoIzquierdo() {
        jPanel1.removeAll();
        jPanel1.setBackground(Color.WHITE);
        jPanel1.setLayout(new BoxLayout(jPanel1, BoxLayout.Y_AXIS));

        jLabel5.setAlignmentX(CENTER_ALIGNMENT);
        jLabel5.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel5.setVerticalAlignment(SwingConstants.BOTTOM);
        jLabel5.setPreferredSize(new Dimension(470, 180));
        jLabel5.setMaximumSize(new Dimension(470, 180));

        jLabel6.setText("Bienvenido");
        jLabel6.setAlignmentX(CENTER_ALIGNMENT);
        jLabel6.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel6.setFont(new Font("Bahnschrift", Font.BOLD, 42));
        jLabel6.setForeground(AZUL_OSCURO);

        jLabel1.setText("Tu contabilidad, en un solo lugar");
        jLabel1.setAlignmentX(CENTER_ALIGNMENT);
        jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
        jLabel1.setFont(new Font("Bahnschrift", Font.PLAIN, 20));
        jLabel1.setForeground(GRIS_TEXTO);

        JPanel bloqueBienvenida = new JPanel();
        bloqueBienvenida.setBackground(Color.WHITE);
        bloqueBienvenida.setLayout(
                new BoxLayout(bloqueBienvenida, BoxLayout.Y_AXIS)
        );
        bloqueBienvenida.setAlignmentX(CENTER_ALIGNMENT);

        bloqueBienvenida.add(jLabel5);
        bloqueBienvenida.add(Box.createRigidArea(new Dimension(1, 0)));
        bloqueBienvenida.add(jLabel6);
        bloqueBienvenida.add(Box.createRigidArea(new Dimension(1, 12)));
        bloqueBienvenida.add(jLabel1);

        jPanel1.add(Box.createVerticalGlue());
        jPanel1.add(bloqueBienvenida);
        jPanel1.add(Box.createVerticalGlue());

        jPanel1.revalidate();
        jPanel1.repaint();
    }

    private void crearTarjetaLogin() {
        jPanel2.removeAll();
        jPanel2.setLayout(new GridBagLayout());
        jPanel2.setBackground(Color.WHITE);

        jPanel2.setPreferredSize(new Dimension(465, 515));
        jPanel2.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(Color.WHITE, 28, 1),
                        BorderFactory.createEmptyBorder(
                                38, 44, 36, 44
                        )
                )
        );

        jLabel2.setText("Iniciar sesión");
        jLabel2.setFont(new Font("Bahnschrift", Font.BOLD, 35));
        jLabel2.setForeground(AZUL_OSCURO);
        jLabel2.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel linea = new JPanel();
        linea.setBackground(AMARILLO);
        linea.setPreferredSize(new Dimension(128, 7));

        JLabel subtitulo = new JLabel(
                "Ingresa tus datos para continuar."
        );
        subtitulo.setFont(new Font("Bahnschrift", Font.PLAIN, 17));
        subtitulo.setForeground(GRIS_TEXTO);
        subtitulo.setHorizontalAlignment(SwingConstants.CENTER);

        jLabel3.setText("Usuario");
        jLabel3.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        jLabel3.setForeground(AZUL_OSCURO);

        jLabel4.setText("Contraseña");
        jLabel4.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        jLabel4.setForeground(AZUL_OSCURO);

        estiloCampo(Usuario);
        estiloCampo(Contrasena);

        BLogin.setText("Ingresar");
        estiloBoton(BLogin, AZUL, Color.WHITE);

        BSalir.setText("Salir");
        estiloBoton(BSalir, Color.WHITE, AZUL_OSCURO);

        agregar(jPanel2, jLabel2, 0, 0, 0);
        agregar(jPanel2, linea, 0, 1, 14);
        agregar(jPanel2, subtitulo, 0, 2, 20);

        agregar(jPanel2, jLabel3, 0, 3, 34);
        agregar(jPanel2, Usuario, 0, 4, 7);

        agregar(jPanel2, jLabel4, 0, 5, 22);
        agregar(jPanel2, Contrasena, 0, 6, 7);

        agregar(jPanel2, BLogin, 0, 7, 38);
        agregar(jPanel2, BSalir, 0, 8, 18);
    }

    private void agregar(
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
        posicion.anchor = GridBagConstraints.CENTER;
        posicion.insets = new Insets(
                espacioArriba, 0, 0, 0
        );

        panel.add(componente, posicion);
    }

    private void estiloCampo(JTextField campo) {
        if (campo instanceof JPasswordField) {
            campo.setUI(new javax.swing.plaf.basic.BasicPasswordFieldUI());
            ((JPasswordField) campo).setEchoChar('\u2022');
        } else {
            campo.setUI(new javax.swing.plaf.basic.BasicTextFieldUI());
        }

        campo.setFont(new Font("Bahnschrift", Font.PLAIN, 17));
        campo.setForeground(AZUL_OSCURO);
        campo.setCaretColor(AZUL_OSCURO);
        campo.setBackground(new Color(246, 250, 255));
        campo.setOpaque(true);
        campo.setPreferredSize(new Dimension(365, 52));
        campo.setBorder(
                new RoundedBorder(
                        new Color(185, 202, 230),
                        13,
                        2
                )
        );
    }

    private void estiloBoton(
            JButton boton,
            Color fondo,
            Color letra
    ) {
        boton.setUI(new ColorButtonUI());
        boton.setBackground(fondo);
        boton.setForeground(letra);
        boton.setFont(new Font("Bahnschrift", Font.BOLD, 19));
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        boton.setContentAreaFilled(false);
        boton.setPreferredSize(new Dimension(365, 52));
        boton.setBorder(
                BorderFactory.createEmptyBorder(2, 18, 2, 18)
        );
    }

    private static class FondoAzulPanel extends JPanel {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setColor(new Color(24, 63, 196));
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setColor(new Color(71, 111, 235, 95));
            g2.fillOval(
                    getWidth() - 250,
                    -120,
                    410,
                    300
            );

            g2.setColor(new Color(48, 89, 220, 100));
            g2.fillOval(
                    -170,
                    getHeight() - 150,
                    410,
                    280
            );

            g2.dispose();
        }
    }

    private static class ColorButtonUI extends BasicButtonUI {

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
                    grosor + 8,
                    grosor + 12,
                    grosor + 8,
                    grosor + 12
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

        menuBar1 = new java.awt.MenuBar();
        menu1 = new java.awt.Menu();
        menu2 = new java.awt.Menu();
        jPanel1 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        Derecha = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        Usuario = new javax.swing.JTextField();
        jSeparator1 = new javax.swing.JSeparator();
        jSeparator2 = new javax.swing.JSeparator();
        BLogin = new javax.swing.JButton();
        BSalir = new javax.swing.JButton();
        Contrasena = new javax.swing.JPasswordField();

        menu1.setLabel("File");
        menuBar1.add(menu1);

        menu2.setLabel("Edit");
        menuBar1.add(menu2);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(19, 25, 30));

        jLabel5.setText("jLabel5");

        jLabel6.setFont(new java.awt.Font("Bahnschrift", 1, 36)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(255, 255, 255));
        jLabel6.setText("Bienvenido.");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("Accede a tu sistema contable. ");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(43, 43, 43)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 263, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(68, 68, 68)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 256, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(76, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(117, 117, 117)
                .addComponent(jLabel5)
                .addGap(39, 39, 39)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        Derecha.setBackground(new java.awt.Color(19, 25, 30));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Bahnschrift", 1, 36)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 65, 69));
        jLabel2.setText("LOGIN");

        jLabel3.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel3.setText("Usser");

        jLabel4.setFont(new java.awt.Font("Bahnschrift", 1, 16)); // NOI18N
        jLabel4.setText("Password");

        Usuario.setBackground(new java.awt.Color(0, 0, 0, 0));
        Usuario.setBorder(null);
        Usuario.addActionListener(this::UsuarioActionPerformed);

        jSeparator1.setForeground(new java.awt.Color(0, 0, 0));

        jSeparator2.setBackground(new java.awt.Color(0, 0, 0));
        jSeparator2.setForeground(new java.awt.Color(0, 0, 0));

        BLogin.setBackground(new java.awt.Color(0, 65, 69));
        BLogin.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        BLogin.setForeground(new java.awt.Color(255, 255, 255));
        BLogin.setText("Login");
        BLogin.addActionListener(this::BLoginActionPerformed);

        BSalir.setFont(new java.awt.Font("Bahnschrift", 1, 12)); // NOI18N
        BSalir.setText("Salir");
        BSalir.addActionListener(this::BSalirActionPerformed);

        Contrasena.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(125, 125, 125)
                        .addComponent(jLabel2))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(41, 41, 41)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addComponent(BLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 98, Short.MAX_VALUE)
                                .addComponent(BSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 76, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jSeparator1)
                            .addComponent(jSeparator2)
                            .addComponent(Usuario, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(Contrasena))))
                .addContainerGap(34, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(82, 82, 82)
                .addComponent(jLabel2)
                .addGap(34, 34, 34)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Usuario, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(23, 23, 23)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(Contrasena, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jSeparator2, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(51, 51, 51)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(BLogin)
                    .addComponent(BSalir))
                .addContainerGap(65, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout DerechaLayout = new javax.swing.GroupLayout(Derecha);
        Derecha.setLayout(DerechaLayout);
        DerechaLayout.setHorizontalGroup(
            DerechaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(DerechaLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(18, Short.MAX_VALUE))
        );
        DerechaLayout.setVerticalGroup(
            DerechaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, DerechaLayout.createSequentialGroup()
                .addContainerGap(15, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(Derecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(Derecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void UsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_UsuarioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_UsuarioActionPerformed

    private void BLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BLoginActionPerformed
        String login = Usuario.getText().trim();
        String pass = new String(Contrasena.getPassword()).trim();
        boolean encontrado = false;
        String nivel = "";

        File archivo = new File("./GuardadoDatos/Usuarios.txt");
        
        try {
            if (!archivo.exists()) {archivo.createNewFile();}

            try (BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
                String linea;
                
                while ((linea = lector.readLine()) != null) {
                    
                    System.out.println("Línea leída: " + linea);
                    
                    if (linea.trim().isEmpty()) continue;
                    
                    String[] partes = linea.split("\\s*-\\s*", -1);
                    
                    if (partes.length >= 3
                            && partes[0].trim().equalsIgnoreCase(login)
                            && partes[1].trim().equals(pass)) {
                        
                        encontrado = true;
                        nivel = partes[2].trim();
                        break;
                    }
                }           }

        if (encontrado) {
            JOptionPane.showMessageDialog(this, "Hola, bienvenido");
            PanelPrincipal panel = new PanelPrincipal(nivel);
            panel.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "El usuario y/o la contraseña no existen");
            Usuario.setText("");
            Contrasena.setText("");
            Usuario.requestFocus();
        }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error leyendo el archivo: " + e.getMessage());
        }
    }//GEN-LAST:event_BLoginActionPerformed

    private void BSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BSalirActionPerformed
        System.exit(0);
    }//GEN-LAST:event_BSalirActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Login().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BLogin;
    private javax.swing.JButton BSalir;
    private javax.swing.JPasswordField Contrasena;
    private javax.swing.JPanel Derecha;
    private javax.swing.JTextField Usuario;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JSeparator jSeparator2;
    private java.awt.Menu menu1;
    private java.awt.Menu menu2;
    private java.awt.MenuBar menuBar1;
    // End of variables declaration//GEN-END:variables
}
