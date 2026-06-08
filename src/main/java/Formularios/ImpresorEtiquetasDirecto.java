/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Formularios;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;

/**
 *
 * @author ALCIDES
 */
import java.awt.*;
import java.awt.print.*;
import java.awt.geom.AffineTransform;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

public class ImpresorEtiquetasDirecto implements Printable {

    private List<FilaEtiquetaConfig> datos;
    private boolean modoBarras;

    public ImpresorEtiquetasDirecto(List<FilaEtiquetaConfig> datos, boolean modoBarras) {
        this.datos = datos;
        this.modoBarras = modoBarras;
    }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(pf.getImageableX(), pf.getImageableY());

        int xBase = 30, yBase = 30;
        int anchoEtiq = 170, altoEtiq = 85, margen = 10;
        int columnas = 3;
        int filasPorPagina = (int) (pf.getImageableHeight() - yBase) / (altoEtiq + margen);
        int etiquetasPorPagina = columnas * filasPorPagina;

        int etiquetaActualGlobal = 0;
        int inicioPagina = pageIndex * etiquetasPorPagina;
        int finPagina = inicioPagina + etiquetasPorPagina;
        boolean hayDatosEnEstaPagina = false;

        int x = xBase, y = yBase, col = 0;

        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.getDefault());
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0.00", simbolos);

        for (FilaEtiquetaConfig fila : datos) {
            int cantidad = Integer.parseInt(fila.txtCant.getText());

            for (int i = 0; i < cantidad; i++) {
                if (etiquetaActualGlobal >= inicioPagina && etiquetaActualGlobal < finPagina) {
                    hayDatosEnEstaPagina = true;

                    g2.setColor(new Color(220, 220, 220));
                    g2.drawRect(x, y, anchoEtiq, altoEtiq);
                    g2.setColor(Color.BLACK);

                    if (modoBarras) {
                        // --- MODO BARRAS (ALTO +20% Y COMPRIMIDO) ---
                        g2.setFont(new Font("SansSerif", Font.BOLD, 8));
                        dibujarDescripcionCentrada(g2, fila.nombre, x, y, anchoEtiq);

                        // Fuente base de 45pt para altura. Comprimimos el ancho al 70% (0.7)
                        Font fBarBase = new Font("Libre Barcode 128", Font.PLAIN, 45);
                        AffineTransform at = new AffineTransform();
                        at.scale(0.68, 1.0); 
                        g2.setFont(fBarBase.deriveFont(at));
                        
                        String textoCodificado = generarCode128(fila.codigo); 
                        int anchoB = g2.getFontMetrics().stringWidth(textoCodificado);
                        g2.drawString(textoCodificado, x + (anchoEtiq - anchoB) / 2, y + 64);

                        g2.setFont(new Font("Monospaced", Font.BOLD, 9));
                        int xT = x + (anchoEtiq - g2.getFontMetrics().stringWidth(fila.codigo)) / 2;
                        g2.drawString(fila.codigo, xT, y + 80);

                    } else {
                        // --- MODO PRECIO (CORREGIDO DOBLE $) ---
                        g2.setFont(new Font("SansSerif", Font.BOLD, 9));
                        dibujarDescripcionCentrada(g2, fila.nombre, x, y, anchoEtiq);
                        
                        try {
                            double precioNum = Double.parseDouble(fila.precio.replace(",", "."));
                            String[] partes = df.format(precioNum).split(",");
                            
                            String simPesos = "$";
                            String pEntera = partes[0]; // CORRECCIÓN: Quitamos el "$" de aquí
                            String pDecimal = partes[1];

                            Font fSim = new Font("SansSerif", Font.BOLD, 20);
                            Font fEnt = new Font("SansSerif", Font.BOLD, 38);
                            Font fDec = new Font("SansSerif", Font.BOLD, 18);

                            FontMetrics fmE = g2.getFontMetrics(fEnt);
                            FontMetrics fmS = g2.getFontMetrics(fSim);
                            FontMetrics fmD = g2.getFontMetrics(fDec);

                            int anchoT = fmS.stringWidth(simPesos) + fmE.stringWidth(pEntera) + fmD.stringWidth(pDecimal) + 4;
                            int xIni = x + (anchoEtiq - anchoT) / 2;
                            int yBaseP = y + 68;

                            g2.setFont(fSim);
                            g2.drawString(simPesos, xIni, yBaseP - 7);
                            
                            g2.setFont(fEnt);
                            int xEnt = xIni + fmS.stringWidth(simPesos) + 2;
                            g2.drawString(pEntera, xEnt, yBaseP);
                            
                            g2.setFont(fDec);
                            g2.drawString(pDecimal, xEnt + fmE.stringWidth(pEntera) + 2, yBaseP - 14);

                            g2.setFont(new Font("Monospaced", Font.PLAIN, 9));
                            String txtEan = "EAN: " + fila.codigo;
                            g2.drawString(txtEan, x + (anchoEtiq - g2.getFontMetrics().stringWidth(txtEan)) / 2, y + 82);

                        } catch (Exception e) {
                            g2.setFont(new Font("SansSerif", Font.BOLD, 20));
                            g2.drawString("$" + fila.precio, x + 20, y + 60);
                        }
                    }

                    col++;
                    if (col % columnas == 0) { x = xBase; y += altoEtiq + margen; }
                    else { x += anchoEtiq + margen; }
                }
                etiquetaActualGlobal++;
            }
        }
        return hayDatosEnEstaPagina ? PAGE_EXISTS : NO_SUCH_PAGE;
    }

    private String generarCode128(String texto) {
        if (texto == null || texto.isEmpty()) return "";
        int checksum = 104;
        for (int i = 0; i < texto.length(); i++) {
            int value = (int) texto.charAt(i) - 32;
            checksum += value * (i + 1);
        }
        int checkDigit = checksum % 103;
        char checkChar = (checkDigit < 95) ? (char) (checkDigit + 32) : (char) (checkDigit + 100);
        return "Ì" + texto + checkChar + "Î";
    }

    private void dibujarDescripcionCentrada(Graphics2D g2, String nombre, int x, int y, int anchoEtiq) {
        FontMetrics fm = g2.getFontMetrics();
        int yLinea = y + 16;
        String[] palabras = nombre.split(" ");
        StringBuilder lineaActual = new StringBuilder();
        for (String palabra : palabras) {
            if (fm.stringWidth(lineaActual + palabra) < (anchoEtiq - 15)) {
                lineaActual.append(palabra).append(" ");
            } else {
                int xC = x + (anchoEtiq - fm.stringWidth(lineaActual.toString().trim())) / 2;
                g2.drawString(lineaActual.toString().trim(), xC, yLinea);
                lineaActual = new StringBuilder(palabra + " ");
                yLinea += fm.getHeight() - 1;
            }
        }
        int xCFin = x + (anchoEtiq - fm.stringWidth(lineaActual.toString().trim())) / 2;
        g2.drawString(lineaActual.toString().trim(), xCFin, yLinea);
    }
}
