package com.mycompany.proyecto1;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Funciones para crear codigos de barras y etiquetas de producto. */
public final class GeneradorCodigos {

    private GeneradorCodigos() { }

    /** Elige el formato de barras segun el codigo (13 digitos = EAN-13, etc.). */
    public static BarcodeFormat formatoPara(String codigo) {
        if (codigo.matches("\\d{13}")) return BarcodeFormat.EAN_13;
        if (codigo.matches("\\d{12}")) return BarcodeFormat.UPC_A;
        if (codigo.matches("\\d{8}")) return BarcodeFormat.EAN_8;
        return BarcodeFormat.CODE_128;
    }

    public static BufferedImage imagen(String codigo, BarcodeFormat formato, int ancho, int alto)
            throws WriterException {
        BitMatrix matriz = new MultiFormatWriter().encode(codigo, formato, ancho, alto);
        return MatrixToImageWriter.toBufferedImage(matriz);
    }

    /** Genera un EAN-13 valido con prefijo 750 (Mexico) y digito verificador correcto. */
    public static String nuevoEAN13() {
        Random r = new Random();
        StringBuilder sb = new StringBuilder("750");
        for (int i = 0; i < 9; i++) {
            sb.append(r.nextInt(10));
        }
        sb.append(digitoVerificador(sb.toString()));
        return sb.toString();
    }

    /** Digito verificador de un EAN-13 a partir de sus primeros 12 digitos. */
    public static int digitoVerificador(String doce) {
        int suma = 0;
        for (int i = 0; i < 12; i++) {
            int d = doce.charAt(i) - '0';
            suma += (i % 2 == 0) ? d : d * 3;
        }
        return (10 - (suma % 10)) % 10;
    }

    /** Etiqueta lista para imprimir: nombre, barras, codigo y precio. */
    public static BufferedImage etiqueta(Producto p) throws WriterException {
        BarcodeFormat formato = formatoPara(p.getCodigo());
        BufferedImage barras = imagen(p.getCodigo(), formato, 360, 110);

        int ancho = Math.max(400, barras.getWidth() + 40);
        int alto = 210;
        BufferedImage img = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, ancho, alto);
        g.setColor(Color.BLACK);

        centrado(g, recortar(p.getNombre(), 34), new Font("SansSerif", Font.BOLD, 16), ancho, 26);
        g.drawImage(barras, (ancho - barras.getWidth()) / 2, 40, null);
        centrado(g, p.getCodigo(), new Font("Monospaced", Font.PLAIN, 15), ancho, 175 - 10);
        centrado(g, p.precioTexto(), new Font("SansSerif", Font.BOLD, 22), ancho, 200);
        g.dispose();
        return img;
    }

    private static void centrado(Graphics2D g, String texto, Font fuente, int ancho, int y) {
        g.setFont(fuente);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(texto, (ancho - fm.stringWidth(texto)) / 2, y);
    }

    private static String recortar(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
