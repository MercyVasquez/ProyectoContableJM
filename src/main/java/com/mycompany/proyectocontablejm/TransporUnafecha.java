package com.mycompany.proyectocontablejm;

import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class TransporUnafecha extends JFrame {

    private final Color AZUL = new Color(28, 69, 203);
    private final Color AZUL_HOVER = new Color(48, 92, 220);
    private final Color AZUL_OSCURO = new Color(15, 48, 120);
    private final Color AMARILLO = new Color(255, 211, 55);
    private final Color FONDO = new Color(243, 249, 255);
    private final Color ROJO = new Color(239, 83, 92);
    private final Color BORDE = new Color(193, 213, 235);
    private TableRowSorter<DefaultTableModel> filtroTabla;
    private JTable tabla;
    private JDateChooser fechaConsulta;

    public TransporUnafecha() {
        crearVentana();
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        filtroTabla = new TableRowSorter<>(modelo);
        tabla.setRowSorter(filtroTabla);
        cargarTransacciones();
    }
    
  private double convertirNumero(String texto) {
      try {
          return Double.parseDouble(texto.trim());
      } catch (NumberFormatException error) {
          return 0;
      }
  }
  private void cargarTransacciones() {
      File archivoCabecera = new File("./GuardadoDatos/CabeceraTransacciones.txt");
      File archivoDetalle = new File("./GuardadoDatos/DetalleTransacciones.txt");
      
      DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
      modelo.setRowCount(0);
      try (Scanner lectorCabecera = new Scanner(archivoCabecera, "UTF-8")) {
          
          while (lectorCabecera.hasNextLine()) {
              String lineaCabecera = lectorCabecera.nextLine();
              if (lineaCabecera.trim().isEmpty()) {
                  continue;
              }
              String[] cabecera = lineaCabecera.split(" - ", -1);
              if (cabecera.length < 6) {
                  continue;
              }
              String numeroDocumento = cabecera[0];
              double totalDebito = 0;
              double totalCredito = 0;
              
              try (Scanner lectorDetalle = new Scanner(archivoDetalle, "UTF-8")) {
                  while (lectorDetalle.hasNextLine()) {
                      String lineaDetalle = lectorDetalle.nextLine();
                      if (lineaDetalle.trim().isEmpty()) {
                          continue;
                      }
                      String[] detalle = lineaDetalle.split(" - ", -1);
                      if (detalle.length < 5) {
                          continue;
                      }
                      if (detalle[0].equals(numeroDocumento)) {
                          totalDebito += convertirNumero(detalle[3]);
                          totalCredito += convertirNumero(detalle[4]);
                      }
                  }
              }
              modelo.addRow(new Object[]{
                  cabecera[0],
                  cabecera[1],
                  cabecera[2],
                  cabecera[3],
                  String.format("%.2f", totalDebito),
                  String.format("%.2f", totalCredito),
                  cabecera[5]
              });
          }
      } catch (IOException error) {
          JOptionPane.showMessageDialog(
                this,
                "No se pudieron cargar las transacciones: "
                + error.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
          );
      }
  }

    private void crearVentana() {
        setTitle("JM Contable | Transacciones por fecha");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1280, 830);
        setMinimumSize(new Dimension(1100, 740));
        setLocationRelativeTo(null);

        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(FONDO);

        principal.add(crearMenu(), BorderLayout.NORTH);
        principal.add(crearCuerpo(), BorderLayout.CENTER);

        setContentPane(principal);
    }

    private JPanel crearMenu() {
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(AZUL);
        barraSuperior.setPreferredSize(new Dimension(1, 78));
        barraSuperior.setBorder(
                BorderFactory.createMatteBorder(0, 0, 5, 0, AMARILLO)
        );

        JMenuBar barra = new JMenuBar();
        barra.setBackground(AZUL);
        barra.setOpaque(true);
        barra.setBorder(BorderFactory.createEmptyBorder());

        JMenu mantenimiento = crearMenuSuperior(
                "Mantenimiento", "Mantenimiento.png"
        );

        JMenu movimiento = crearMenuSuperior(
                "Movimiento", "Movimiento.png"
        );

        JMenu procesos = crearMenuSuperior(
                "Procesos", "Procesos.png"
        );

        JMenu consultas = crearMenuSuperior(
                "Consultas", "Consultas_1.png"
        );

        mantenimiento.add(crearOpcion("Panel principal"));
        mantenimiento.add(crearOpcion("Mantenimiento de usuarios"));
        mantenimiento.add(crearOpcion("Catálogo de cuentas"));

        movimiento.add(crearOpcion("Registro de transacciones"));

        procesos.add(crearOpcion("Cierre diario"));

        consultas.add(crearOpcion("Catálogo de cuentas"));
        consultas.add(crearOpcion("Transacciones por fecha"));
        consultas.add(crearOpcion("Transacciones por rango de fechas"));
        consultas.add(crearOpcion("Transacciones por documentos"));
        consultas.add(crearOpcion("Transacciones por tipo de documentos"));
        consultas.add(crearOpcion("Balanza general"));
        consultas.add(crearOpcion("Balanza por comprobación"));
        consultas.add(crearOpcion("Resumen de gastos generales"));
        consultas.add(crearOpcion("Estado de ganancias y pérdida"));

        barra.add(mantenimiento);
        barra.add(movimiento);
        barra.add(procesos);
        barra.add(consultas);

        JPanel espacioAzul = new JPanel();
        espacioAzul.setBackground(AZUL);

        barraSuperior.add(barra, BorderLayout.WEST);
        barraSuperior.add(espacioAzul, BorderLayout.CENTER);

        return barraSuperior;
    }

    private JMenu crearMenuSuperior(String texto, String icono) {
        JMenu menu = new JMenu(texto);

        menu.setIcon(cargarIconoMenu(icono));
        menu.setIconTextGap(12);
        menu.setForeground(Color.WHITE);
        menu.setBackground(AZUL);
        menu.setOpaque(true);
        menu.setFont(new Font("Bahnschrift", Font.BOLD, 19));
        menu.setBorder(
                BorderFactory.createEmptyBorder(21, 40, 21, 40)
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
                BorderFactory.createLineBorder(BORDE)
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
                BorderFactory.createEmptyBorder(12, 20, 12, 40)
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

        opcion.addActionListener(evt -> JOptionPane.showMessageDialog(
                this,
                "Esta opción estará disponible próximamente.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        ));

        return opcion;
    }

    private ImageIcon cargarIconoMenu(String nombreArchivo) {
        java.net.URL ruta = getClass().getResource(
                "/com/mycompany/proyectocontablejm/" + nombreArchivo
        );

        ImageIcon original = null;

        if (ruta != null) {
            original = new ImageIcon(ruta);
        } else {
            java.io.File archivo = new java.io.File(
                    "src/main/java/com/mycompany/proyectocontablejm/"
                    + nombreArchivo
            );

            if (archivo.exists()) {
                original = new ImageIcon(archivo.getAbsolutePath());
            }
        }

        if (original == null || original.getIconWidth() <= 0) {
            return null;
        }

        int ancho = original.getIconWidth();
        int alto = original.getIconHeight();

        BufferedImage imagenBlanca = new BufferedImage(
                ancho,
                alto,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = imagenBlanca.createGraphics();
        g2.drawImage(original.getImage(), 0, 0, null);
        g2.dispose();

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = imagenBlanca.getRGB(x, y);
                int transparencia = (pixel >> 24) & 0xff;

                if (transparencia > 10) {
                    imagenBlanca.setRGB(
                            x,
                            y,
                            (transparencia << 24)
                            | (255 << 16)
                            | (255 << 8)
                            | 255
                    );
                }
            }
        }

        Image iconoFinal = imagenBlanca.getScaledInstance(
                28,
                28,
                Image.SCALE_SMOOTH
        );

        return new ImageIcon(iconoFinal);
    }

    private JPanel crearCuerpo() {
        JPanel cuerpo = new JPanel(new GridBagLayout());
        cuerpo.setBackground(FONDO);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(20, 47, 20, 47));

        GridBagConstraints posicion = new GridBagConstraints();
        posicion.gridx = 0;
        posicion.weightx = 1;
        posicion.fill = GridBagConstraints.HORIZONTAL;

        posicion.gridy = 0;
        posicion.weighty = 0;
        posicion.insets = new Insets(0, 0, 12, 0);
        cuerpo.add(crearEncabezado(), posicion);

        posicion.gridy = 1;
        posicion.insets = new Insets(0, 0, 14, 0);
        cuerpo.add(crearPanelBusqueda(), posicion);

        posicion.gridy = 2;
        posicion.insets = new Insets(0, 0, 14, 0);
        cuerpo.add(crearTarjetaTabla(), posicion);

        posicion.gridy = 3;
        posicion.insets = new Insets(0, 0, 0, 0);
        cuerpo.add(crearBotones(), posicion);

        posicion.gridy = 4;
        posicion.weighty = 1;
        posicion.fill = GridBagConstraints.BOTH;

        JPanel espacioVacio = new JPanel();
        espacioVacio.setOpaque(true);
        espacioVacio.setBackground(FONDO);

        cuerpo.add(espacioVacio, posicion);

        return cuerpo;
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = new JPanel(new FlowLayout(
                FlowLayout.LEFT, 0, 0
        ));
        encabezado.setOpaque(false);
        encabezado.setPreferredSize(new Dimension(1, 102));

        IconoFecha icono = new IconoFecha();

        JLabel titulo = new JLabel("Transacciones por fecha");
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 34));
        titulo.setForeground(AZUL_OSCURO);

        JLabel subtitulo = new JLabel(
                "Consulta los movimientos registrados en una fecha específica."
        );
        subtitulo.setFont(new Font("Bahnschrift", Font.PLAIN, 18));
        subtitulo.setForeground(new Color(91, 108, 142));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setBorder(BorderFactory.createEmptyBorder(7, 20, 0, 0));

        textos.add(titulo);
        textos.add(Box.createRigidArea(new Dimension(1, 8)));
        textos.add(subtitulo);

        encabezado.add(icono);
        encabezado.add(textos);

        return encabezado;
    }

    private JPanel crearPanelBusqueda() {
        PanelRedondeado panel = new PanelRedondeado(Color.WHITE, 22);
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 22, 18));
        panel.setPreferredSize(new Dimension(1, 82));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

        JLabel etiquetaFecha = new JLabel("Fecha");
        etiquetaFecha.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        etiquetaFecha.setForeground(AZUL_OSCURO);

        fechaConsulta = new JDateChooser();
        fechaConsulta.setDateFormatString("dd/MM/yyyy");
        fechaConsulta.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        fechaConsulta.setPreferredSize(new Dimension(205, 42));
        fechaConsulta.setBorder(
                new BordeRedondeado(BORDE, 12, 1)
        );

        JButton botonBuscar = new JButton("Buscar");
        estiloBotonAzul(botonBuscar);
        botonBuscar.setPreferredSize(new Dimension(145, 42));
        botonBuscar.addActionListener(evt -> {BnBuscarActionPerformed(evt);});

        panel.add(etiquetaFecha);
        panel.add(fechaConsulta);
        panel.add(botonBuscar);

        return panel;
    }

    private JPanel crearTarjetaTabla() {
        PanelRedondeado tarjeta = new PanelRedondeado(Color.WHITE, 22);
        tarjeta.setLayout(new BorderLayout(0, 14));
        tarjeta.setPreferredSize(new Dimension(1, 292));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));

        JLabel titulo = new JLabel("Movimientos encontrados");
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 25));
        titulo.setForeground(AZUL_OSCURO);

        tabla = crearTabla();

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(
                new Color(210, 220, 232)
        ));
        scroll.getViewport().setBackground(Color.WHITE);

        tarjeta.add(titulo, BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);

        return tarjeta;
    }

    private JTable crearTabla() {
        String[] columnas = {
            "N. Documento",
            "Fecha",
            "Tipo",
            "Descripción",
            "Débito",
            "Crédito",
            "Monto"
        };
        Object[][] datos = {};

        DefaultTableModel modelo = new DefaultTableModel(
                datos, columnas
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        JTable nuevaTabla = new JTable(modelo);
        nuevaTabla.setRowHeight(38);
        nuevaTabla.setFont(new Font("Bahnschrift", Font.PLAIN, 15));
        nuevaTabla.setForeground(new Color(27, 43, 75));
        nuevaTabla.setGridColor(new Color(215, 223, 235));
        nuevaTabla.setShowVerticalLines(true);
        nuevaTabla.setShowHorizontalLines(true);
        nuevaTabla.setSelectionBackground(new Color(220, 234, 255));
        nuevaTabla.setSelectionForeground(AZUL_OSCURO);
        nuevaTabla.setBackground(Color.WHITE);

        nuevaTabla.getTableHeader().setBackground(AZUL);
        nuevaTabla.getTableHeader().setForeground(Color.WHITE);
        nuevaTabla.getTableHeader().setFont(
                new Font("Bahnschrift", Font.BOLD, 15)
        );
        nuevaTabla.getTableHeader().setPreferredSize(
                new Dimension(1, 43)
        );
        nuevaTabla.getTableHeader().setReorderingAllowed(false);
                DefaultTableCellRenderer encabezado
        = new DefaultTableCellRenderer();

encabezado.setHorizontalAlignment(SwingConstants.CENTER);
encabezado.setOpaque(true);
encabezado.setBackground(AZUL);
encabezado.setForeground(Color.WHITE);
encabezado.setFont(
        new Font("Bahnschrift", Font.BOLD, 14)
);

for (int i = 0; i < nuevaTabla.getColumnCount(); i++) {
    nuevaTabla.getColumnModel()
            .getColumn(i)
            .setHeaderRenderer(encabezado);
}

        DefaultTableCellRenderer centro =
                new DefaultTableCellRenderer();

        centro.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < nuevaTabla.getColumnCount(); i++) {
            nuevaTabla.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centro);
        }

        nuevaTabla.getColumnModel().getColumn(0).setPreferredWidth(110);
        nuevaTabla.getColumnModel().getColumn(1).setPreferredWidth(120);
        nuevaTabla.getColumnModel().getColumn(2).setPreferredWidth(120);
        nuevaTabla.getColumnModel().getColumn(3).setPreferredWidth(300);
        nuevaTabla.getColumnModel().getColumn(4).setPreferredWidth(130);
        nuevaTabla.getColumnModel().getColumn(5).setPreferredWidth(130);
        nuevaTabla.getColumnModel().getColumn(6).setPreferredWidth(130);

        return nuevaTabla;
    }

    private JPanel crearBotones() {
        JPanel botones = new JPanel(new FlowLayout(
                FlowLayout.RIGHT, 22, 0
        ));
        botones.setOpaque(false);
        botones.setPreferredSize(new Dimension(1, 57));

        JButton exportar = new JButton("Exportar PDF");
        estiloBotonAzul(exportar);
        exportar.setPreferredSize(new Dimension(200, 52));
        exportar.addActionListener(evt -> exportarPDF());

        JButton volver = new JButton("Volver");
        estiloBotonBlanco(volver);
        volver.setPreferredSize(new Dimension(180, 52));
        volver.addActionListener(evt -> dispose());

        botones.add(exportar);
        botones.add(volver);

        return botones;
    }

    private void exportarPDF() {
        try {
            boolean exportado = tabla.print(
                    JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat("Transacciones por fecha"),
                    new MessageFormat("JM Contable"),
                    true,
                    null,
                    true,
                    null
            );

            if (exportado) {
                JOptionPane.showMessageDialog(
                        this,
                        "Selecciona Microsoft Print to PDF para guardar el reporte.",
                        "Exportar PDF",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (PrinterException error) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se pudo preparar el documento PDF.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void estiloBotonAzul(JButton boton) {
        boton.setUI(new BotonRedondoUI());
        boton.setBackground(AZUL);
        boton.setForeground(Color.WHITE);
        boton.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setOpaque(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void estiloBotonBlanco(JButton boton) {
        boton.setUI(new BotonRedondoUI());
        boton.setBackground(Color.WHITE);
        boton.setForeground(ROJO);
        boton.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(false);
        boton.setOpaque(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boton.setBorder(new BordeRedondeado(ROJO, 14, 2));
    }

    private static class PanelRedondeado extends JPanel {

        private final Color color;
        private final int radio;

        public PanelRedondeado(Color color, int radio) {
            this.color = color;
            this.radio = radio;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);
            g2.fillRoundRect(
                    0,
                    0,
                    getWidth() - 1,
                    getHeight() - 1,
                    radio,
                    radio
            );

            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class BotonRedondoUI extends BasicButtonUI {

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
                    14,
                    14
            );

            g2.dispose();

            paint(g, componente);
        }
    }

    private static class BordeRedondeado extends AbstractBorder {

        private final Color color;
        private final int radio;
        private final int grosor;

        public BordeRedondeado(Color color, int radio, int grosor) {
            this.color = color;
            this.radio = radio;
            this.grosor = grosor;
        }

        @Override
        public Insets getBorderInsets(Component componente) {
            return new Insets(
                    grosor + 4,
                    grosor + 8,
                    grosor + 4,
                    grosor + 8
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

    private class IconoFecha extends JComponent {

        public IconoFecha() {
            setPreferredSize(new Dimension(120, 95));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(AZUL);
            g2.setStroke(new BasicStroke(6));

            g2.drawRoundRect(20, 16, 62, 65, 12, 12);
            g2.drawLine(20, 38, 82, 38);

            g2.fillRoundRect(31, 9, 8, 18, 4, 4);
            g2.fillRoundRect(63, 9, 8, 18, 4, 4);

            g2.fillRect(31, 49, 10, 9);
            g2.fillRect(48, 49, 10, 9);
            g2.fillRect(65, 49, 10, 9);

            g2.fillRect(31, 64, 10, 9);
            g2.fillRect(48, 64, 10, 9);

            g2.setColor(AMARILLO);
            g2.fillOval(73, 58, 33, 33);

            g2.setColor(new Color(220, 170, 0));
            g2.setStroke(new BasicStroke(3));
            g2.drawOval(73, 58, 33, 33);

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

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        BnBuscar = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jMenuBar2 = new javax.swing.JMenuBar();
        MMantenimiento1 = new javax.swing.JMenu();
        MmUsuario1 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        MnTransacciones1 = new javax.swing.JMenuItem();
        jMenu6 = new javax.swing.JMenu();
        jMenuItem8 = new javax.swing.JMenuItem();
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

        jLabel1.setText("Fecha");

        BnBuscar.setText("Buscar");
        BnBuscar.addActionListener(this::BnBuscarActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36)
                .addComponent(BnBuscar)
                .addContainerGap(475, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(43, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(BnBuscar)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel1)))
                .addGap(34, 34, 34))
        );

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "N. Documento", "Fecha", "Tipo", "Descripción", "Débito", "Crédito", "Monto"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jLabel2.setText("Movimientos encontrados");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addGap(9, 9, 9)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 774, Short.MAX_VALUE)
                    .addGap(10, 10, 10)))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addContainerGap(188, Short.MAX_VALUE))
            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel2Layout.createSequentialGroup()
                    .addGap(51, 51, 51)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(23, Short.MAX_VALUE)))
        );

        jLabel3.setText("Transacciones por fecha ");

        jButton2.setText("Volver");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jButton3.setText("Esportar pdf");
        jButton3.addActionListener(this::jButton3ActionPerformed);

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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(39, 39, 39)
                        .addComponent(jLabel3))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(25, 25, 25)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jButton3)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jButton2))
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addContainerGap(23, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addComponent(jLabel3)
                .addGap(39, 39, 39)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton3)
                    .addComponent(jButton2))
                .addContainerGap(7, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void MmUsuario1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmUsuario1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MmUsuario1ActionPerformed

    private void jMenuItem11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem11ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem11ActionPerformed

    private void BnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BnBuscarActionPerformed
        Date fechaSeleccionada = fechaConsulta.getDate();
        if (fechaSeleccionada == null) {
            filtroTabla.setRowFilter(null);
            return;
        }
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        String fechaBuscada = formato.format(fechaSeleccionada);
        filtroTabla.setRowFilter(RowFilter.regexFilter("^" + Pattern.quote(fechaBuscada) + "$",1));
    }//GEN-LAST:event_BnBuscarActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new TransporUnafecha().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BnBuscar;
    private javax.swing.JMenu MMantenimiento1;
    private javax.swing.JMenuItem MmUsuario1;
    private javax.swing.JMenuItem MnTransacciones1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu10;
    private javax.swing.JMenu jMenu11;
    private javax.swing.JMenu jMenu12;
    private javax.swing.JMenu jMenu13;
    private javax.swing.JMenu jMenu3;
    private javax.swing.JMenu jMenu6;
    private javax.swing.JMenu jMenu7;
    private javax.swing.JMenu jMenu8;
    private javax.swing.JMenu jMenu9;
    private javax.swing.JMenuBar jMenuBar2;
    private javax.swing.JMenuItem jMenuItem10;
    private javax.swing.JMenuItem jMenuItem11;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
