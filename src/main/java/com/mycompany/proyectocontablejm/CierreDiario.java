package com.mycompany.proyectocontablejm;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.basic.BasicButtonUI;

public class CierreDiario extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(CierreDiario.class.getName());

    private final Color AZUL = new Color(29, 67, 199);
    private final Color AZUL_OSCURO = new Color(14, 43, 104);
    private final Color AMARILLO = new Color(255, 210, 71);
    private final Color FONDO = new Color(243, 247, 255);
    private final Color BORDE = new Color(168, 196, 235);
    private final Font FUENTE = new Font("Bahnschrift", Font.PLAIN, 16);
    private final Font FUENTE_NEGRITA = new Font("Bahnschrift", Font.BOLD, 16);
    private String nivel;
    public CierreDiario() {
        initComponents();
        decorarPantalla();
        this.nivel = nivel;
        Fecha_Inicial.setDate(new java.util.Date());
        Fecha_Final.setDate(new java.util.Date());
        setLocationRelativeTo(null);
    }
    private void procesarCierre(LocalDate inicial, LocalDate fin) {
        File Cabecera = new File("./GuardadoDatos/CabeceraTransacciones.txt");
        File Detalle = new File("./GuardadoDatos/DetalleTransacciones.txt");
        File Catalogo = new File("./GuardadoDatos/CatologoCuentas.txt");
        DateTimeFormatter formato =
                DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(java.time.format.ResolverStyle.STRICT);
        
        ArrayList<String[]> cabeceras = new ArrayList<>();
        ArrayList<String[]> detalles = new ArrayList<>();
        
        LinkedHashMap<String, String[]> cuentas =new LinkedHashMap<>();
        
        int procesadas = 0;
        try {
            try (BufferedReader br = new BufferedReader(new FileReader(Catalogo))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    if (linea.trim().isEmpty()) continue;
                    String[] dato = linea.split(" - ", -1);
                    if (dato.length != 11) {throw new IOException("Formato incorrecto en el catálogo");
                    }
                    if (cuentas.putIfAbsent(dato[0].trim(), dato) != null) {
                        throw new IOException("Cuenta duplicada: " + dato[0]);
                    }
                }
            }

            HashSet<String> documentos = new HashSet<>();
            try (BufferedReader br = new BufferedReader(new FileReader(Cabecera))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    if (linea.trim().isEmpty()) continue;
                    String[] dato = linea.split(" - ", -1);
                    if (dato.length != 8) {
                        throw new IOException("Formato incorrecto en la cabecera");
                    }
                    if (!documentos.add(dato[0].trim())) {
                        throw new IOException("Documento duplicado: " + dato[0]);
                    }
                    cabeceras.add(dato);
                }
            }
            try (BufferedReader br = new BufferedReader(new FileReader(Detalle))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    if (linea.trim().isEmpty()) continue;
                    String[] dato = linea.split(" - ", -1);
                    if (dato.length != 6) {
                        throw new IOException("Formato incorrecto en el detalle");
                    }
                    detalles.add(dato);
                }
            }
            for (String[] cab : cabeceras) {
                String documento = cab[0].trim();
                LocalDate fecha = LocalDate.parse(cab[1].trim(), formato);
                String estado = cab[7].trim();
                if (estado.equalsIgnoreCase("true")) {
                    continue;
                }
                if (!estado.equalsIgnoreCase("false")) {
                    throw new IOException("Estado incorrecto: " + documento);
                }
                if (fecha.isBefore(inicial) || fecha.isAfter(fin)) {
                    continue;
                }
                BigDecimal totalDebito = BigDecimal.ZERO;
                BigDecimal totalCredito = BigDecimal.ZERO;
                ArrayList<String[]> movimientos =new ArrayList<>();
                for (String[] det : detalles) {
                    if (det[0].trim().equals(documento)) {
                        BigDecimal debito = new BigDecimal(det[3].trim());
                        BigDecimal credito = new BigDecimal(det[4].trim());
                        if (debito.signum() < 0 || credito.signum() < 0 || (debito.signum() > 0
                            && credito.signum() > 0) || (debito.signum() == 0 && credito.signum() == 0)) {
                            throw new IOException("Movimiento incorrecto: "+ documento);
                        }
                        totalDebito = totalDebito.add(debito);
                        totalCredito = totalCredito.add(credito);
                        movimientos.add(det);
                    }
                }
                if (movimientos.isEmpty()) {
                    throw new IOException("El documento " + documento + " no tiene movimientos");
                }
                if (totalDebito.compareTo(totalCredito) != 0) {
                    throw new IOException("El documento " + documento+ " no está cuadrado");
                }
                if (totalDebito.compareTo(new BigDecimal(cab[5].trim())) != 0) {
                    throw new IOException("El monto del documento "+ documento + " no coincide");
                }
                for (String[] det : movimientos) {
                    String numeroCuenta = det[2].trim();
                    BigDecimal debito = new BigDecimal(det[3].trim());
                    BigDecimal credito = new BigDecimal(det[4].trim());
                    String[] cuenta = cuentas.get(numeroCuenta);
                    if (cuenta == null) {
                        throw new IOException("No existe la cuenta "+ numeroCuenta);
                    }
                    if (!cuenta[2].trim().equalsIgnoreCase("Detalle")) {
                        throw new IOException("La cuenta " + numeroCuenta+ " no es de tipo Detalle");
                    }
                    actualizarCuenta(
                        cuentas,
                        numeroCuenta,
                        debito,
                        credito,
                        new HashSet<>()
                    );
                }
                cab[6] = LocalDate.now().format(formato);
                cab[7] = "true";
                procesadas++;
            }
            if (procesadas == 0) {
                JOptionPane.showMessageDialog(this,"No existen transacciones pendientes "+ "en el rango seleccionado");
                return;
            }
            guardarCierre(Catalogo, Cabecera,cuentas, cabeceras);
            JOptionPane.showMessageDialog(this,"Cierre diario realizado correctamente"+ "\nTransacciones procesadas: "+ procesadas);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,"Error realizando el cierre diario: "+ e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
        
}
    
    private void actualizarCuenta(
        LinkedHashMap<String, String[]> cuentas,
        String numeroCuenta,BigDecimal debito,
        BigDecimal credito,HashSet<String> visitadas) throws IOException {
        
        if (!visitadas.add(numeroCuenta)) {
            throw new IOException("Error en la jerarquía de la cuenta "+ numeroCuenta);
        }
        String[] dato = cuentas.get(numeroCuenta);
        if (dato == null) {
            throw new IOException("No existe la cuenta " + numeroCuenta);
        }
        BigDecimal DebitoAcumulado =new BigDecimal(dato[8].trim());
        BigDecimal CreditoAcumulado =new BigDecimal(dato[9].trim());
        DebitoAcumulado = DebitoAcumulado.add(debito);
        CreditoAcumulado = CreditoAcumulado.add(credito);
        BigDecimal Balance;
        if (esOrigenDeudor(dato[5].trim())) {
            Balance = DebitoAcumulado.subtract(CreditoAcumulado);
        } else {
            Balance = CreditoAcumulado.subtract(DebitoAcumulado);
        }
        dato[8] = DebitoAcumulado.setScale(2).toPlainString();
        dato[9] = CreditoAcumulado.setScale(2).toPlainString();
        dato[10] = Balance.setScale(2).toPlainString();
        String padre = dato[4].trim();
        
        if (!padre.isEmpty()&& !padre.equals("0")&& !padre.equalsIgnoreCase("null")
            && !padre.equalsIgnoreCase("Ninguna")&& !padre.equalsIgnoreCase("N/A")) {
            actualizarCuenta(
                cuentas,
                padre,
                debito,
                credito,
                visitadas
            );
        }
    }
    
    private boolean esOrigenDeudor(String grupo)throws IOException {
        grupo = grupo.trim().toUpperCase(java.util.Locale.ROOT);
        switch (grupo) {
            case "ACTIVO":
            case "COSTOS":
            case "GASTOS":
                return true;
            
            case "PASIVO":
            case "CAPITAL":
            case "INGRESOS":
                return false;
            default:
                throw new IOException("Grupo de cuenta desconocido: " + grupo);
        }
    }
    
    private void guardarCierre(
        File Catalogo,File Cabecera,
        LinkedHashMap<String, String[]> cuentas,
        ArrayList<String[]> cabeceras)
        throws IOException {
        java.nio.file.Path rutaCatalogo = Catalogo.toPath();
        java.nio.file.Path rutaCabecera = Cabecera.toPath();
        
        java.nio.file.Path respaldoCatalogo =java.nio.file.Files.createTempFile(rutaCatalogo.toAbsolutePath().getParent(),"CatalogoRespaldo-", ".bak");

        java.nio.file.Path respaldoCabecera =java.nio.file.Files.createTempFile(rutaCabecera.toAbsolutePath().getParent(),"CabeceraRespaldo-", ".bak");

        java.nio.file.Files.copy(rutaCatalogo,respaldoCatalogo,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        java.nio.file.Files.copy(rutaCabecera,respaldoCabecera,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        try {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(Catalogo))) {
                for (String[] dato : cuentas.values()) {
                    bw.write(String.join(" - ", dato));
                    bw.newLine();
                }
            }
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(Cabecera))) {
                for (String[] dato : cabeceras) {
                    bw.write(String.join(" - ", dato));
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            try {
                java.nio.file.Files.copy(respaldoCatalogo,rutaCatalogo,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException error) {
                e.addSuppressed(error);
            }
            try {
                java.nio.file.Files.copy(
                        respaldoCabecera,rutaCabecera,java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException error) {
                e.addSuppressed(error);
            }
            throw e;
        }
    }

    private void decorarPantalla() {
        setTitle("JM Contable | Cierre diario");
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);

        setJMenuBar(null);

        jPanel1.removeAll();
        jPanel1.setLayout(new BorderLayout());
        jPanel1.setBackground(FONDO);

        jPanel1.add(crearMenu(), BorderLayout.NORTH);
        jPanel1.add(crearContenido(), BorderLayout.CENTER);

        jPanel1.revalidate();
        jPanel1.repaint();
    }

    private JPanel crearMenu() {
        JPanel barraCompleta = new JPanel(new BorderLayout());
        barraCompleta.setBackground(AZUL);
        barraCompleta.setBorder(
                BorderFactory.createMatteBorder(0, 0, 6, 0, AMARILLO)
        );

        JMenuBar menuAzul = new JMenuBar();
        menuAzul.setBackground(AZUL);
        menuAzul.setOpaque(true);
        menuAzul.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));

        JMenu[] menus = {
            MMantenimiento, jMenu2, jMenu4, jMenu5
        };

        String[] nombres = {
            "⚙  Mantenimiento",
            "⇄  Movimiento",
            "▣  Procesos",
            "⌕  Consultas"
        };

        for (int i = 0; i < menus.length; i++) {
            JMenu menu = menus[i];

            menu.setText(nombres[i]);
            menu.setForeground(Color.WHITE);
            menu.setBackground(AZUL);
            menu.setOpaque(true);
            menu.setFont(new Font("Bahnschrift", Font.BOLD, 18));
            menu.setBorder(
                    BorderFactory.createEmptyBorder(20, 28, 20, 28)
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
                    opcion.setFont(FUENTE);
                    opcion.setBorder(
                            BorderFactory.createEmptyBorder(12, 20, 12, 35)
                    );
                }
            }

            menuAzul.add(menu);
        }

        barraCompleta.add(menuAzul, BorderLayout.WEST);

        return barraCompleta;
    }

    private JPanel crearContenido() {
        JPanel contenido = new JPanel();
        contenido.setBackground(FONDO);
        contenido.setBorder(
                BorderFactory.createEmptyBorder(34, 55, 42, 55)
        );
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));

        JLabel ruta = new JLabel("Procesos  /  Cierre diario");
        ruta.setFont(new Font("Bahnschrift", Font.BOLD, 15));
        ruta.setForeground(AZUL);
        ruta.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titulo = new JLabel("Cierre diario");
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 34));
        titulo.setForeground(AZUL_OSCURO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Consulta y procesa los movimientos de un período."
        );
        subtitulo.setFont(new Font("Bahnschrift", Font.PLAIN, 18));
        subtitulo.setForeground(new Color(88, 104, 134));
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        contenido.add(ruta);
        contenido.add(Box.createRigidArea(new Dimension(1, 10)));
        contenido.add(titulo);
        contenido.add(Box.createRigidArea(new Dimension(1, 5)));
        contenido.add(subtitulo);
        contenido.add(Box.createRigidArea(new Dimension(1, 32)));
        contenido.add(crearTarjetaCierre());
        contenido.add(Box.createVerticalGlue());

        return contenido;
    }

    private JPanel crearTarjetaCierre() {
        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(new RoundedBorder(BORDE, 18, 1));
        tarjeta.setAlignmentX(Component.LEFT_ALIGNMENT);
        tarjeta.setMaximumSize(new Dimension(2000, 330));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(18, 22, 18, 22);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;

        JLabel encabezado = new JLabel("Período del cierre");
        encabezado.setFont(new Font("Bahnschrift", Font.BOLD, 26));
        encabezado.setForeground(AZUL_OSCURO);

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 4;
        tarjeta.add(encabezado, c);

        JLabel linea = new JLabel();
        linea.setOpaque(true);
        linea.setBackground(AMARILLO);
        linea.setPreferredSize(new Dimension(75, 5));

        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 4;
        c.insets = new Insets(0, 22, 12, 22);
        tarjeta.add(linea, c);

        c.gridwidth = 1;
        c.gridy = 2;
        c.insets = new Insets(10, 22, 20, 22);

        c.gridx = 0;
        tarjeta.add(crearCampoFecha("Fecha inicial", Fecha_Inicial), c);

        c.gridx = 1;
        tarjeta.add(crearCampoFecha("Fecha final", Fecha_Final), c);

        decorarBotonPrincipal(CProcesar);
        CProcesar.setText("Procesar cierre");

        decorarBotonSecundario(CSalir, new Color(231, 87, 95));
        CSalir.setText("Salir");

        c.gridx = 2;
        c.weightx = 0.45;
        c.anchor = GridBagConstraints.SOUTH;
        tarjeta.add(CProcesar, c);

        c.gridx = 3;
        c.weightx = 0.25;
        tarjeta.add(CSalir, c);

        return tarjeta;
    }

    private JPanel crearCampoFecha(
            String texto,
            com.toedter.calendar.JDateChooser fecha
    ) {
        JPanel campo = new JPanel();
        campo.setBackground(Color.WHITE);
        campo.setLayout(new BoxLayout(campo, BoxLayout.Y_AXIS));

        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(FUENTE_NEGRITA);
        etiqueta.setForeground(AZUL_OSCURO);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);

        fecha.setFont(FUENTE);
        fecha.setPreferredSize(new Dimension(255, 42));
        fecha.setMaximumSize(new Dimension(300, 42));
        fecha.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComponent editor = fecha.getDateEditor().getUiComponent();
        editor.setFont(FUENTE);
        editor.setBackground(new Color(249, 252, 255));
        editor.setBorder(new RoundedBorder(BORDE, 10, 1));

        campo.add(etiqueta);
        campo.add(Box.createRigidArea(new Dimension(1, 8)));
        campo.add(fecha);

        return campo;
    }

    private void decorarBotonPrincipal(JButton boton) {
        boton.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        boton.setForeground(Color.WHITE);
        boton.setBackground(AZUL);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setUI(new ColorButtonUI(AZUL, AZUL_OSCURO));
        boton.setBorder(new RoundedBorder(AZUL, 10, 0));
        boton.setPreferredSize(new Dimension(185, 43));
    }

    private void decorarBotonSecundario(JButton boton, Color color) {
        boton.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        boton.setForeground(color);
        boton.setBackground(Color.WHITE);
        boton.setFocusPainted(false);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setUI(new ColorButtonUI(Color.WHITE, new Color(255, 245, 245)));
        boton.setBorder(new RoundedBorder(color, 10, 2));
        boton.setPreferredSize(new Dimension(115, 43));
    }

    private static class ColorButtonUI extends BasicButtonUI {

        private final Color normal;
        private final Color hover;

        ColorButtonUI(Color normal, Color hover) {
            this.normal = normal;
            this.hover = hover;
        }

        @Override
        public void update(Graphics g, JComponent componente) {
            JButton boton = (JButton) componente;
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(boton.getModel().isRollover() ? hover : normal);
            g2.fillRoundRect(
                    0, 0,
                    boton.getWidth(),
                    boton.getHeight(),
                    18, 18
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
        public void paintBorder(
                Component componente,
                Graphics g,
                int x, int y,
                int ancho, int alto
        ) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);

            for (int i = 0; i < grosor; i++) {
                g2.drawRoundRect(
                        x + i,
                        y + i,
                        ancho - 1 - (i * 2),
                        alto - 1 - (i * 2),
                        radio,
                        radio
                );
            }

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component componente) {
            return new Insets(8, 12, 8, 12);
        }

        @Override
        public Insets getBorderInsets(Component componente, Insets insets) {
            insets.set(8, 12, 8, 12);
            return insets;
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
        Fecha_Inicial = new com.toedter.calendar.JDateChooser();
        jLabel2 = new javax.swing.JLabel();
        Fecha_Final = new com.toedter.calendar.JDateChooser();
        CProcesar = new javax.swing.JButton();
        CSalir = new javax.swing.JButton();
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setText("Fecha inicial");

        jLabel2.setText("Fecha final");

        CProcesar.setText("Procesar");
        CProcesar.addActionListener(this::CProcesarActionPerformed);

        CSalir.setText("Salir");
        CSalir.addActionListener(this::CSalirActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(197, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(49, 49, 49)
                        .addComponent(Fecha_Inicial, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(49, 49, 49)
                        .addComponent(Fecha_Final, javax.swing.GroupLayout.PREFERRED_SIZE, 259, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(191, 191, 191))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(CProcesar, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(81, 81, 81)
                .addComponent(CSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(138, 138, 138)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(Fecha_Inicial, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addGap(98, 98, 98)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2)
                    .addComponent(Fecha_Final, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 88, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(CProcesar)
                    .addComponent(CSalir))
                .addGap(86, 86, 86))
        );

        MMantenimiento.setText("Mantenimiento");

        MmUsuario.setText("Usuario");
        MmUsuario.addActionListener(this::MmUsuarioActionPerformed);
        MMantenimiento.add(MmUsuario);

        jMenuItem2.setText("Catalogo de cuentas");
        jMenuItem2.addActionListener(this::jMenuItem2ActionPerformed);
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

    private void MmUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmUsuarioActionPerformed
        MantenimientoUsuario user = new MantenimientoUsuario(nivel);
        user.setVisible(true);
    }//GEN-LAST:event_MmUsuarioActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        CatalogoCuentas panel = new CatalogoCuentas();
        panel.setVisible(true);
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void CProcesarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CProcesarActionPerformed
        if (Fecha_Inicial.getDate() == null || Fecha_Final.getDate() == null) {
            JOptionPane.showMessageDialog(this,"Debe seleccionar ambas fechas");
            return;
        }
        LocalDate Inicial = Fecha_Inicial.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate Final = Fecha_Final.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        
        if (Final.isBefore(Inicial)) {JOptionPane.showMessageDialog(this,"La fecha final no puede ser menor que la inicial");
        return;
        }
        procesarCierre(Inicial, Final);
    }//GEN-LAST:event_CProcesarActionPerformed

    private void CSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_CSalirActionPerformed
        dispose();
    }//GEN-LAST:event_CSalirActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new CierreDiario().setVisible(true));
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton CProcesar;
    private javax.swing.JButton CSalir;
    private com.toedter.calendar.JDateChooser Fecha_Final;
    private com.toedter.calendar.JDateChooser Fecha_Inicial;
    private javax.swing.JMenu MMantenimiento;
    private javax.swing.JMenuItem MmUsuario;
    private javax.swing.JMenuItem MnTransacciones;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenu jMenu4;
    private javax.swing.JMenu jMenu5;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JMenuItem jMenuItem6;
    private javax.swing.JMenuItem jMenuItem7;
    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
