package com.mycompany.proyectocontablejm;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.print.Printable;
import java.awt.print.PrinterJob;
import java.awt.print.PrinterException;
import java.text.MessageFormat;

public class BalanzaComprobacion extends JFrame {

    private final Color AZUL = new Color(28, 69, 203);
    private final Color AZUL_HOVER = new Color(48, 92, 220);
    private final Color AZUL_OSCURO = new Color(15, 48, 120);
    private final Color AMARILLO = new Color(255, 211, 55);
    private final Color FONDO = new Color(243, 249, 255);
    private final Color ROJO = new Color(239, 83, 92);
    private final Color BORDE = new Color(193, 213, 235);

    public BalanzaComprobacion() {
        crearVentana();
        cargarBalanza();
    }
    private double convertirNumero(String texto) {
    try {
        return Double.parseDouble(texto.trim());
    } catch (NumberFormatException error) {
        return 0.0;
    }
}
    
    private void cargarBalanza() {
        File archivoCatalogo = new File("./GuardadoDatos/CatologoCuentas.txt");
        File archivoDetalle = new File("./GuardadoDatos/DetalleTransacciones.txt");
        
        DefaultTableModel modeloPrincipal= (DefaultTableModel) tablaPrincipal.getModel();
        DefaultTableModel modeloGanancias = (DefaultTableModel) tablaGanancias.getModel();
        DefaultTableModel modeloGeneral = (DefaultTableModel) tablaGeneral.getModel();
        DefaultTableModel modeloGastos= (DefaultTableModel) tablaGastos.getModel();
        
        modeloPrincipal.setRowCount(0);
        modeloGanancias.setRowCount(0);
        modeloGeneral.setRowCount(0);
        modeloGastos.setRowCount(0);

        Map<String, String> nombres = new HashMap<>();
        Map<String, String> grupos = new HashMap<>();
        Map<String, Double> debePorCuenta = new LinkedHashMap<>();
        Map<String, Double> haberPorCuenta = new LinkedHashMap<>();
        
        try {
            try (Scanner lector = new Scanner(archivoCatalogo, "UTF-8")) {
                while (lector.hasNextLine()) {
                    String linea = lector.nextLine();
                    if (linea.trim().isEmpty()) {
                        continue;
                    }
                    String[] datos = linea.split(" - ", -1);
                    if (datos.length < 11) {
                        continue;
                    }
                    nombres.put(datos[0], datos[1]);
                    grupos.put(datos[0], datos[5]);
                }
            }
            try (Scanner lector = new Scanner(archivoDetalle, "UTF-8")) {
                while (lector.hasNextLine()) {
                    String linea = lector.nextLine();
                    if (linea.trim().isEmpty()) {
                        continue;
                    }
                    String[] datos = linea.split(" - ", -1);
                    if (datos.length < 5) {
                        continue;
                    }
                    String cuenta = datos[2];
                    double debe = convertirNumero(datos[3]);
                    double haber = convertirNumero(datos[4]);
                    
                    debePorCuenta.put(
                        cuenta,
                        debePorCuenta.getOrDefault(cuenta, 0.0) + debe
                    );
                    haberPorCuenta.put(
                        cuenta,
                        haberPorCuenta.getOrDefault(cuenta, 0.0) + haber
                    );
                }
            }
            double totalIngresos = 0;
            double totalGastos = 0;
            
            Map<String, Double> totalPorGrupo = new LinkedHashMap<>();
            for (String cuenta : nombres.keySet()) {
                double debe = debePorCuenta.getOrDefault(cuenta, 0.0);
                double haber = haberPorCuenta.getOrDefault(cuenta, 0.0);
                
                if (debe == 0 && haber == 0) {
                    continue;
                }
                String descripcion = nombres.get(cuenta);
                String grupo = grupos.get(cuenta);
                
                double balance;
                
                if (grupo.equalsIgnoreCase("Activo") || grupo.equalsIgnoreCase("Gastos")) {
                    balance = debe - haber;
                } else {
                    balance = haber - debe;
                }
                modeloPrincipal.addRow(new Object[]{
                    cuenta,
                    descripcion,
                    String.format("%.2f", debe),
                    String.format("%.2f", haber),
                    String.format("%.2f", balance)
                });
                totalPorGrupo.put(grupo,totalPorGrupo.getOrDefault(grupo, 0.0) + balance
                );
                if (grupo.equalsIgnoreCase("Gastos")) {
                    totalGastos += balance;
                    modeloGastos.addRow(new Object[]{
                        descripcion,
                        String.format("%.2f", balance)
                    });
                }
                if (grupo.equalsIgnoreCase("Ingresos")) {
                    totalIngresos += balance;
                }
            }
            for (Map.Entry<String, Double> dato : totalPorGrupo.entrySet()) {
                modeloGeneral.addRow(new Object[]{
                    dato.getKey(),
                    String.format("%.2f", dato.getValue())
                });
            }
            modeloGanancias.addRow(new Object[]{
                "Ingresos",
                String.format("%.2f", totalIngresos)
            });
            modeloGanancias.addRow(new Object[]{
                "Gastos",
                String.format("%.2f", totalGastos)
            });
            modeloGanancias.addRow(new Object[]{
                "Resultado del período",
                String.format("%.2f", totalIngresos - totalGastos)
            });
        } catch (IOException error) {
            JOptionPane.showMessageDialog(
                this,
                "No se pudieron cargar los datos: "
                + error.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
    private void crearVentana() {
        setTitle("JM Contable | Balanza de comprobación");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1450, 900);
        setMinimumSize(new Dimension(1150, 750));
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
        procesos.add(crearOpcion("Cierre fiscal"));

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
        posicion.insets = new Insets(0, 0, 12, 0);
        cuerpo.add(crearEncabezado(), posicion);

        posicion.gridy = 1;
        posicion.insets = new Insets(0, 0, 14, 0);
        cuerpo.add(crearTarjetaPrincipal(), posicion);

        posicion.gridy = 2;
        posicion.insets = new Insets(0, 0, 14, 0);
        cuerpo.add(crearTarjetasResumen(), posicion);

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

        IconoBalanza icono = new IconoBalanza();

        JLabel titulo = new JLabel("Balanza de comprobación");
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 34));
        titulo.setForeground(AZUL_OSCURO);

        JLabel subtitulo = new JLabel(
                "Consulta los débitos, créditos y balances registrados."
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

    private JPanel crearTarjetaPrincipal() {
        PanelRedondeado tarjeta = new PanelRedondeado(Color.WHITE, 22);
        tarjeta.setLayout(new BorderLayout(0, 14));
        tarjeta.setPreferredSize(new Dimension(1, 230));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel titulo = new JLabel("Detalle de cuentas");
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 23));
        titulo.setForeground(AZUL_OSCURO);

        String[] columnas = {
            "Cuenta",
            "Descripción",
            "Débito",
            "Crédito",
            "Balance"
        };

        Object[][] datos = {};

        tablaPrincipal = crearTabla(columnas, datos);

        JScrollPane scroll = new JScrollPane(tablaPrincipal);
        scroll.setBorder(BorderFactory.createLineBorder(
                new Color(210, 220, 232)
        ));
        scroll.getViewport().setBackground(Color.WHITE);

        tarjeta.add(titulo, BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);

        return tarjeta;
    }

    private JPanel crearTarjetasResumen() {
        JPanel tarjetas = new JPanel(new GridLayout(1, 3, 16, 0));
        tarjetas.setOpaque(false);
        tarjetas.setPreferredSize(new Dimension(1, 225));
        tablaGanancias = crearTabla(
            new String[]{"Concepto", "Importe"},
            new Object[][]{}
        );
        tablaGeneral = crearTabla(
                new String[]{"Sección", "Importe"},
                new Object[][]{}
        );
        tablaGastos = crearTabla(
            new String[]{"Concepto", "Importe"},
            new Object[][]{}
        );
        tarjetas.add(crearTarjetaPequena(
            "Estado de ganancias y pérdidas", tablaGanancias
        ));
        tarjetas.add(crearTarjetaPequena("Balanza general", tablaGeneral
        ));
        tarjetas.add(crearTarjetaPequena(
            "Gastos", tablaGastos
        ));
        return tarjetas;
    }

    private JPanel crearTarjetaPequena(String tituloTexto, JTable tablaPequena) {
        PanelRedondeado tarjeta = new PanelRedondeado(Color.WHITE, 20);
        tarjeta.setLayout(new BorderLayout(0, 10));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(17, 16, 17, 16));
    
        JLabel titulo = new JLabel("<html>" + tituloTexto + "</html>");
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        titulo.setForeground(AZUL_OSCURO);
        
        tablaPequena.setRowHeight(29);
        tablaPequena.setFont(new Font("Bahnschrift", Font.PLAIN, 13));
        tablaPequena.getTableHeader().setFont(
            new Font("Bahnschrift", Font.BOLD, 13)
        );
        tablaPequena.getTableHeader().setPreferredSize(
            new Dimension(1, 34)
        );
        JScrollPane scroll = new JScrollPane(tablaPequena);
        scroll.setBorder(BorderFactory.createLineBorder(
            new Color(210, 220, 232)
        ));
        scroll.getViewport().setBackground(Color.WHITE);
        
        tarjeta.add(titulo, BorderLayout.NORTH);
        tarjeta.add(scroll, BorderLayout.CENTER);
        
        return tarjeta;
    }
    private JTable crearTabla(String[] columnas, Object[][] datos) {
        DefaultTableModel modelo = new DefaultTableModel(
                datos, columnas
        ) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        JTable tabla = new JTable(modelo);

        tabla.setRowHeight(37);
        tabla.setFont(new Font("Bahnschrift", Font.PLAIN, 15));
        tabla.setForeground(new Color(27, 43, 75));
        tabla.setGridColor(new Color(215, 223, 235));
        tabla.setShowVerticalLines(true);
        tabla.setShowHorizontalLines(true);
        tabla.setSelectionBackground(new Color(220, 234, 255));
        tabla.setSelectionForeground(AZUL_OSCURO);
        tabla.setBackground(Color.WHITE);

        tabla.getTableHeader().setBackground(AZUL);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(
                new Font("Bahnschrift", Font.BOLD, 15)
        );
        tabla.getTableHeader().setPreferredSize(
                new Dimension(1, 41)
        );
        tabla.getTableHeader().setReorderingAllowed(false);
                DefaultTableCellRenderer encabezado
        = new DefaultTableCellRenderer();
        
        encabezado.setHorizontalAlignment(SwingConstants.CENTER);
        encabezado.setOpaque(true);
        encabezado.setBackground(AZUL);
        encabezado.setForeground(Color.WHITE);
        encabezado.setFont(
                new Font("Bahnschrift", Font.BOLD, 14)
        );
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setHeaderRenderer(encabezado);
        }

        DefaultTableCellRenderer centro =
                new DefaultTableCellRenderer();

        centro.setHorizontalAlignment(SwingConstants.CENTER);

        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centro);
        }

        return tabla;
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
        PrinterJob trabajo = PrinterJob.getPrinterJob();
        trabajo.setJobName("Balanza de comprobación - JM Contable");

        trabajo.setPrintable((graficos, formatoPagina, numeroPagina) -> {

            JTable tablaImprimir;
            String titulo;

            if (numeroPagina == 0) {
                tablaImprimir = tablaPrincipal;
                titulo = "Balanza de comprobación - Detalle de cuentas";

            } else if (numeroPagina == 1) {
                tablaImprimir = tablaGanancias;
                titulo = "Estado de ganancias y pérdidas";

            } else if (numeroPagina == 2) {
                tablaImprimir = tablaGeneral;
                titulo = "Balanza general";

            } else if (numeroPagina == 3) {
                tablaImprimir = tablaGastos;
                titulo = "Resumen de gastos";

            } else {
                return Printable.NO_SUCH_PAGE;
            }

            Printable reporteTabla = tablaImprimir.getPrintable(
                    JTable.PrintMode.FIT_WIDTH,
                    new MessageFormat("\n\nJM Contable\n" + titulo + "\n\n"),
                    new MessageFormat("Página {0}")
            );

            return reporteTabla.print(graficos, formatoPagina, 0);
        });

        if (trabajo.printDialog()) {
            trabajo.print();

            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona Microsoft Print to PDF. "
                    + "El archivo tendrá cuatro páginas.",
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

    private class IconoBalanza extends JComponent {

        public IconoBalanza() {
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

            g2.drawLine(60, 17, 60, 74);
            g2.drawLine(30, 31, 90, 31);
            g2.drawLine(32, 31, 20, 59);
            g2.drawLine(88, 31, 100, 59);
            g2.drawLine(42, 75, 78, 75);

            g2.drawOval(10, 57, 21, 15);
            g2.drawOval(89, 57, 21, 15);

            g2.setColor(AMARILLO);
            g2.fillOval(72, 58, 34, 34);

            g2.setColor(new Color(220, 170, 0));
            g2.setStroke(new BasicStroke(3));
            g2.drawOval(72, 58, 34, 34);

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
        jPanel2 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tablaGanancias = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jScrollPane5 = new javax.swing.JScrollPane();
        tablaGastos = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tablaPrincipal = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tablaGeneral = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        tablaGanancias.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Concepto", "Importe"
            }
        ));
        jScrollPane2.setViewportView(tablaGanancias);

        jLabel1.setText("Estado de ganancia y perdida");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(9, 9, 9)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 212, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap(18, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        tablaGastos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Concepto", "Importe"
            }
        ));
        jScrollPane5.setViewportView(tablaGastos);

        jLabel4.setText("Gastos");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(17, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(17, 17, 17))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(318, 318, 318)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(157, 157, 157)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(0, 17, Short.MAX_VALUE))
        );

        jLabel5.setText("Balanza de comprobación");

        tablaPrincipal.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Cuenta", "Descripción", "Débito", "Crédito", "Balance"
            }
        ));
        jScrollPane1.setViewportView(tablaPrincipal);

        jButton1.setText("Esportar pdf");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setText("Volver");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        tablaGeneral.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null},
                {null, null},
                {null, null},
                {null, null}
            },
            new String [] {
                "Sección", "Importe"
            }
        ));
        jScrollPane3.setViewportView(tablaGeneral);

        jLabel2.setText("Balanza general");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 271, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(17, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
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
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 922, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(14, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jButton2)
                        .addGap(24, 24, 24))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(310, 310, 310))))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel5)
                .addGap(36, 36, 36)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 134, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(49, 49, 49)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2))
                .addGap(14, 14, 14))
            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(89, 89, 89)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addContainerGap(65, Short.MAX_VALUE)))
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
 public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new BalanzaComprobacion().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JMenu MMantenimiento1;
    private javax.swing.JMenuItem MmUsuario1;
    private javax.swing.JMenuItem MnTransacciones1;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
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
    private javax.swing.JMenuItem jMenuItem9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTable tablaGanancias;
    private javax.swing.JTable tablaGastos;
    private javax.swing.JTable tablaGeneral;
    private javax.swing.JTable tablaPrincipal;
    // End of variables declaration//GEN-END:variables
}
