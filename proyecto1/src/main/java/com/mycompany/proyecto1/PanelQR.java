package com.mycompany.proyecto1;

import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.github.sarxos.webcam.WebcamResolution;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.LuminanceSource;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class PanelQR extends JPanel {

    private Webcam webcam;
    private WebcamPanel panelCamara;
    private volatile boolean escaneando = false;

    private final JButton btnIniciar = new JButton("Iniciar camara");
    private final JButton btnDetener = new JButton("Detener");
    private final JTextArea txtResultado = new JTextArea(3, 30);

    public PanelQR() {
        setLayout(new BorderLayout());

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(btnIniciar);
        barra.add(btnDetener);
        btnDetener.setEnabled(false);

        txtResultado.setEditable(false);
        txtResultado.setLineWrap(true);
        txtResultado.setWrapStyleWord(true);
        txtResultado.setText("Aqui aparecera el contenido del QR...");

        add(barra, BorderLayout.NORTH);
        add(new JScrollPane(txtResultado), BorderLayout.SOUTH);

        btnIniciar.addActionListener(e -> iniciar());
        btnDetener.addActionListener(e -> detener());
    }

    public void iniciar() {
        if (escaneando) return;
        try {
            if (webcam == null) {
                webcam = Webcam.getDefault();
                if (webcam == null) {
                    JOptionPane.showMessageDialog(this, "No se encontro ninguna camara.");
                    return;
                }
                webcam.setViewSize(WebcamResolution.VGA.getSize());
            }
            if (panelCamara == null) {
                panelCamara = new WebcamPanel(webcam, false);
                panelCamara.setMirrored(true);
                add(panelCamara, BorderLayout.CENTER);
            }
            panelCamara.start();
            revalidate();
            repaint();

            escaneando = true;
            btnIniciar.setEnabled(false);
            btnDetener.setEnabled(true);
            txtResultado.setText("Escaneando...");

            Thread hilo = new Thread(this::escanear, "escaner-qr");
            hilo.setDaemon(true);
            hilo.start();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error con la camara: " + ex.getMessage());
        }
    }

    public void detener() {
        escaneando = false;
        if (panelCamara != null) panelCamara.stop();
        if (webcam != null && webcam.isOpen()) webcam.close();
        btnIniciar.setEnabled(true);
        btnDetener.setEnabled(false);
    }

    private void escanear() {
        QRCodeReader lector = new QRCodeReader();
        String ultimo = "";
        while (escaneando) {
            try {
                if (webcam != null && webcam.isOpen()) {
                    BufferedImage img = webcam.getImage();
                    if (img != null) {
                        LuminanceSource fuente = new BufferedImageLuminanceSource(img);
                        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(fuente));
                        try {
                            Result resultado = lector.decode(bitmap);
                            String texto = resultado.getText();
                            if (!texto.equals(ultimo)) {
                                ultimo = texto;
                                SwingUtilities.invokeLater(() -> txtResultado.setText(texto));
                            }
                        } catch (NotFoundException nf) {
                            // no hay QR en este cuadro, seguimos
                        } catch (Exception otro) {
                            // QR ilegible, seguimos
                        } finally {
                            lector.reset();
                        }
                    }
                }
                Thread.sleep(150);
            } catch (InterruptedException ie) {
                return;
            }
        }
    }

    // Apaga la camara cuando el panel se quita de la ventana (cerrar el frame)
    @Override
    public void removeNotify() {
        detener();
        super.removeNotify();
    }
}
