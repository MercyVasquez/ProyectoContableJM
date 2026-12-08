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
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Ptransaccion extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger =
            java.util.logging.Logger.getLogger(
                    Ptransaccion.class.getName()
            );
    private String documentoVerificado = "";
    private boolean documentoExiste = false;
    private boolean documentoActualizado = false;
    private final Color AZUL = new Color(29, 67, 199);
    private final Color AZUL_OSCURO = new Color(14, 43, 104);
    private final Color AMARILLO = new Color(255, 210, 71);
    private final Color FONDO = new Color(244, 248, 255);
    private final Color BORDE = new Color(157, 193, 238);
    private final Color CORAL = new Color(232, 92, 103);
    private JTable tablaMovimientos;
    private int filaSeleccionada = -1;

    public Ptransaccion() {
        initComponents();
        decorarPantalla();
        Monto_Transaccion.setText("0.00");
        Monto_Transaccion.setEditable(false);
        Fecha_Docu.setDate(new java.util.Date());
        //Fecha_Docu.setEnabled(false);
        Hora_Doc.setText(new SimpleDateFormat("HH:mm:ss")
            .format(new java.util.Date()));
        Hora_Doc.setEditable(false);
        Cuenta_Contable.setEditable(false);
        Valor_Debito.setEnabled(false);
        Valor_Credito.setEnabled(false);
        BtGuardar.setEnabled(false);
        BAgregar.setEnabled(false);
        BModifica.setEnabled(false);
        BElimina.setEnabled(false);
    }
    private boolean esCuentaDetalle(String numero) {
        File archivo = new File("./GuardadoDatos/CatologoCuentas.txt");
        try (BufferedReader brd = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = brd.readLine()) != null) {
                String[] dato = linea.split(" - ", -1);
                if (dato.length >= 3&& dato[0].trim().equals(numero)) {
                    return dato[2].trim().equalsIgnoreCase("Detalle");
                }
            }
        } catch (IOException e) {
            System.out.println("Error: " + e);
        }
        return false;
    }
    public void buscarCuenta() {
        String NoCuenta = N_Cuenta.getText().trim();
        File archivo = new File("./GuardadoDatos/CatologoCuentas.txt");
        boolean encontrado = false;
        Cuenta_Contable.setText("");
        Valor_Debito.setEnabled(false);
        Valor_Credito.setEnabled(false);
        if (NoCuenta.isEmpty()) {
            return;
        }
        try (BufferedReader brd = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = brd.readLine()) != null) {
                String[] dato = linea.split(" - ", -1);
                if (dato.length >= 3 && dato[0].trim().equals(NoCuenta)) {
                    Cuenta_Contable.setText(dato[1].trim());
                    if (dato[2].trim().equalsIgnoreCase("Detalle")) {
                        encontrado = true;
                    }
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Error: " + e);
        }
        Valor_Debito.setEnabled(encontrado && Valor_Credito.getText().trim().isEmpty());
        Valor_Credito.setEnabled(encontrado && Valor_Debito.getText().trim().isEmpty());
    }
    private void cargarDetalle(String Documento) {
        DefaultTableModel modelo = (DefaultTableModel) TablaTransacciones.getModel();
        modelo.setRowCount(0);
        File archivo = new File("./GuardadoDatos/DetalleTransacciones.txt");
        if (!archivo.exists()) {
            return;
        }
        try (BufferedReader brd = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = brd.readLine()) != null) {
                String[] dato = linea.split(" - ", -1);
                if (dato.length == 6 && dato[0].trim().equals(Documento)) {
                    modelo.addRow(new Object[]{
                        dato[0].trim(),
                        Integer.parseInt(dato[1].trim()),
                        dato[2].trim(),
                        new BigDecimal(dato[3].trim()),
                        new BigDecimal(dato[4].trim()),
                        dato[5].trim()
                    });
                }
            }
            calcularMonto();
        } catch (IOException | NumberFormatException e) {
            modelo.setRowCount(0);
            BtGuardar.setEnabled(false);
            BAgregar.setEnabled(false);
            JOptionPane.showMessageDialog(this,"Error cargando detalles: " + e.getMessage());
        }
    }

    private void buscarDocumento() {
        String numero = Nro_Docu.getText().trim();
        documentoExiste = false;
        documentoActualizado = false;
        documentoVerificado = "";
        
        DefaultTableModel modelo =(DefaultTableModel) TablaTransacciones.getModel();
        modelo.setRowCount(0);
        limpiarDetalle();
        
        Tipo_Docu.setSelectedIndex(0);
        Tipo_Docu.setEnabled(true);
        Descripción_Docu.setText("");
        Descripción_Docu.setEditable(true);
        Monto_Transaccion.setText("0.00");
        Fecha_Docu.setDate(new java.util.Date());
        Hora_Doc.setText(new SimpleDateFormat("HH:mm:ss").format(new java.util.Date()));
        
        BtGuardar.setEnabled(false);
        BAgregar.setEnabled(false);
        
        if (numero.isEmpty()) {
            return;
        }
        File archivo = new File("./GuardadoDatos/CabeceraTransacciones.txt");
        
        try (BufferedReader brd = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = brd.readLine()) != null) {
                String[] dato = linea.split(" - ", -1);
                if (dato[0].trim().equals(numero)) {
                    if (dato.length != 8) {
                    JOptionPane.showMessageDialog(this,"El documento tiene un formato incorrecto");
                    return;
                    }
                    documentoExiste = true;
                    documentoActualizado = Boolean.parseBoolean(dato[7].trim());
                    
                    if (documentoActualizado) {
                        JOptionPane.showMessageDialog(this,
                                "Transacción ha sido Actualizada","Error",JOptionPane.ERROR_MESSAGE);
                        Tipo_Docu.setEnabled(false);
                        Descripción_Docu.setEditable(false);
                        return;
                    }
                    Fecha_Docu.setDate(new SimpleDateFormat("dd/MM/yyyy").parse(dato[1].trim()));
                    
                    Tipo_Docu.setSelectedItem(dato[2].trim());
                    Descripción_Docu.setText(dato[3].trim());
                    Hora_Doc.setText(dato[4].trim());
                    Monto_Transaccion.setText(dato[5].trim());
                    documentoVerificado = numero;
                    BtGuardar.setEnabled(true);
                    BAgregar.setEnabled(true);
                    cargarDetalle(numero);
                    
                    return;
                }
            }
            documentoVerificado = numero;
            BtGuardar.setEnabled(true);
            BAgregar.setEnabled(true);
            Descripción_Docu.requestFocus();
        
        } catch (Exception e) {
            BtGuardar.setEnabled(false);
            BAgregar.setEnabled(false);
            
            JOptionPane.showMessageDialog(this,"Error buscando documento: " + e.getMessage());
        }
    }
    private void calcularMonto() {
        DefaultTableModel modelo = (DefaultTableModel) TablaTransacciones.getModel();

        double TotalDebito = 0;
        double TotalCredito = 0;
        for (int i = 0; i < modelo.getRowCount(); i++) {
            TotalDebito += Double.parseDouble(
                modelo.getValueAt(i, 3).toString());
            TotalCredito += Double.parseDouble(
                modelo.getValueAt(i, 4).toString());
        }
        Monto_Transaccion.setText(String.format(java.util.Locale.US, "%.2f",Math.max(TotalDebito, TotalCredito)));
    }
    private void limpiarDetalle() {
        N_Cuenta.setText("");
        Cuenta_Contable.setText("");
        Valor_Debito.setText("");
        Valor_Credito.setText("");
        Comentario.setText("");

        Valor_Debito.setEnabled(false);
        Valor_Credito.setEnabled(false);

        filaSeleccionada = -1;
        TablaTransacciones.clearSelection();
        BModifica.setEnabled(false);
        BElimina.setEnabled(false);
        N_Cuenta.requestFocus();
    }
    private boolean validarDocumento() {
        if (!Nro_Docu.getText().trim().equals(documentoVerificado)) {
            JOptionPane.showMessageDialog(this,"Debe verificar el número de documento primero");
            Nro_Docu.requestFocus();
            return false;
        }
        if (Nro_Docu.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,"Debe digitar el número de documento");
            Nro_Docu.requestFocus();
            return false;
        }
        if (Tipo_Docu.getSelectedItem() == null) {
        JOptionPane.showMessageDialog(this,"Debe seleccionar el tipo de documento");
        return false;
        }
        if (Descripción_Docu.getText().trim().isEmpty()) {
        JOptionPane.showMessageDialog(this,"Debe digitar una descripción");
        Descripción_Docu.requestFocus();
        return false;
        }
        if (Fecha_Docu.getDate() == null) {
        JOptionPane.showMessageDialog(this,"La fecha es obligatoria");
        return false;
        }
        if (documentoActualizado) {
        JOptionPane.showMessageDialog(this,"Transacción ha sido Actualizada");
        return false;
        }
        return true;
    }
    private boolean validarTotales() {
        DefaultTableModel modelo = (DefaultTableModel) TablaTransacciones.getModel();
        BigDecimal TotalDebito = BigDecimal.ZERO;
        BigDecimal TotalCredito = BigDecimal.ZERO;
        if (modelo.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this,"Debe agregar movimientos a la transacción");
            return false;
        }
        for (int i = 0; i < modelo.getRowCount(); i++) {
            String cuenta = modelo.getValueAt(i, 2).toString();
            if (!esCuentaDetalle(cuenta)) {
                JOptionPane.showMessageDialog(this,"La cuenta " + cuenta + " no es válida o no es de tipo Detalle");
                return false;
            }
            BigDecimal Debito = new BigDecimal(modelo.getValueAt(i, 3).toString());
            BigDecimal Credito = new BigDecimal(modelo.getValueAt(i, 4).toString());
            TotalDebito = TotalDebito.add(Debito);
            TotalCredito = TotalCredito.add(Credito);
        }
        if (TotalDebito.compareTo(TotalCredito) != 0) {
            JOptionPane.showMessageDialog(this,"La suma de los débitos y créditos no cuadra."
                    + "\nTotal débito: " + TotalDebito
                    + "\nTotal crédito: " + TotalCredito,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (TotalDebito.signum() <= 0) {JOptionPane.showMessageDialog(this,"El monto debe ser mayor que cero");
        return false;
        }
        Monto_Transaccion.setText(TotalDebito.toPlainString());
        return true;
    }
    private void limpiarTransaccion() {
        Nro_Docu.setText("");
        Tipo_Docu.setSelectedIndex(0);
        Tipo_Docu.setEnabled(true);
        Descripción_Docu.setText("");
        Descripción_Docu.setEditable(true);
        Fecha_Docu.setDate(new java.util.Date());
        Hora_Doc.setText(new SimpleDateFormat("HH:mm:ss").format(new java.util.Date()));
        Monto_Transaccion.setText("0.00");
        DefaultTableModel modelo =(DefaultTableModel) TablaTransacciones.getModel();
        modelo.setRowCount(0);
        limpiarDetalle();
        documentoExiste = false;
        documentoActualizado = false;
        BtGuardar.setEnabled(false);
        Nro_Docu.requestFocus();
        BAgregar.setEnabled(false);
        documentoVerificado = "";
    }
    private void guardarTransaccion(){
        String Documento = Nro_Docu.getText().trim();
        String Fecha = new SimpleDateFormat("dd/MM/yyyy").format(Fecha_Docu.getDate());
        String Tipo = Tipo_Docu.getSelectedItem().toString();
        String Descripcion = Descripción_Docu.getText().trim();
        String Hora = Hora_Doc.getText().trim();
        String Monto = Monto_Transaccion.getText().trim();
        
        File Cabecera = new File("./GuardadoDatos/CabeceraTransacciones.txt");
        File Detalle = new File("./GuardadoDatos/DetalleTransacciones.txt");
        DefaultTableModel modelo =(DefaultTableModel) TablaTransacciones.getModel();
        
        ArrayList<String> DatosCabecera = new ArrayList<>();
        ArrayList<String> DatosDetalle = new ArrayList<>();
        try {
            if (Documento.contains(" - ")|| Descripcion.contains(" - ")) {
                JOptionPane.showMessageDialog(this,"No puede utilizar el separador ' - '");
                return;
            }
            if (Cabecera.exists()) {
                try (BufferedReader brd = new BufferedReader(new FileReader(Cabecera))) {
                    String linea;
                    while ((linea = brd.readLine()) != null) {
                        String[] dato = linea.split(" - ", -1);
                        if (dato[0].trim().equals(Documento)) {
                            if (dato.length != 8) {
                                JOptionPane.showMessageDialog(this,"El documento tiene un formato incorrecto");
                                return;
                            }
                            if (Boolean.parseBoolean(dato[7].trim())) {
                                JOptionPane.showMessageDialog(this,"Transacción ha sido Actualizada");
                                return;
                            }
                        } else {
                            DatosCabecera.add(linea);
                        }
                    }
                }
            }
        DatosCabecera.add(
                Documento + " - "
                + Fecha + " - "
                + Tipo + " - "
                + Descripcion + " - "
                + Hora + " - "
                + Monto + " - "
                + "" + " - "
                + "false"
        );

        if (Detalle.exists()) {
            try (BufferedReader brd = new BufferedReader(new FileReader(Detalle))) {
                String linea;
                while ((linea = brd.readLine()) != null) {
                    String[] dato = linea.split(" - ", -1);
                    if (!dato[0].trim().equals(Documento)) {
                        DatosDetalle.add(linea);
                    }
                }
            }
        }
        for (int i = 0; i < modelo.getRowCount(); i++) {

            String NroDoc = modelo.getValueAt(i, 0).toString();
            String Secuencia = modelo.getValueAt(i, 1).toString();
            String Cuenta = modelo.getValueAt(i, 2).toString();
            String Debito = modelo.getValueAt(i, 3).toString();
            String Credito = modelo.getValueAt(i, 4).toString();
            String Coment = modelo.getValueAt(i, 5).toString();

            if (!NroDoc.equals(Documento)) {

                JOptionPane.showMessageDialog(this,
                        "Existen movimientos de otro documento");
                return;
            }

            if (Coment.contains(" - ")) {

                JOptionPane.showMessageDialog(this,
                        "El comentario contiene un separador no permitido");
                return;
            }

            DatosDetalle.add(
                    NroDoc + " - "
                    + Secuencia + " - "
                    + Cuenta + " - "
                    + Debito + " - "
                    + Credito + " - "
                    + Coment
            );
        }

        try (BufferedWriter bw =new BufferedWriter(new FileWriter(Cabecera))) {
            for (String linea : DatosCabecera) {
                bw.write(linea);
                bw.newLine();
            }
        }

        try (BufferedWriter bw =
                new BufferedWriter(new FileWriter(Detalle))) {

            for (String linea : DatosDetalle) {

                bw.write(linea);
                bw.newLine();
            }
        }
        JOptionPane.showMessageDialog(this,"Transacción guardada correctamente");

        limpiarTransaccion();

    } catch (IOException e) {

        JOptionPane.showMessageDialog(this,
                "Error al guardar: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

    private void decorarPantalla() {
        setTitle("JM Contable | Registro de transacciones");
        setMinimumSize(new Dimension(1100, 800));
        setSize(1200, 850);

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

        estiloCampo(Nro_Docu);
        estiloCampo(Descripción_Docu);
        estiloCampo(Hora_Doc);
        estiloCampo(Monto_Transaccion);
        estiloFecha(Fecha_Docu);
        estiloCombo(Tipo_Docu);

        GridBagConstraints c = crearRestricciones();

        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 4;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 14, 0);
        jPanel2.add(jLabel2, c);

        agregarCelda(jPanel2, jLabel9, Nro_Docu, 0, 1, 1);
        agregarCelda(jPanel2, jLabel12, Tipo_Docu, 1, 1, 1);
        agregarCelda(jPanel2, jLabel13, Fecha_Docu, 2, 1, 1);
        agregarCelda(jPanel2, jLabel14, Hora_Doc, 3, 1, 1);

        agregarCelda(jPanel2, jLabel11, Descripción_Docu, 0, 2, 3);
        agregarCelda(jPanel2, jLabel15, Monto_Transaccion, 3, 2, 1);

        return jPanel2;
    }

   private JPanel crearTarjetaDetalle() {
    jPanel3.removeAll();
    jPanel3.setBackground(Color.WHITE);
    jPanel3.setAlignmentX(Component.LEFT_ALIGNMENT);
    jPanel3.setMaximumSize(new Dimension(2000, 480));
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

    estiloCampo(N_Cuenta);
    estiloCampo(Cuenta_Contable);
    estiloCampo(Valor_Debito);
    estiloCampo(Valor_Credito);
    estiloCampo(Comentario);

    BAgregar.setText("+ Agregar línea");
    BModifica.setText("/ Modifica linea");
    BElimina.setText("- Elimina linea");
    decorarBotonBorde(BAgregar, AZUL_OSCURO);
    decorarBotonBorde(BModifica, AZUL);
    decorarBotonBorde(BElimina, CORAL);

    GridBagConstraints c = crearRestricciones();

    c.gridx = 0;
    c.gridy = 0;
    c.gridwidth = 6;
    c.weightx = 1;
    c.insets = new Insets(0, 0, 14, 0);
    jPanel3.add(jLabel3, c);

    agregarCelda(jPanel3, jLabel5, N_Cuenta, 0, 1, 1);
    agregarCelda(jPanel3, jLabel6, Cuenta_Contable, 1, 1, 1);
    agregarCelda(jPanel3, jLabel4, Valor_Debito, 2, 1, 1);
    agregarCelda(jPanel3, jLabel7, Valor_Credito, 3, 1, 1);
    agregarCelda(jPanel3, jLabel8, Comentario, 4, 1, 1);
    
    JPanel botonesDetalle = new JPanel();
    botonesDetalle.setBackground(Color.WHITE);
    botonesDetalle.setLayout(
        new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0)
    );
    botonesDetalle.add(BAgregar);
    botonesDetalle.add(BModifica);
    botonesDetalle.add(BElimina);
    c.gridx = 0;
    c.gridy = 4;
    c.gridwidth = 6;
    c.weightx = 1;
    c.insets = new Insets(8, 0, 0, 0);
    c.fill = GridBagConstraints.HORIZONTAL;

    jPanel3.add(botonesDetalle, c);

    JLabel tituloTabla = new JLabel("Movimientos agregados");
    tituloTabla.setFont(new Font("Bahnschrift", Font.BOLD, 17));
    tituloTabla.setForeground(AZUL_OSCURO);

    c.gridx = 0;
    c.gridy = 5;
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

    TablaTransacciones.setModel(modelo);
    tablaMovimientos = TablaTransacciones;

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
    DefaultTableCellRenderer encabezado =
        new DefaultTableCellRenderer();
    encabezado.setBackground(AZUL_OSCURO);
    encabezado.setForeground(Color.WHITE);
    encabezado.setFont(new Font("Bahnschrift", Font.BOLD, 13));
    encabezado.setHorizontalAlignment(SwingConstants.CENTER);
    encabezado.setOpaque(true);
    tablaMovimientos.getTableHeader().setDefaultRenderer(encabezado);
    tablaMovimientos.getTableHeader().setPreferredSize(
        new Dimension(0, 32)
    );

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
    scrollTabla.setPreferredSize(new Dimension(1, 155));
    scrollTabla.setMinimumSize(new Dimension(1, 110));
    scrollTabla.setBorder(
            BorderFactory.createLineBorder(
                    new Color(210, 220, 240)
            )
    );

    c.gridx = 0;
    c.gridy = 6;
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

        BLimpia.setText("Limpiar");
        decorarBotonBorde(BLimpia, AZUL);

        BtVolver.setText("Volver");
        decorarBotonBorde(BtVolver, CORAL);

        JPanel botones = new JPanel();
        botones.setBackground(FONDO);
        botones.add(BtGuardar);
        botones.add(Box.createRigidArea(new Dimension(8, 1)));
        botones.add(BLimpia);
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
        BLimpia = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        N_Cuenta = new javax.swing.JTextField();
        Cuenta_Contable = new javax.swing.JTextField();
        Valor_Credito = new javax.swing.JTextField();
        Valor_Debito = new javax.swing.JTextField();
        Comentario = new javax.swing.JTextField();
        BAgregar = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        TablaTransacciones = new javax.swing.JTable();
        BElimina = new javax.swing.JButton();
        BModifica = new javax.swing.JButton();
        BtVolver = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        Fecha_Docu = new com.toedter.calendar.JDateChooser();
        jLabel9 = new javax.swing.JLabel();
        Nro_Docu = new javax.swing.JTextField();
        Descripción_Docu = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        Tipo_Docu = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        Hora_Doc = new javax.swing.JTextField();
        Monto_Transaccion = new javax.swing.JTextField();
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

        BLimpia.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        BLimpia.setText("Limpiar");
        BLimpia.addActionListener(this::BLimpiaActionPerformed);

        jLabel3.setText("Detalle de la transaccion");

        N_Cuenta.addActionListener(this::N_CuentaActionPerformed);
        N_Cuenta.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                N_CuentaKeyReleased(evt);
            }
        });

        Cuenta_Contable.addActionListener(this::Cuenta_ContableActionPerformed);

        Valor_Credito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                Valor_CreditoKeyReleased(evt);
            }
        });

        Valor_Debito.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                Valor_DebitoKeyReleased(evt);
            }
        });

        Comentario.addActionListener(this::ComentarioActionPerformed);

        BAgregar.setText("+Agregar");
        BAgregar.addActionListener(this::BAgregarActionPerformed);

        jLabel4.setText("Debito");

        jLabel5.setText("N. Cuenta");

        jLabel6.setText("Cuenta contable");

        jLabel7.setText("Credito");

        jLabel8.setText("Comentario");

        TablaTransacciones.setModel(new javax.swing.table.DefaultTableModel(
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
        TablaTransacciones.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                TablaTransaccionesMouseClicked(evt);
            }
        });
        jScrollPane2.setViewportView(TablaTransacciones);

        BElimina.setText("- Elimina");
        BElimina.addActionListener(this::BEliminaActionPerformed);

        BModifica.setText("/ Modifica");
        BModifica.addActionListener(this::BModificaActionPerformed);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane2)
                .addContainerGap())
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 203, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(N_Cuenta, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                                .addComponent(Cuenta_Contable, javax.swing.GroupLayout.PREFERRED_SIZE, 188, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(Valor_Debito, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(Valor_Credito, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(Comentario, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(BModifica)
                    .addComponent(BElimina)
                    .addComponent(BAgregar))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jLabel3))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(BAgregar)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel5)
                                .addComponent(jLabel6)
                                .addComponent(jLabel7)
                                .addComponent(jLabel8)))
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(BModifica)
                        .addGap(7, 7, 7)))
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Comentario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Valor_Credito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Valor_Debito, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Cuenta_Contable, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(N_Cuenta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(BElimina))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 181, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 1, Short.MAX_VALUE))
        );

        BtVolver.setFont(new java.awt.Font("Bahnschrift", 1, 14)); // NOI18N
        BtVolver.setText("Volver");
        BtVolver.addActionListener(this::BtVolverActionPerformed);

        jLabel1.setText("Registro de transacciones");

        jLabel2.setText("Datos del documento");

        jLabel9.setText("N. Documento");

        Nro_Docu.addActionListener(this::Nro_DocuActionPerformed);

        jLabel11.setText("Descripcion");

        Tipo_Docu.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Factura", "Ajuste", "Documento interno" }));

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
                                    .addComponent(Nro_Docu, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(37, 37, 37)
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(Tipo_Docu, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(41, 41, 41)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(Fecha_Docu, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel13, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGap(82, 82, 82)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, 135, Short.MAX_VALUE)
                                .addComponent(Hora_Doc)))
                        .addGroup(jPanel2Layout.createSequentialGroup()
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                    .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(525, 525, 525))
                                .addGroup(jPanel2Layout.createSequentialGroup()
                                    .addComponent(Descripción_Docu, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(305, 305, 305)))
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(Monto_Transaccion)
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
                                .addComponent(Nro_Docu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(Tipo_Docu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(Fecha_Docu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel14)
                        .addGap(14, 14, 14)
                        .addComponent(Hora_Doc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel15))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(Descripción_Docu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(Monto_Transaccion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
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
        jMenuItem3.addActionListener(this::jMenuItem3ActionPerformed);
        MMantenimiento1.add(jMenuItem3);

        jMenuBar2.add(MMantenimiento1);

        jMenu3.setText("Movimiento");

        MnTransacciones1.setText("Transacciones");
        MnTransacciones1.addActionListener(this::MnTransacciones1ActionPerformed);
        jMenu3.add(MnTransacciones1);

        jMenuBar2.add(jMenu3);

        jMenu6.setText("Procesos");

        jMenuItem8.setText("Cierre diario");
        jMenuItem8.addActionListener(this::jMenuItem8ActionPerformed);
        jMenu6.add(jMenuItem8);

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
                                .addComponent(BLimpia, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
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
                    .addComponent(BLimpia)
                    .addComponent(BtVolver))
                .addGap(13, 13, 13))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void BtGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtGuardarActionPerformed

        if (!validarDocumento()) return;
        if (!validarTotales()) return;
        guardarTransaccion();        
    }//GEN-LAST:event_BtGuardarActionPerformed

    private void BLimpiaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BLimpiaActionPerformed

        limpiarTransaccion();
    }//GEN-LAST:event_BLimpiaActionPerformed

    private void N_CuentaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_N_CuentaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_N_CuentaActionPerformed

    private void Cuenta_ContableActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Cuenta_ContableActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_Cuenta_ContableActionPerformed

    private void ComentarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_ComentarioActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_ComentarioActionPerformed

    private void BAgregarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BAgregarActionPerformed
       DefaultTableModel modelo =
        (DefaultTableModel) TablaTransacciones.getModel();
       String Documento = Nro_Docu.getText().trim();
       String Cuenta = N_Cuenta.getText().trim();
       String Coment = Comentario.getText().trim();

       double ValorDebito = 0;
       double ValorCredito = 0;
       if (Documento.isEmpty() || !BtGuardar.isEnabled() || documentoActualizado) {
           JOptionPane.showMessageDialog(this,"Debe verificar el documento primero");
           return;
       }
       if (!esCuentaDetalle(Cuenta)) {    
           JOptionPane.showMessageDialog(this, "Debe digitar una cuenta contable válida");
           return;
       }

       try {
           if (!Valor_Debito.getText().trim().isEmpty()) {
               ValorDebito = Double.parseDouble(Valor_Debito.getText().trim());
           }

           if (!Valor_Credito.getText().trim().isEmpty()) {
               ValorCredito = Double.parseDouble(Valor_Credito.getText().trim());
           }
           if (!Double.isFinite(ValorDebito) || !Double.isFinite(ValorCredito)) {
               JOptionPane.showMessageDialog(this,"Debe introducir un monto válido");
               return;
           }
           if (ValorDebito < 0 || ValorCredito < 0) {
               JOptionPane.showMessageDialog(this,"No se permiten valores negativos");
               return;
           }
           if (ValorDebito == 0 && ValorCredito == 0) {
               JOptionPane.showMessageDialog(this,"Debe introducir un débito o crédito");
               return;
           }
           if (ValorDebito > 0 && ValorCredito > 0) {
               JOptionPane.showMessageDialog(this,"No puede introducir débito y crédito a la vez");
               return;
           }
           int Secuencia = modelo.getRowCount() + 1;
           modelo.addRow(new Object[]{Documento,Secuencia,Cuenta,ValorDebito,ValorCredito,Coment});

           calcularMonto();
           limpiarDetalle();
       } catch (NumberFormatException e) {
           JOptionPane.showMessageDialog(this,"Debe introducir un monto numérico");
       }
    }//GEN-LAST:event_BAgregarActionPerformed

    private void BtVolverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtVolverActionPerformed
        this.dispose();
    }//GEN-LAST:event_BtVolverActionPerformed

    private void MmUsuario1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MmUsuario1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_MmUsuario1ActionPerformed

    private void N_CuentaKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_N_CuentaKeyReleased
       buscarCuenta();
    }//GEN-LAST:event_N_CuentaKeyReleased

    private void Nro_DocuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_Nro_DocuActionPerformed
       buscarDocumento();
    }//GEN-LAST:event_Nro_DocuActionPerformed

    private void Valor_DebitoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Valor_DebitoKeyReleased
        Valor_Credito.setEnabled(Valor_Debito.getText().trim().isEmpty());
    }//GEN-LAST:event_Valor_DebitoKeyReleased

    private void Valor_CreditoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_Valor_CreditoKeyReleased
       Valor_Debito.setEnabled(Valor_Credito.getText().trim().isEmpty());
    }//GEN-LAST:event_Valor_CreditoKeyReleased

    private void jMenuItem8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem8ActionPerformed
        CierreDiario cierre = new CierreDiario();
        cierre.setVisible(true);
    }//GEN-LAST:event_jMenuItem8ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
                CatalogoCuentas panel = new CatalogoCuentas();
        panel.setVisible(true);
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void MnTransacciones1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_MnTransacciones1ActionPerformed
        Ptransaccion trans = new Ptransaccion();
        trans.setVisible(true);
    }//GEN-LAST:event_MnTransacciones1ActionPerformed

    private void BEliminaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BEliminaActionPerformed
        if (!validarDocumento() || !BtGuardar.isEnabled()) {
            return;
        }
        DefaultTableModel modelo =(DefaultTableModel) TablaTransacciones.getModel();

        if (filaSeleccionada < 0 || filaSeleccionada >= modelo.getRowCount()) {
            JOptionPane.showMessageDialog(this,"Debe seleccionar un movimiento");
            return;
        }
    
        int respuesta = JOptionPane.showConfirmDialog(this,
            "¿Desea eliminar el movimiento seleccionado?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION);

    
        if (respuesta == JOptionPane.YES_OPTION) {
            modelo.removeRow(filaSeleccionada);
            for (int i = 0; i < modelo.getRowCount(); i++) {
                modelo.setValueAt(i + 1, i, 1);
            }
        
            calcularMonto();
            limpiarDetalle();
            JOptionPane.showMessageDialog(this,"Movimiento eliminado correctamente");
    
        }
    }//GEN-LAST:event_BEliminaActionPerformed

    private void BModificaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BModificaActionPerformed
        if (!validarDocumento() || !BtGuardar.isEnabled()) {
            return;
        }
        DefaultTableModel modelo = (DefaultTableModel) TablaTransacciones.getModel();
        if (filaSeleccionada < 0 || filaSeleccionada >= modelo.getRowCount()) {
            JOptionPane.showMessageDialog(this,"Debe seleccionar un movimiento");
            return;
        }
        String Cuenta = N_Cuenta.getText().trim();
        String Coment = Comentario.getText().trim();
        if (!esCuentaDetalle(Cuenta)) {
            JOptionPane.showMessageDialog(this,"Debe digitar una cuenta contable válida");
            return;
        }
        if (Coment.contains(" - ")) {
            JOptionPane.showMessageDialog(this,"El comentario contiene un separador no permitido");
            return;
        }
        try {
            BigDecimal Debito = BigDecimal.ZERO;
            BigDecimal Credito = BigDecimal.ZERO;
            
            if (!Valor_Debito.getText().trim().isEmpty()) {
                Debito = new BigDecimal(Valor_Debito.getText().trim()).setScale(2);
            }
            if (!Valor_Credito.getText().trim().isEmpty()) {
                Credito = new BigDecimal(Valor_Credito.getText().trim()).setScale(2);
            }
            if (Debito.signum() < 0 || Credito.signum() < 0) {
                JOptionPane.showMessageDialog(this, "No se permiten valores negativos");
                return;
            }
            if (Debito.signum() == 0 && Credito.signum() == 0) {
                JOptionPane.showMessageDialog(this,"Debe introducir un débito o crédito");
                return;
            }
            if (Debito.signum() > 0 && Credito.signum() > 0) {
                JOptionPane.showMessageDialog(this,"No puede introducir débito y crédito a la vez");
                return;
            }

            modelo.setValueAt(Cuenta, filaSeleccionada, 2);
            modelo.setValueAt(Debito, filaSeleccionada, 3);
            modelo.setValueAt(Credito, filaSeleccionada, 4);
            modelo.setValueAt(Coment, filaSeleccionada, 5);

            calcularMonto();
            limpiarDetalle();

            JOptionPane.showMessageDialog(this,"Movimiento modificado correctamente");

        } catch (NumberFormatException | ArithmeticException e) {
            JOptionPane.showMessageDialog(this,"Debe introducir un monto válido con máximo dos decimales");
        }
    }//GEN-LAST:event_BModificaActionPerformed

    private void TablaTransaccionesMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_TablaTransaccionesMouseClicked
        if (!BtGuardar.isEnabled() || documentoActualizado) {
            return;
        }

        if (!Nro_Docu.getText().trim().equals(documentoVerificado)) {
            return;
        }
        filaSeleccionada = TablaTransacciones.getSelectedRow();

        if (filaSeleccionada == -1) {
            return;
        }
        filaSeleccionada = TablaTransacciones.convertRowIndexToModel(
                filaSeleccionada);

        DefaultTableModel modelo = (DefaultTableModel) TablaTransacciones.getModel();
        N_Cuenta.setText(
        modelo.getValueAt(filaSeleccionada, 2).toString());
        
        Valor_Debito.setText("");
        Valor_Credito.setText("");
        
        BigDecimal debito = new BigDecimal(modelo.getValueAt(filaSeleccionada, 3).toString());
        BigDecimal credito = new BigDecimal(modelo.getValueAt(filaSeleccionada, 4).toString());if (debito.signum() > 0) {
            Valor_Debito.setText(debito.toPlainString());
        }
        if (credito.signum() > 0) {
            Valor_Credito.setText(credito.toPlainString());
        }
        Comentario.setText(modelo.getValueAt(filaSeleccionada, 5).toString());
        buscarCuenta();
        BModifica.setEnabled(true);
        BElimina.setEnabled(true);
    }//GEN-LAST:event_TablaTransaccionesMouseClicked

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
    private javax.swing.JButton BAgregar;
    private javax.swing.JButton BElimina;
    private javax.swing.JButton BLimpia;
    private javax.swing.JButton BModifica;
    private javax.swing.JButton BtGuardar;
    private javax.swing.JButton BtVolver;
    private javax.swing.JTextField Comentario;
    private javax.swing.JTextField Cuenta_Contable;
    private javax.swing.JTextField Descripción_Docu;
    private com.toedter.calendar.JDateChooser Fecha_Docu;
    private javax.swing.JTextField Hora_Doc;
    private javax.swing.JMenu MMantenimiento1;
    private javax.swing.JMenuItem MmUsuario1;
    private javax.swing.JMenuItem MnTransacciones1;
    private javax.swing.JTextField Monto_Transaccion;
    private javax.swing.JTextField N_Cuenta;
    private javax.swing.JTextField Nro_Docu;
    private javax.swing.JTable TablaTransacciones;
    private javax.swing.JComboBox<String> Tipo_Docu;
    private javax.swing.JTextField Valor_Credito;
    private javax.swing.JTextField Valor_Debito;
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
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable jTable1;
    // End of variables declaration//GEN-END:variables
}
