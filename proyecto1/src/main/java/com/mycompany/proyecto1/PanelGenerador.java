package com.mycompany.proyecto1;

import com.google.zxing.BarcodeFormat;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.SQLException;
import java.util.List;

/** Generador de codigos QR y de barras (texto libre o a partir de un producto registrado). */
public class PanelGenerador extends JPanel {

    private static final String[] TIPOS =
        {"QR", "EAN-13", "Code 128", "Code 39", "UPC-A", "EAN-8"};
    private static final BarcodeFormat[] FORMATOS = {
        BarcodeFormat.QR_CODE, BarcodeFormat.EAN_13, BarcodeFormat.CODE_128,
        BarcodeFormat.CODE_39, BarcodeFormat.UPC_A, BarcodeFormat.EAN_8};

    private final ProductoDAO dao;

    private final JComboBox<String> cmbTipo = new JComboBox<>(TIPOS);
    private final JTextField txtTexto = new JTextField(22);
    private final JButton btnGenerar = new JButton("Generar");
    private final JButton btnProducto = new JButton("Producto…");
    private final JButton btnGuardar = new JButton("Guardar PNG");
    private final JLabel lblVista = new JLabel("", SwingConstants.CENTER);
    private BufferedImage imagenActual;

    public PanelGenerador(ProductoDAO dao) {
        this.dao = dao;
        setLayout(new BorderLayout());

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(new JLabel("Tipo:"));
        barra.add(cmbTipo);
        barra.add(new JLabel("Texto o enlace:"));
        barra.add(txtTexto);
        barra.add(btnGenerar);
        barra.add(btnProducto);
        barra.add(btnGuardar);
        btnGuardar.setEnabled(false);
        btnProducto.setToolTipText("Genera la etiqueta de un producto ya registrado");

        add(barra, BorderLayout.NORTH);
        add(new JScrollPane(lblVista), BorderLayout.CENTER);

        btnGenerar.addActionListener(e -> generar());
        txtTexto.addActionListener(e -> generar());
        btnProducto.addActionListener(e -> elegirProducto());
        btnGuardar.addActionListener(e -> guardar());
    }

    private void generar() {
        String texto = txtTexto.getText().trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe un texto o enlace primero.");
            return;
        }

        int indice = cmbTipo.getSelectedIndex();
        BarcodeFormat formato = FORMATOS[indice];
        boolean esQR = formato == BarcodeFormat.QR_CODE;
        int ancho = esQR ? 320 : 400;
        int alto = esQR ? 320 : 150;

        try {
            mostrar(GeneradorCodigos.imagen(texto, formato, ancho, alto));
        } catch (IllegalArgumentException ex) {
            imagenActual = null;
            lblVista.setIcon(null);
            btnGuardar.setEnabled(false);
            JOptionPane.showMessageDialog(this,
                    ayuda(formato) + "\n(" + ex.getMessage() + ")");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo generar: " + ex.getMessage());
        }
    }

    private String ayuda(BarcodeFormat f) {
        if (f == BarcodeFormat.EAN_13) {
            return "EAN-13 necesita 12 dígitos (se calcula el último) o 13 con verificador correcto.";
        }
        if (f == BarcodeFormat.UPC_A) {
            return "UPC-A necesita 11 dígitos (se calcula el último) o 12 con verificador correcto.";
        }
        if (f == BarcodeFormat.EAN_8) {
            return "EAN-8 necesita 7 u 8 dígitos.";
        }
        return "Ese texto no es válido para este formato.";
    }

    private void elegirProducto() {
        List<Producto> lista;
        try {
            lista = dao.listar("");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo leer los productos: " + ex.getMessage());
            return;
        }
        if (lista.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aún no hay productos registrados.");
            return;
        }
        JComboBox<Producto> combo = new JComboBox<>(lista.toArray(new Producto[0]));
        int r = JOptionPane.showConfirmDialog(this, combo, "Elige un producto",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) return;

        Producto p = (Producto) combo.getSelectedItem();
        if (p == null) return;
        txtTexto.setText(p.getCodigo());
        BarcodeFormat f = GeneradorCodigos.formatoPara(p.getCodigo());
        for (int i = 0; i < FORMATOS.length; i++) {
            if (FORMATOS[i] == f) cmbTipo.setSelectedIndex(i);
        }
        try {
            mostrar(GeneradorCodigos.etiqueta(p));
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "El código de ese producto no es válido para código de barras.\n("
                    + ex.getMessage() + ")");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo generar: " + ex.getMessage());
        }
    }

    private void mostrar(BufferedImage img) {
        imagenActual = img;
        lblVista.setIcon(new ImageIcon(img));
        btnGuardar.setEnabled(true);
    }

    private void guardar() {
        if (imagenActual == null) return;
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("codigo.png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            File archivo = fc.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".png")) {
                archivo = new File(archivo.getParentFile(), archivo.getName() + ".png");
            }
            ImageIO.write(imagenActual, "PNG", archivo);
            JOptionPane.showMessageDialog(this, "Guardado en:\n" + archivo.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar: " + ex.getMessage());
        }
    }
}
