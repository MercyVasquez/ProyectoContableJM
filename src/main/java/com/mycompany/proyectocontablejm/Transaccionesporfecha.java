package com.mycompany.proyectocontablejm;

import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class Transaccionesporfecha extends JFrame {

    private final Color AZUL = new Color(28, 69, 203);
    private final Color AZUL_OSCURO = new Color(13, 42, 110);
    private final Color AMARILLO = new Color(255, 211, 55);
    private final Color ROJO = new Color(239, 83, 92);
    private final Color FONDO = new Color(243, 249, 255);
    private final Color BORDE = new Color(185, 212, 238);
    private TableRowSorter<DefaultTableModel> filtroTabla;
    private JTable tabla;
    private JDateChooser fechaInicial;
    private JDateChooser fechaFinal;

    public Transaccionesporfecha() {
        setTitle("JM Contable | Transacciones por rango de fechas");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1280, 830);
        setMinimumSize(new Dimension(1100, 740));
        setLocationRelativeTo(null);

        crearInterfaz();
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
        filtroTabla = new TableRowSorter<>(modelo);
        tabla.setRowSorter(filtroTabla);
        cargarTransacciones();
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
    private double convertirNumero(String texto) {
          try {
              return Double.parseDouble(texto.trim());
          } catch (NumberFormatException error) {
              return 0;
          }
      }

    private void crearInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FONDO);

        raiz.add(crearMenu(), BorderLayout.NORTH);
        raiz.add(crearCuerpo(), BorderLayout.CENTER);

        setContentPane(raiz);
    }

    private JPanel crearMenu() {
        JPanel barraCompleta = new JPanel(new BorderLayout());
        barraCompleta.setBackground(AZUL);
        barraCompleta.setPreferredSize(new Dimension(1, 82));

        barraCompleta.setBorder(
                BorderFactory.createMatteBorder(
                        0, 0, 5, 0, AMARILLO
                )
        );

        JMenuBar barra = new JMenuBar();
        barra.setBackground(AZUL);
        barra.setOpaque(true);
        barra.setBorder(BorderFactory.createEmptyBorder());

        JMenu mantenimiento = crearMenuSuperior(
                "Mantenimiento",
                "Mantenimiento.png"
        );

        JMenu movimiento = crearMenuSuperior(
                "Movimiento",
                "Movimiento.png"
        );

        JMenu procesos = crearMenuSuperior(
                "Procesos",
                "Procesos.png"
        );

        JMenu consultas = crearMenuSuperior(
                "Consultas",
                "Consultas_1.png"
        );

        JMenuItem usuario = crearOpcion("Usuario");
        JMenuItem catalogo = crearOpcion("Catálogo de cuentas");
        JMenuItem transacciones = crearOpcion("Transacciones");
        JMenuItem diario = crearOpcion("Cierre diario");

        JMenuItem consultaCatalogo = crearOpcion(
                "Catálogo de cuentas"
        );

        JMenuItem porFecha = crearOpcion(
                "Transacciones por fecha"
        );

        JMenuItem porRango = crearOpcion(
                "Transacciones por rango de fechas"
        );

        JMenuItem porDocumento = crearOpcion(
                "Transacciones por documento"
        );

        JMenuItem porTipo = crearOpcion(
                "Transacciones por tipo de documento"
        );

        JMenuItem balanzaGeneral = crearOpcion(
                "Balanza general"
        );

        JMenuItem balanzaComprobacion = crearOpcion(
                "Balanza de comprobación"
        );

        JMenuItem gastos = crearOpcion(
                "Resumen de gastos generales"
        );

        JMenuItem ganancias = crearOpcion(
                "Estado de ganancias y pérdidas"
        );

        usuario.addActionListener(evt -> mensaje(
                "Mantenimiento de usuarios"
        ));

        catalogo.addActionListener(evt -> mensaje(
                "Catálogo de cuentas"
        ));

        transacciones.addActionListener(evt -> mensaje(
                "Registro de transacciones"
        ));

        diario.addActionListener(evt -> mensaje(
                "Cierre diario"
        ));

        consultaCatalogo.addActionListener(evt -> mensaje(
                "Catálogo de cuentas"
        ));

        porFecha.addActionListener(evt -> mensaje(
                "Transacciones por fecha"
        ));

        porRango.addActionListener(evt -> {
            JOptionPane.showMessageDialog(
                    this,
                    "Ya te encuentras en Transacciones por rango de fechas.",
                    "JM Contable",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        porDocumento.addActionListener(evt -> mensaje(
                "Transacciones por documento"
        ));

        porTipo.addActionListener(evt -> mensaje(
                "Transacciones por tipo de documento"
        ));

        balanzaGeneral.addActionListener(evt -> mensaje(
                "Balanza general"
        ));

        balanzaComprobacion.addActionListener(evt -> mensaje(
                "Balanza de comprobación"
        ));

        gastos.addActionListener(evt -> mensaje(
                "Resumen de gastos generales"
        ));

        ganancias.addActionListener(evt -> mensaje(
                "Estado de ganancias y pérdidas"
        ));

        mantenimiento.add(usuario);
        mantenimiento.add(catalogo);

        movimiento.add(transacciones);

        procesos.add(diario);

        consultas.add(consultaCatalogo);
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

        barraCompleta.add(barra, BorderLayout.WEST);
        barraCompleta.add(rellenoAzul, BorderLayout.CENTER);

        return barraCompleta;
    }

    private JMenu crearMenuSuperior(
            String texto,
            String nombreIcono
    ) {
        JMenu menu = new JMenu(texto);

        menu.setIcon(cargarIconoMenu(nombreIcono));
        menu.setIconTextGap(12);
        menu.setBackground(AZUL);
        menu.setForeground(Color.WHITE);
        menu.setOpaque(true);

        menu.setFont(new Font(
                "Bahnschrift",
                Font.BOLD,
                19
        ));

        menu.setBorder(BorderFactory.createEmptyBorder(
                25, 33, 25, 33
        ));

        menu.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                menu.setBackground(new Color(56, 101, 215));
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                menu.setBackground(AZUL);
            }
        });

        menu.getPopupMenu().setBackground(Color.WHITE);

        menu.getPopupMenu().setBorder(
                BorderFactory.createLineBorder(
                        new Color(205, 219, 240)
                )
        );

        return menu;
    }

    private JMenuItem crearOpcion(String texto) {
        JMenuItem opcion = new JMenuItem(texto);

        opcion.setBackground(Color.WHITE);
        opcion.setForeground(AZUL_OSCURO);
        opcion.setOpaque(true);

        opcion.setFont(new Font(
                "Bahnschrift",
                Font.PLAIN,
                16
        ));

        opcion.setBorder(BorderFactory.createEmptyBorder(
                12, 22, 12, 38
        ));

        opcion.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                opcion.setBackground(
                        new Color(232, 241, 255)
                );
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                opcion.setBackground(Color.WHITE);
            }
        });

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
                original = new ImageIcon(
                        archivo.getAbsolutePath()
                );
            }
        }

        if (original == null || original.getIconWidth() <= 0) {
            return null;
        }

        int ancho = original.getIconWidth();
        int alto = original.getIconHeight();

        java.awt.image.BufferedImage imagenBlanca =
                new java.awt.image.BufferedImage(
                        ancho,
                        alto,
                        java.awt.image.BufferedImage.TYPE_INT_ARGB
                );

        Graphics2D g2 = imagenBlanca.createGraphics();
        g2.drawImage(original.getImage(), 0, 0, null);
        g2.dispose();

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int pixel = imagenBlanca.getRGB(x, y);
                int transparencia = (pixel >> 24) & 0xff;

                if (transparencia > 10) {
                    int blanco = (transparencia << 24)
                            | (255 << 16)
                            | (255 << 8)
                            | 255;

                    imagenBlanca.setRGB(x, y, blanco);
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

        cuerpo.setBorder(BorderFactory.createEmptyBorder(
                22, 38, 25, 38
        ));

        GridBagConstraints posicion = new GridBagConstraints();
        posicion.gridx = 0;
        posicion.weightx = 1;

        posicion.gridy = 0;
        posicion.weighty = 0;
        posicion.fill = GridBagConstraints.HORIZONTAL;
        posicion.insets = new Insets(0, 0, 15, 0);
        cuerpo.add(crearEncabezado(), posicion);

        posicion.gridy = 1;
        posicion.weighty = 0;
        posicion.fill = GridBagConstraints.HORIZONTAL;
        posicion.insets = new Insets(0, 0, 14, 0);
        cuerpo.add(crearFiltro(), posicion);

        posicion.gridy = 2;
        posicion.weighty = 0;
        posicion.fill = GridBagConstraints.HORIZONTAL;
        posicion.insets = new Insets(0, 0, 14, 0);
        cuerpo.add(crearTarjetaTabla(), posicion);

        posicion.gridy = 3;
        posicion.weighty = 0;
        posicion.fill = GridBagConstraints.HORIZONTAL;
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
                FlowLayout.LEFT, 16, 0
        ));

        encabezado.setBackground(FONDO);
        encabezado.setPreferredSize(new Dimension(1, 104));

        IconoTransaccion icono = new IconoTransaccion();
        icono.setPreferredSize(new Dimension(95, 82));

        JPanel textos = new JPanel();
        textos.setBackground(FONDO);

        textos.setLayout(new BoxLayout(
                textos,
                BoxLayout.Y_AXIS
        ));

        JLabel titulo = new JLabel(
                "Transacciones por rango de fechas"
        );

        titulo.setForeground(AZUL_OSCURO);

        titulo.setFont(new Font(
                "Bahnschrift",
                Font.BOLD,
                34
        ));

        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Consulta los movimientos registrados entre dos fechas."
        );

        subtitulo.setForeground(new Color(82, 101, 139));

        subtitulo.setFont(new Font(
                "Bahnschrift",
                Font.PLAIN,
                19
        ));

        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        textos.add(Box.createVerticalGlue());
        textos.add(titulo);
        textos.add(Box.createRigidArea(new Dimension(1, 7)));
        textos.add(subtitulo);
        textos.add(Box.createVerticalGlue());

        encabezado.add(icono);
        encabezado.add(textos);

        return encabezado;
    }

    private JPanel crearFiltro() {
        PanelRedondeado filtro = new PanelRedondeado(
                Color.WHITE, BORDE, 18, 1
        );

        filtro.setLayout(new FlowLayout(
                FlowLayout.LEFT, 22, 19
        ));

        filtro.setPreferredSize(new Dimension(1, 92));

        JLabel textoInicial = crearLabelFiltro(
                "Fecha inicial"
        );

        JLabel textoFinal = crearLabelFiltro(
                "Fecha final"
        );

        fechaInicial = crearCalendario();
        fechaFinal = crearCalendario();

        JButton buscar = new JButton("Buscar");
        estiloBoton(buscar, AZUL, Color.WHITE, false);

        buscar.setPreferredSize(new Dimension(150, 45));

        buscar.addActionListener(evt -> BnBuscarActionPerformed(evt));

        filtro.add(textoInicial);
        filtro.add(fechaInicial);
        filtro.add(Box.createRigidArea(new Dimension(24, 1)));
        filtro.add(textoFinal);
        filtro.add(fechaFinal);
        filtro.add(Box.createRigidArea(new Dimension(18, 1)));
        filtro.add(buscar);

        return filtro;
    }

    private JLabel crearLabelFiltro(String texto) {
        JLabel etiqueta = new JLabel(texto);

        etiqueta.setForeground(AZUL_OSCURO);

        etiqueta.setFont(new Font(
                "Bahnschrift",
                Font.BOLD,
                17
        ));

        return etiqueta;
    }

    private JDateChooser crearCalendario() {
        JDateChooser calendario = new JDateChooser();

        calendario.setDateFormatString("dd/MM/yyyy");
        calendario.setPreferredSize(new Dimension(180, 45));

        JTextField campoFecha = (
                (JTextField) calendario
                        .getDateEditor()
                        .getUiComponent()
        );

        campoFecha.setFont(new Font(
                "Bahnschrift",
                Font.PLAIN,
                16
        ));

        campoFecha.setForeground(AZUL_OSCURO);
        campoFecha.setBackground(Color.WHITE);

        campoFecha.setBorder(new BordeRedondeado(
                new Color(185, 202, 230),
                12,
                1
        ));

        return calendario;
    }

    private JPanel crearTarjetaTabla() {
        PanelRedondeado tarjeta = new PanelRedondeado(
                Color.WHITE, BORDE, 20, 1
        );

        tarjeta.setLayout(new BorderLayout(0, 16));

        tarjeta.setBorder(BorderFactory.createEmptyBorder(
                22, 25, 22, 25
        ));

        tarjeta.setPreferredSize(new Dimension(1, 315));
        tarjeta.setMinimumSize(new Dimension(1, 315));

        JLabel titulo = new JLabel(
                "Movimientos encontrados"
        );

        titulo.setFont(new Font(
                "Bahnschrift",
                Font.BOLD,
                25
        ));

        titulo.setForeground(AZUL_OSCURO);

        tarjeta.add(titulo, BorderLayout.NORTH);

        String[] columnas = {
            "No. documento",
            "Fecha",
            "Tipo",
            "Descripción",
            "Débito",
            "Crédito",
            "Monto"
        };

        DefaultTableModel modelo = new DefaultTableModel(
                columnas,
                0
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);

        tabla.setFont(new Font(
                "Bahnschrift",
                Font.PLAIN,
                15
        ));

        tabla.setForeground(new Color(28, 42, 72));
        tabla.setBackground(Color.WHITE);
        tabla.setRowHeight(34);
        tabla.setGridColor(new Color(210, 220, 232));
        tabla.setShowGrid(true);

        tabla.setSelectionBackground(
                new Color(226, 239, 255)
        );

        tabla.setSelectionForeground(AZUL_OSCURO);
        tabla.setFillsViewportHeight(true);

        DefaultTableCellRenderer contenido =
                new DefaultTableCellRenderer();

        contenido.setHorizontalAlignment(
                SwingConstants.CENTER
        );

        contenido.setFont(new Font(
                "Bahnschrift",
                Font.PLAIN,
                15
        ));

        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(contenido);
        }

        DefaultTableCellRenderer encabezado =
                new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tabla,
                    Object valor,
                    boolean seleccionado,
                    boolean enfocado,
                    int fila,
                    int columna
            ) {
                JLabel etiqueta = (JLabel) super
                        .getTableCellRendererComponent(
                                tabla,
                                valor,
                                seleccionado,
                                enfocado,
                                fila,
                                columna
                        );

                etiqueta.setHorizontalAlignment(
                        SwingConstants.CENTER
                );

                etiqueta.setFont(new Font(
                        "Bahnschrift",
                        Font.BOLD,
                        15
                ));

                etiqueta.setForeground(Color.WHITE);
                etiqueta.setBackground(AZUL);
                etiqueta.setOpaque(true);

                return etiqueta;
            }
        };

        tabla.getTableHeader().setDefaultRenderer(encabezado);

        tabla.getTableHeader().setPreferredSize(
                new Dimension(1, 38)
        );

        tabla.getTableHeader().setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tabla);

        scroll.setBorder(BorderFactory.createLineBorder(
                new Color(195, 212, 234)
        ));

        scroll.getViewport().setBackground(Color.WHITE);

        tarjeta.add(scroll, BorderLayout.CENTER);

        return tarjeta;
    }

    private JPanel crearBotones() {
        JPanel botones = new JPanel(new FlowLayout(
                FlowLayout.RIGHT, 18, 0
        ));

        botones.setBackground(FONDO);
        botones.setPreferredSize(new Dimension(1, 55));

        JButton exportar = new JButton("Exportar PDF");
        estiloBoton(exportar, AZUL, Color.WHITE, false);

        exportar.setPreferredSize(new Dimension(195, 50));

        exportar.addActionListener(evt -> exportarPDF());

        JButton volver = new JButton("Volver");
        estiloBoton(volver, Color.WHITE, ROJO, true);

        volver.setPreferredSize(new Dimension(195, 50));

        volver.addActionListener(evt -> dispose());

        botones.add(exportar);
        botones.add(volver);

        return botones;
    }
    private void exportarPDF() {
        try {
            boolean imprimio = tabla.print(
                    JTable.PrintMode.FIT_WIDTH,
                    new java.text.MessageFormat(
                            "JM Contable - Transacciones por rango de fechas"
                    ),
                    new java.text.MessageFormat(
                            "Página {0}"
                    )
            );

            if (imprimio) {
                JOptionPane.showMessageDialog(
                        this,
                        "Selecciona “Microsoft Print to PDF” "
                        + "en la ventana de impresión para "
                        + "guardar la tabla en PDF.",
                        "Exportar PDF",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (PrinterException error) {
            JOptionPane.showMessageDialog(
                    this,
                    "No fue posible exportar la tabla.\n"
                    + error.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void mensaje(String nombreVista) {
        JOptionPane.showMessageDialog(
                this,
                "La vista \"" + nombreVista
                + "\" se conectará aquí cuando la creemos.",
                "JM Contable",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void estiloBoton(
            JButton boton,
            Color fondo,
            Color letra,
            boolean borde
    ) {
        boton.setUI(new BotonRedondoUI());
        boton.setBackground(fondo);
        boton.setForeground(letra);

        boton.setFont(new Font(
                "Bahnschrift",
                Font.BOLD,
                17
        ));

        boton.setFocusPainted(false);
        boton.setContentAreaFilled(false);
        boton.setOpaque(false);

        if (borde) {
            boton.setBorder(new BordeRedondeado(
                    letra, 14, 2
            ));
        } else {
            boton.setBorder(BorderFactory.createEmptyBorder(
                    4, 20, 4, 20
            ));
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
                    15,
                    15
            );

            g2.dispose();

            paint(g, componente);
        }
    }

    private static class PanelRedondeado extends JPanel {

        private final Color fondo;
        private final Color borde;
        private final int radio;
        private final int grosor;

        public PanelRedondeado(
                Color fondo,
                Color borde,
                int radio,
                int grosor
        ) {
            this.fondo = fondo;
            this.borde = borde;
            this.radio = radio;
            this.grosor = grosor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(fondo);
            g2.fillRoundRect(
                    0,
                    0,
                    getWidth() - 1,
                    getHeight() - 1,
                    radio,
                    radio
            );

            g2.setColor(borde);
            g2.setStroke(new BasicStroke(grosor));

            g2.drawRoundRect(
                    grosor / 2,
                    grosor / 2,
                    getWidth() - grosor,
                    getHeight() - grosor,
                    radio,
                    radio
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    private static class BordeRedondeado extends AbstractBorder {

        private final Color color;
        private final int radio;
        private final int grosor;

        public BordeRedondeado(
                Color color,
                int radio,
                int grosor
        ) {
            this.color = color;
            this.radio = radio;
            this.grosor = grosor;
        }

        @Override
        public Insets getBorderInsets(Component componente) {
            return new Insets(
                    grosor + 7,
                    grosor + 12,
                    grosor + 7,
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

    private static class IconoTransaccion extends JPanel {

        public IconoTransaccion() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            Color azul = new Color(28, 69, 203);

            g2.setColor(azul);
            g2.setStroke(new BasicStroke(4));

            g2.drawRoundRect(15, 12, 52, 58, 10, 10);

            g2.drawLine(15, 31, 67, 31);

            g2.fillRoundRect(25, 21, 5, 5, 2, 2);
            g2.fillRoundRect(39, 21, 5, 5, 2, 2);
            g2.fillRoundRect(25, 42, 7, 7, 2, 2);
            g2.fillRoundRect(39, 42, 7, 7, 2, 2);
            g2.fillRoundRect(53, 42, 7, 7, 2, 2);
            g2.fillRoundRect(25, 55, 7, 7, 2, 2);
            g2.fillRoundRect(39, 55, 7, 7, 2, 2);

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
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jDateChooser1 = new com.toedter.calendar.JDateChooser();
        jDateChooser2 = new com.toedter.calendar.JDateChooser();
        BnBuscar = new javax.swing.JButton();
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

        jLabel2.setText("movimientos encontrados");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 774, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(33, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        jLabel1.setText("trasacciones por rango de fecha");

        jButton1.setText("Esportar pdf");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("Volver");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel3.setText("Fecha inicial");

        jLabel4.setText("Fecha final");

        BnBuscar.setText("Buscar");
        BnBuscar.addActionListener(this::BnBuscarActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(79, 79, 79)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jDateChooser2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(103, 103, 103)
                .addComponent(BnBuscar)
                .addContainerGap(121, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(43, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(BnBuscar)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jDateChooser2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jDateChooser1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel4)
                        .addComponent(jLabel3)))
                .addGap(34, 34, 34))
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
                .addGap(38, 38, 38)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton2)
                        .addGap(68, 68, 68))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(29, 29, 29))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2))
                .addGap(30, 30, 30))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void MmUsuario1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmUsuario1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MmUsuario1ActionPerformed

    private void jMenuItem11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem11ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItem11ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton2ActionPerformed

    private void BnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BnBuscarActionPerformed
        Date inicio = fechaInicial.getDate();
        Date fin = fechaFinal.getDate();
        
        if (inicio == null && fin == null) {
            filtroTabla.setRowFilter(null);
            return;
        }
        if (inicio == null || fin == null) {
            JOptionPane.showMessageDialog(this,"Selecciona la fecha inicial y la fecha final.","Fechas requeridas",JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (fin.before(inicio)) {
            JOptionPane.showMessageDialog(this,"La fecha final no puede ser menor que la fecha inicial.","Rango inválido",JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");
        
        filtroTabla.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel,? extends Integer> entrada) {
                try {
                    Date fechaTabla = formato.parse(entrada.getStringValue(1));

                    return !fechaTabla.before(inicio)&& !fechaTabla.after(fin);

                } catch (Exception error) {
                    return false;
                }
            }
        });
    }//GEN-LAST:event_BnBuscarActionPerformed

    /**
     * @param args the command line arguments
     */
   public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Transaccionesporfecha().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BnBuscar;
    private javax.swing.JMenu MMantenimiento1;
    private javax.swing.JMenuItem MmUsuario1;
    private javax.swing.JMenuItem MnTransacciones1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private com.toedter.calendar.JDateChooser jDateChooser1;
    private com.toedter.calendar.JDateChooser jDateChooser2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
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
