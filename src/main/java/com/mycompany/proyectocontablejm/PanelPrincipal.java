package com.mycompany.proyectocontablejm;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicMenuBarUI;

public class PanelPrincipal extends javax.swing.JFrame {
    private static final java.util.logging.Logger logger =
        java.util.logging.Logger.getLogger(PanelPrincipal.class.getName());
    private String nivel;
    private final Color AZUL = new Color(29, 67, 199);
    private final Color AZUL_OSCURO = new Color(18, 48, 126);
    private final Color AMARILLO = new Color(255, 210, 71);
    private final Color GRIS_TEXTO = new Color(100, 112, 140);

    public PanelPrincipal(String nivel)  {
        initComponents();
        decorarPantalla();
        this.nivel = nivel;
    if (nivel != null && nivel.equalsIgnoreCase("Admin")) {
        MmUsuario.setEnabled(true);
        MmCatalogo.setEnabled(true);
        MmCierrediario.setEnabled(true);
    } else {
        MmUsuario.setEnabled(false);
        MmCatalogo.setEnabled(false);
        MmCierrediario.setEnabled(false);
    }
    }

    private void decorarPantalla() {
        setTitle("JM Contable");
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        decorarMenu();
        decorarCentro();
    }

   private void decorarMenu() {
    jMenuBar1.setUI(new BasicMenuBarUI());
    jMenuBar1.setBackground(AZUL);
    jMenuBar1.setOpaque(true);
    jMenuBar1.setBorder(
            BorderFactory.createMatteBorder(0, 0, 5, 0, AMARILLO)
    );

    javax.swing.JMenu[] menus = {
        MMantenimiento, jMenu2, jMenu4, jMenu7
    };

    String[] nombres = {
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

    Color azulHover = new Color(48, 90, 220);
    Color celesteClaro = new Color(231, 240, 255);

    for (int i = 0; i < menus.length; i++) {
        javax.swing.JMenu menu = menus[i];

        menu.setText(nombres[i]);
        menu.setIcon(cargarIconoMenu(iconos[i]));
        menu.setIconTextGap(12);

        menu.setBackground(AZUL);
        menu.setForeground(Color.WHITE);
        menu.setOpaque(true);
        menu.setFont(new Font("Bahnschrift", Font.BOLD, 18));
        menu.setBorder(
                BorderFactory.createEmptyBorder(20, 28, 20, 28)
        );

        menu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                menu.setBackground(azulHover);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                menu.setBackground(AZUL);
            }
        });

        menu.getPopupMenu().setBackground(Color.WHITE);
        menu.getPopupMenu().setBorder(
                BorderFactory.createLineBorder(new Color(210, 220, 245))
        );

        for (int j = 0; j < menu.getItemCount(); j++) {
            javax.swing.JMenuItem opcion = menu.getItem(j);

            if (opcion != null) {
                opcion.setBackground(Color.WHITE);
                opcion.setForeground(AZUL_OSCURO);
                opcion.setOpaque(true);
                opcion.setFont(
                        new Font("Bahnschrift", Font.PLAIN, 15)
                );

                opcion.setBorder(
                        BorderFactory.createEmptyBorder(12, 20, 12, 35)
                );

                opcion.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        opcion.setBackground(celesteClaro);
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        opcion.setBackground(Color.WHITE);
                    }
                });
            }
        }
    }
}

   private ImageIcon cargarIconoMenu(String nombreArchivo) {
    File archivo = new File(
            "src/main/java/com/mycompany/proyectocontablejm/" + nombreArchivo
    );

    if (!archivo.exists()) {
        return null;
    }

    try {
        BufferedImage original = ImageIO.read(archivo);

        Image imagenEscalada = escalarAltaCalidad(
                original, 31, 31
        );

        BufferedImage iconoBlanco = new BufferedImage(
                31, 31, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = iconoBlanco.createGraphics();
        g.drawImage(imagenEscalada, 0, 0, null);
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
   
   private void decorarCentro() {
    jPanel1.removeAll();
    jPanel1.setLayout(new java.awt.GridBagLayout());
    jPanel1.setBackground(Color.WHITE);
    jPanel1.setBorder(
            BorderFactory.createEmptyBorder(25, 25, 25, 25)
    );

    JPanel centro = new JPanel();
    centro.setBackground(Color.WHITE);
    centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

    jLabel1.setText("");
    jLabel1.setAlignmentX(CENTER_ALIGNMENT);
    jLabel1.setHorizontalAlignment(SwingConstants.CENTER);
    jLabel1.setPreferredSize(new Dimension(390, 270));
    jLabel1.setMaximumSize(new Dimension(390, 270));

    ajustarLogo();

    JLabel bienvenida = new JLabel("Bienvenido al sistema");
    bienvenida.setAlignmentX(CENTER_ALIGNMENT);
    bienvenida.setHorizontalAlignment(SwingConstants.CENTER);
    bienvenida.setForeground(AZUL_OSCURO);
    bienvenida.setFont(new Font("Bahnschrift", Font.BOLD, 35));

    centro.add(jLabel1);
    centro.add(Box.createRigidArea(new Dimension(1, 8)));
    centro.add(bienvenida);

    java.awt.GridBagConstraints posicion =
            new java.awt.GridBagConstraints();

    posicion.gridx = 0;
    posicion.gridy = 0;
    posicion.weightx = 1;
    posicion.weighty = 1;
posicion.anchor = java.awt.GridBagConstraints.NORTH;
posicion.insets = new java.awt.Insets(85, 0, 0, 0);

    jPanel1.add(centro, posicion);

    jPanel1.revalidate();
    jPanel1.repaint();
}

   private void ajustarLogo() {
    java.io.File archivoLogo = new java.io.File(
            "src/main/java/com/mycompany/proyectocontablejm/JMLogo.png"
    );

    if (!archivoLogo.exists()) {
        jLabel1.setIcon(null);
        jLabel1.setText("JM CONTABLE");
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 40));
        jLabel1.setForeground(AZUL);
        return;
    }

    ImageIcon original = new ImageIcon(
            archivoLogo.getAbsolutePath()
    );

    double escala = Math.min(
            390.0 / original.getIconWidth(),
            270.0 / original.getIconHeight()
    );

    int ancho = (int) (original.getIconWidth() * escala);
int alto = (int) (original.getIconHeight() * escala);

jLabel1.setPreferredSize(new Dimension(ancho, alto));
jLabel1.setMaximumSize(new Dimension(ancho, alto));

Image imagen = escalarAltaCalidad(
        original.getImage(),
        ancho,
        alto
);
    jLabel1.setIcon(new ImageIcon(imagen));
}
   private Image escalarAltaCalidad(
        Image imagenOriginal, int ancho, int alto
) {
    BufferedImage imagenNueva = new BufferedImage(
            ancho, alto, BufferedImage.TYPE_INT_ARGB
    );

    Graphics2D g = imagenNueva.createGraphics();

    g.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC
    );

    g.setRenderingHint(
            RenderingHints.KEY_RENDERING,
            RenderingHints.VALUE_RENDER_QUALITY
    );

    g.drawImage(imagenOriginal, 0, 0, ancho, alto, null);
    g.dispose();

    return imagenNueva;
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        MMantenimiento = new javax.swing.JMenu();
        MmUsuario = new javax.swing.JMenuItem();
        MmCatalogo = new javax.swing.JMenuItem();
        jMenu2 = new javax.swing.JMenu();
        MnTransacciones = new javax.swing.JMenuItem();
        jMenu4 = new javax.swing.JMenu();
        MmCierrediario = new javax.swing.JMenuItem();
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setForeground(new java.awt.Color(255, 255, 255));

        jLabel1.setText("jLabel1");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(330, 330, 330)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(440, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(241, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(220, 220, 220))
        );

        MMantenimiento.setText("Mantenimiento");

        MmUsuario.setText("Usuario");
        MmUsuario.addActionListener(this::MmUsuarioActionPerformed);
        MMantenimiento.add(MmUsuario);

        MmCatalogo.setText("Catalogo de cuentas");
        MmCatalogo.addActionListener(this::MmCatalogoActionPerformed);
        MMantenimiento.add(MmCatalogo);

        jMenuBar1.add(MMantenimiento);

        jMenu2.setText("Movimiento");

        MnTransacciones.setText("Transacciones");
        MnTransacciones.addActionListener(this::MnTransaccionesActionPerformed);
        jMenu2.add(MnTransacciones);

        jMenuBar1.add(jMenu2);

        jMenu4.setText("Procesos");

        MmCierrediario.setText("Cierre diario");
        MmCierrediario.addActionListener(this::MmCierrediarioActionPerformed);
        jMenu4.add(MmCierrediario);

        jMenuBar1.add(jMenu4);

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

        jMenuBar1.add(jMenu7);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void MmCierrediarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmCierrediarioActionPerformed
        CierreDiario cierre = new CierreDiario();
        cierre.setVisible(true);
    }//GEN-LAST:event_MmCierrediarioActionPerformed

    private void MnTransaccionesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnTransaccionesActionPerformed
        Ptransaccion transaccion = new Ptransaccion();
        transaccion.setVisible(true);
    }//GEN-LAST:event_MnTransaccionesActionPerformed

    private void MmCatalogoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmCatalogoActionPerformed
        CatalogoCuentas panel = new CatalogoCuentas();
        panel.setVisible(true);
    }//GEN-LAST:event_MmCatalogoActionPerformed

    private void MmUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmUsuarioActionPerformed
        MantenimientoUsuario user = new MantenimientoUsuario(nivel);
        user.setVisible(true);
    }//GEN-LAST:event_MmUsuarioActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new PanelInfo("Admin").setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenu MMantenimiento;
    private javax.swing.JMenuItem MmCatalogo;
    private javax.swing.JMenuItem MmCierrediario;
    private javax.swing.JMenuItem MmUsuario;
    private javax.swing.JMenuItem MnTransacciones;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu10;
    private javax.swing.JMenu jMenu11;
    private javax.swing.JMenu jMenu12;
    private javax.swing.JMenu jMenu13;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu7;
    private javax.swing.JMenu jMenu8;
    private javax.swing.JMenu jMenu9;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem10;
    private javax.swing.JMenuItem jMenuItem11;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
