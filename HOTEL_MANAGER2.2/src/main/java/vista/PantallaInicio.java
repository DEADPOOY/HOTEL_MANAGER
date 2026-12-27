/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author deadpooy
 */

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class PantallaInicio extends JFrame {

    public PantallaInicio() {
        setUndecorated(true);
        setSize(520, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Hacer la ventana con esquinas redondeadas
        setShape(new RoundRectangle2D.Double(0, 0, 520, 380, 26, 26));

        // Contenedor Principal
        JPanel panelPrincipal = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Degradado sofisticado con el azul marino de la paleta
                GradientPaint gp = new GradientPaint(0, 0, new Color(0x13233A), getWidth(), getHeight(), new Color(0x0A1424));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                // Anillos decorativos
                g2d.setColor(new Color(201, 160, 68, 46));
                g2d.setStroke(new BasicStroke(18f));
                g2d.drawOval(getWidth() - 130, -90, 220, 220);
                g2d.setColor(new Color(255, 255, 255, 14));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawOval(-60, getHeight() - 120, 190, 190);
                g2d.setColor(new Color(201, 160, 68, 90));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawOval(-30, getHeight() - 150, 190, 190);
            }
        };
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(30, 30, 26, 30));

        // Contenido Central
        JPanel centroPanel = new JPanel(new GridBagLayout());
        centroPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(4, 10, 4, 10);

        // Marca geométrica
        gbc.gridy = 0;
        JPanel logoWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        logoWrap.setOpaque(false);
        JPanel marca = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0xE9C97B), getWidth(), getHeight(), new Color(0xB78A2C)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(0x0F1B2D));
                g2.setFont(Estilo.titulo(28f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("H", (getWidth() - fm.stringWidth("H")) / 2, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        };
        marca.setPreferredSize(new Dimension(56, 56));
        logoWrap.add(marca);
        centroPanel.add(logoWrap, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(8, 10, 0, 10);
        JLabel lblLogo = new JLabel("HOT-MAN");
        lblLogo.setFont(Estilo.titulo(44f));
        lblLogo.setForeground(new Color(0xE4C171));
        centroPanel.add(lblLogo, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 10, 6, 10);
        JLabel lblSub = new JLabel("SISTEMA DE GESTIÓN HOTELERA");
        lblSub.setFont(Estilo.negrita(11f));
        lblSub.setForeground(new Color(0xC3CFDF));
        centroPanel.add(lblSub, gbc);

        // Barra de progreso minimalista dorada
        gbc.gridy = 3;
        gbc.insets = new Insets(24, 10, 4, 10);
        BarraProgreso progress = new BarraProgreso();
        progress.setPreferredSize(new Dimension(300, 8));
        centroPanel.add(progress, gbc);

        panelPrincipal.add(centroPanel, BorderLayout.CENTER);

        JLabel lblFooter = new JLabel("Cargando módulos del sistema...", SwingConstants.CENTER);
        lblFooter.setFont(Estilo.regular(11.5f));
        lblFooter.setForeground(new Color(0x8FA3BE));
        panelPrincipal.add(lblFooter, BorderLayout.SOUTH);

        add(panelPrincipal);

        // Simulación de carga elegante
        Timer timer = new Timer(30, null);
        timer.addActionListener(e -> {
            int val = progress.getValor();
            if (val < 100) {
                progress.setValor(val + 2);
            } else {
                timer.stop();
                dispose();
                // Redirige al inicio de sesión mejorado
                new InicioSesion().setVisible(true);
            }
        });
        timer.start();
    }

    private static class BarraProgreso extends JComponent {
        private int valor = 0;

        BarraProgreso() {
            setOpaque(false);
        }

        int getValor() {
            return valor;
        }

        void setValor(int valor) {
            this.valor = Math.max(0, Math.min(100, valor));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(new Color(255, 255, 255, 30));
            g2.fillRoundRect(0, 0, w, h, h, h);
            int ancho = Math.max(h, Math.round(w * valor / 100f));
            g2.setPaint(new GradientPaint(0, 0, new Color(0xE2BE69), w, 0, new Color(0xC9A044)));
            g2.fillRoundRect(0, 0, ancho, h, h, h);
            g2.dispose();
        }
    }
}
