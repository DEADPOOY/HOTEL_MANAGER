package vista;

/**
 * Sistema visual compartido por las vistas de HOT-MAN.
 * Paleta azul marino + dorado, tipografía Inter (con respaldo del sistema),
 * tarjetas redondeadas, botones, campos, tablas y scrollbars dibujados a mano.
 *
 * @author deadpooy
 */

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

final class Estilo {

    private Estilo() {
    }

    // ------------------------------------------------------------------
    // Paleta
    // ------------------------------------------------------------------
    static final Color NAVY = new Color(0x0F1B2D);
    static final Color NAVY_2 = new Color(0x16283F);
    static final Color NAVY_3 = new Color(0x21395A);
    static final Color GOLD = new Color(0xC9A044);
    static final Color GOLD_CLARO = new Color(0xE2BE69);
    static final Color GOLD_SUAVE = new Color(0xF8F1E1);
    static final Color FONDO = new Color(0xF3F5F9);
    static final Color SUPERFICIE = Color.WHITE;
    static final Color SUPERFICIE_2 = new Color(0xFAFBFD);
    static final Color BORDE = new Color(0xE4E9F1);
    static final Color BORDE_FUERTE = new Color(0xCFD8E3);
    static final Color TEXTO = new Color(0x0F1B2D);
    static final Color TEXTO_2 = new Color(0x475569);
    static final Color MUTED = new Color(0x8391A5);
    static final Color EXITO = new Color(0x15803D);
    static final Color EXITO_SUAVE = new Color(0xE6F5EB);
    static final Color PELIGRO = new Color(0xC62828);
    static final Color PELIGRO_SUAVE = new Color(0xFDECEC);
    static final Color AVISO = new Color(0xB45309);
    static final Color AVISO_SUAVE = new Color(0xFDF2E1);
    static final Color AZUL = new Color(0x1D4ED8);
    static final Color AZUL_SUAVE = new Color(0xE8F0FE);
    static final Color MORADO = new Color(0x6D28D9);
    static final Color MORADO_SUAVE = new Color(0xF1EBFE);
    static final Color SELECCION = new Color(0xEDF3FD);

    // ------------------------------------------------------------------
    // Tipografía
    // ------------------------------------------------------------------
    private static final String FAMILIA = elegirFamilia("Inter", "Segoe UI", "Helvetica Neue");
    private static final String FAMILIA_TITULO = elegirFamilia("Inter Display", FAMILIA, "Segoe UI");

    private static boolean existeFuente(String nombre) {
        return Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()).contains(nombre);
    }

    private static String elegirFamilia(String... opciones) {
        Set<String> disponibles = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String opcion : opciones) {
            if (disponibles.contains(opcion)) {
                return opcion;
            }
        }
        return "SansSerif";
    }

    static Font regular(float tam) {
        return new Font(FAMILIA, Font.PLAIN, 12).deriveFont(Font.PLAIN, tam);
    }

    static Font negrita(float tam) {
        return new Font(FAMILIA, Font.BOLD, 12).deriveFont(Font.BOLD, tam);
    }

    /** Inter Display para títulos grandes y cifras. */
    static Font titulo(float tam) {
        return new Font(FAMILIA_TITULO, Font.BOLD, 12).deriveFont(Font.BOLD, tam);
    }

    // ------------------------------------------------------------------
    // Formato
    // ------------------------------------------------------------------
    static String dinero(double valor) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(valor);
    }

    /** Convierte los montos que devuelven los DAO ("2100.0") a moneda. */
    static String dinero(String valor) {
        try {
            return dinero(Double.parseDouble(valor));
        } catch (Exception e) {
            return valor == null ? "" : valor;
        }
    }

    static String horas(double valor) {
        if (Math.abs(valor - Math.rint(valor)) < 0.001) {
            return String.format(Locale.US, "%d h", (long) Math.rint(valor));
        }
        return String.format(Locale.US, "%.1f h", valor);
    }

    static String horas(String valor) {
        try {
            return horas(Double.parseDouble(valor));
        } catch (Exception e) {
            return valor == null ? "" : valor;
        }
    }

    /** "2026-12-26 18:20:00.0" -> "26 dic · 18:20" */
    static String fechaCorta(String valor) {
        if (valor == null) {
            return "";
        }
        try {
            String v = valor.trim();
            if (v.endsWith(".0")) {
                v = v.substring(0, v.length() - 2);
            }
            LocalDateTime dt = LocalDateTime.parse(v.replace(' ', 'T'));
            String texto = dt.format(DateTimeFormatter.ofPattern("d MMM · HH:mm", new Locale("es", "MX")));
            return texto.replace(".", "");
        } catch (Exception e) {
            return valor;
        }
    }

    static String fechaHoy() {
        String texto = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", new Locale("es", "MX")));
        return texto.isEmpty() ? texto : Character.toUpperCase(texto.charAt(0)) + texto.substring(1);
    }

    static String iniciales(String nombre) {
        if (nombre == null) {
            return "?";
        }
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 0 || partes[0].isEmpty()) {
            return "?";
        }
        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase(Locale.ROOT);
        }
        return (partes[0].substring(0, 1) + partes[1].substring(0, 1)).toUpperCase(Locale.ROOT);
    }

    // ------------------------------------------------------------------
    // Paneles y tarjetas
    // ------------------------------------------------------------------
    static class PanelRedondo extends JPanel {
        private final int radio;
        private final Color fondo;
        private final Color borde;

        PanelRedondo(LayoutManager lm, int radio, Color fondo, Color borde) {
            super(lm);
            this.radio = radio;
            this.fondo = fondo;
            this.borde = borde;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (fondo != null) {
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, w, h, radio, radio);
            }
            if (borde != null) {
                g2.setColor(borde);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radio, radio);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static PanelRedondo tarjeta(LayoutManager lm, int padY, int padX) {
        PanelRedondo p = new PanelRedondo(lm, 18, SUPERFICIE, BORDE);
        p.setBorder(new EmptyBorder(padY, padX, padY, padX));
        return p;
    }

    static PanelRedondo tarjeta(LayoutManager lm, int pad) {
        return tarjeta(lm, pad, pad);
    }

    /** Panel raíz de cada módulo. */
    static JPanel pagina() {
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setBackground(FONDO);
        p.setBorder(new EmptyBorder(22, 26, 22, 26));
        return p;
    }

    static JPanel transparente(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    /** Etiqueta encima de un campo (JTextField, JPasswordField o JComboBox) con altura uniforme. */
    static JPanel campoConEtiqueta(String texto, JComponent campo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = etiqueta(texto);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setPreferredSize(new Dimension(220, 42));
        campo.setMinimumSize(new Dimension(120, 42));
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        p.add(l);
        p.add(Box.createVerticalStrut(6));
        p.add(campo);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        int alto = l.getPreferredSize().height + 6 + 42;
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        p.setPreferredSize(new Dimension(260, alto));
        return p;
    }

    static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(titulo(23f));
        l.setForeground(TEXTO);
        return l;
    }

    static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(regular(13f));
        l.setForeground(MUTED);
        return l;
    }

    static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(negrita(12.5f));
        l.setForeground(TEXTO_2);
        return l;
    }

    /** Encabezado de página: título + subtítulo. */
    static JPanel encabezado(String titulo, String subtitulo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = titulo(titulo);
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel s = subtitulo(subtitulo);
        s.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        return p;
    }

    // ------------------------------------------------------------------
    // Etiquetas tipo píldora
    // ------------------------------------------------------------------
    static class Pildora extends JLabel {
        private final Color fondo;

        Pildora(String texto, Color fg, Color fondo) {
            super(texto);
            this.fondo = fondo;
            setFont(negrita(11.5f));
            setForeground(fg);
            setBorder(new EmptyBorder(5, 11, 5, 11));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static JLabel pildora(String texto, Color fg, Color fondo) {
        return new Pildora(texto, fg, fondo);
    }

    // ------------------------------------------------------------------
    // Bordes y campos
    // ------------------------------------------------------------------
    static class BordeRedondo implements Border {
        private final Color color;
        private final Color fondo;
        private final int radio;
        private final Insets insets;

        BordeRedondo(Color color, int radio, Insets insets, Color fondo) {
            this.color = color;
            this.radio = radio;
            this.insets = insets;
            this.fondo = fondo;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return insets;
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            // El relleno se pinta en el propio componente (antes del texto) para no taparlo;
            // este borde solo dibuja el contorno redondeado.
            if (color != null) {
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(x, y, w - 1, h - 1, radio, radio);
            }
            g2.dispose();
        }
    }

    /** Pinta el fondo redondeado del campo antes que su texto (BasicTextFieldUI / BasicPasswordFieldUI). */
    static class CampoUI extends BasicTextFieldUI {
        private final Color fondo;
        private final int radio;

        CampoUI(Color fondo, int radio) {
            this.fondo = fondo;
            this.radio = radio;
        }

        @Override
        protected void paintBackground(Graphics g) {
            pintarFondoCampo(g, getComponent(), fondo, radio);
        }
    }

    static class ClaveUI extends BasicPasswordFieldUI {
        private final Color fondo;
        private final int radio;

        ClaveUI(Color fondo, int radio) {
            this.fondo = fondo;
            this.radio = radio;
        }

        @Override
        protected void paintBackground(Graphics g) {
            pintarFondoCampo(g, getComponent(), fondo, radio);
        }
    }

    static void pintarFondoCampo(Graphics g, JComponent c, Color fondo, int radio) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.isEnabled() ? fondo : new Color(0xF1F4F8));
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, radio, radio);
        g2.dispose();
    }

    static void campo(JTextField tf) {
        if (tf instanceof JPasswordField) {
            tf.setUI(new ClaveUI(SUPERFICIE, 10));
        } else {
            tf.setUI(new CampoUI(SUPERFICIE, 10));
        }
        tf.setOpaque(false);
        tf.setFont(regular(13.5f));
        tf.setForeground(TEXTO);
        tf.setCaretColor(NAVY);
        tf.setSelectionColor(new Color(0xD9E6FB));
        tf.setSelectedTextColor(TEXTO);
        tf.setBorder(new BordeRedondo(BORDE_FUERTE, 10, new Insets(9, 12, 9, 12), SUPERFICIE));
        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                tf.setBorder(new BordeRedondo(GOLD, 10, new Insets(9, 12, 9, 12), SUPERFICIE));
            }

            @Override
            public void focusLost(FocusEvent e) {
                tf.setBorder(new BordeRedondo(BORDE_FUERTE, 10, new Insets(9, 12, 9, 12), SUPERFICIE));
            }
        });
    }

    static class ComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2;
                    int cy = getHeight() / 2;
                    g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                    g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                    g2.dispose();
                }
            };
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setContentAreaFilled(false);
            b.setFocusPainted(false);
            b.setOpaque(false);
            b.setPreferredSize(new Dimension(26, 0));
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return b;
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            pintarFondoCampo(g, c, SUPERFICIE, 10);
            super.paint(g, c);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // El fondo redondeado lo dibuja paint() antes del valor seleccionado.
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void combo(JComboBox cb) {
        cb.setUI(new ComboUI());
        cb.setFont(regular(13.5f));
        cb.setForeground(TEXTO);
        cb.setBackground(SUPERFICIE);
        cb.setOpaque(false);
        cb.setFocusable(false);
        cb.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cb.setBorder(new BordeRedondo(BORDE_FUERTE, 10, new Insets(4, 10, 4, 6), SUPERFICIE));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                l.setFont(regular(13.5f));
                l.setBorder(new EmptyBorder(6, 8, 6, 8));
                if (index == -1) {
                    l.setOpaque(false);
                    l.setForeground(TEXTO);
                    l.setBackground(SUPERFICIE);
                } else if (isSelected) {
                    l.setBackground(GOLD_SUAVE);
                    l.setForeground(NAVY);
                } else {
                    l.setBackground(SUPERFICIE);
                    l.setForeground(TEXTO);
                }
                return l;
            }
        });
    }

    // ------------------------------------------------------------------
    // Botones
    // ------------------------------------------------------------------
    static class Boton extends JButton {
        private final Color fondo;
        private final Color fondoHover;
        private final Color colorTexto;
        private final Color colorBorde;
        private final int radio;

        Boton(String texto, Color fondo, Color fondoHover, Color colorTexto, Color colorBorde, int radio) {
            super(texto);
            this.fondo = fondo;
            this.fondoHover = fondoHover;
            this.colorTexto = colorTexto;
            this.colorBorde = colorBorde;
            this.radio = radio;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setFont(negrita(13.2f));
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Color f = getModel().isPressed() ? oscurecer(fondoHover, 0.08f)
                    : (getModel().isRollover() && isEnabled() ? fondoHover : fondo);
            g2.setColor(f);
            g2.fillRoundRect(0, 0, w, h, radio, radio);
            if (colorBorde != null) {
                g2.setColor(colorBorde);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radio, radio);
            }
            if (isFocusOwner()) {
                g2.setColor(new Color(0xC9A044));
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(2, 2, w - 5, h - 5, radio - 2, radio - 2);
            }
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String texto = getText();
            int tx = (w - fm.stringWidth(texto)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            Color tc = colorTexto;
            if (!isEnabled()) {
                tc = new Color(tc.getRed(), tc.getGreen(), tc.getBlue(), 110);
            }
            g2.setColor(tc);
            g2.drawString(texto, tx, ty);
            g2.dispose();
        }
    }

    private static Color oscurecer(Color c, float factor) {
        return new Color(Math.max(0, (int) (c.getRed() * (1 - factor))),
                Math.max(0, (int) (c.getGreen() * (1 - factor))),
                Math.max(0, (int) (c.getBlue() * (1 - factor))));
    }

    private static JButton crearBoton(String texto, Color fondo, Color hover, Color letra, Color borde, int ancho, int alto) {
        JButton b = new Boton(texto, fondo, hover, letra, borde, 12);
        if (ancho > 0) {
            b.setPreferredSize(new Dimension(ancho, alto));
            b.setMinimumSize(new Dimension(ancho, alto));
        } else {
            Dimension pref = b.getPreferredSize();
            b.setPreferredSize(new Dimension(pref.width, alto));
            b.setMinimumSize(new Dimension(Math.min(pref.width, 72), alto));
        }
        return b;
    }

    /** Botón principal dorado con texto azul marino. */
    static JButton dorado(String texto) {
        return dorado(texto, 0, 40);
    }

    static JButton dorado(String texto, int ancho, int alto) {
        return crearBoton(texto, new Color(0xD5AF58), new Color(0xE3C273), new Color(0x1A2334), null, ancho, alto);
    }

    /** Botón azul marino con texto blanco. */
    static JButton navy(String texto) {
        return navy(texto, 0, 40);
    }

    static JButton navy(String texto, int ancho, int alto) {
        return crearBoton(texto, NAVY, NAVY_2, Color.WHITE, null, ancho, alto);
    }

    /** Botón claro con borde. */
    static JButton fantasma(String texto) {
        return fantasma(texto, 0, 40);
    }

    static JButton fantasma(String texto, int ancho, int alto) {
        return crearBoton(texto, SUPERFICIE, new Color(0xF4F7FB), TEXTO, BORDE_FUERTE, ancho, alto);
    }

    /** Botón de acciones destructivas. */
    static JButton peligro(String texto) {
        return peligro(texto, 0, 40);
    }

    static JButton peligro(String texto, int ancho, int alto) {
        return crearBoton(texto, new Color(0xFEF3F3), new Color(0xFBE3E3), PELIGRO, new Color(0xF3C9C9), ancho, alto);
    }

    // ------------------------------------------------------------------
    // Iconos vectoriales (24 x 24)
    // ------------------------------------------------------------------
    static class Icono implements Icon {
        private final String tipo;
        private final int tam;
        private final Color color;

        Icono(String tipo, int tam, Color color) {
            this.tipo = tipo;
            this.tam = tam;
            this.color = color;
        }

        @Override
        public int getIconWidth() {
            return tam;
        }

        @Override
        public int getIconHeight() {
            return tam;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            double s = tam / 24.0;
            g2.scale(s, s);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            switch (tipo) {
                case "dashboard":
                    g2.drawRoundRect(3, 3, 7, 7, 2, 2);
                    g2.drawRoundRect(14, 3, 7, 7, 2, 2);
                    g2.drawRoundRect(3, 14, 7, 7, 2, 2);
                    g2.drawRoundRect(14, 14, 7, 7, 2, 2);
                    break;
                case "reserva":
                    g2.drawRoundRect(3, 5, 18, 16, 4, 4);
                    g2.drawLine(3, 10, 21, 10);
                    g2.drawLine(8, 3, 8, 7);
                    g2.drawLine(16, 3, 16, 7);
                    g2.fillOval(7, 13, 2, 2);
                    g2.fillOval(11, 13, 2, 2);
                    g2.fillOval(15, 13, 2, 2);
                    break;
                case "habitacion":
                    g2.drawRoundRect(5, 3, 14, 18, 3, 3);
                    g2.fillOval(14, 11, 2, 2);
                    g2.drawLine(3, 21, 21, 21);
                    break;
                case "huesped":
                    g2.drawOval(8, 3, 8, 8);
                    g2.draw(new Arc2D.Double(4, 13, 16, 12, 0, 180, Arc2D.OPEN));
                    break;
                case "usuario":
                    g2.drawOval(4, 4, 7, 7);
                    g2.draw(new Arc2D.Double(1, 12, 13, 11, 0, 180, Arc2D.OPEN));
                    g2.drawOval(14, 5, 6, 6);
                    g2.draw(new Arc2D.Double(13, 13, 10, 10, 0, 110, Arc2D.OPEN));
                    break;
                case "reporte":
                    g2.drawLine(3, 21, 21, 21);
                    g2.drawLine(3, 21, 3, 3);
                    g2.drawRoundRect(7, 13, 3, 5, 1, 1);
                    g2.drawRoundRect(12, 9, 3, 9, 1, 1);
                    g2.drawRoundRect(17, 5, 3, 13, 1, 1);
                    break;
                case "salir":
                    g2.drawPolyline(new int[]{10, 5, 5, 10}, new int[]{4, 4, 20, 20}, 4);
                    g2.drawLine(10, 12, 21, 12);
                    g2.drawLine(17, 8, 21, 12);
                    g2.drawLine(21, 12, 17, 16);
                    break;
                case "dinero":
                    g2.drawRoundRect(2, 6, 20, 12, 3, 3);
                    g2.drawOval(9, 9, 6, 6);
                    g2.drawLine(6, 10, 6, 10);
                    g2.drawLine(18, 14, 18, 14);
                    break;
                case "llave":
                    g2.drawOval(4, 4, 9, 9);
                    g2.drawLine(12, 12, 21, 21);
                    g2.drawLine(17, 17, 19, 15);
                    g2.drawLine(19, 19, 21, 17);
                    break;
                case "check":
                    g2.drawPolyline(new int[]{4, 9, 20}, new int[]{12, 18, 6}, 3);
                    break;
                default:
                    g2.drawOval(4, 4, 16, 16);
                    break;
            }
            g2.dispose();
        }
    }

    static Icono icono(String tipo, int tam, Color color) {
        return new Icono(tipo, tam, color);
    }

    /** Cuadro de icono con fondo suave. */
    static JPanel cuadroIcono(String tipo, Color fg, Color bg, int tam) {
        PanelRedondo tile = new PanelRedondo(new GridBagLayout(), 12, bg, null);
        tile.setPreferredSize(new Dimension(tam, tam));
        tile.setMinimumSize(new Dimension(tam, tam));
        tile.setMaximumSize(new Dimension(tam, tam));
        JLabel l = new JLabel(new Icono(tipo, Math.round(tam * 0.52f), fg));
        tile.add(l);
        return tile;
    }

    // ------------------------------------------------------------------
    // Avatar con iniciales
    // ------------------------------------------------------------------
    static class Avatar extends JComponent {
        private final String iniciales;
        private final Color c1;
        private final Color c2;

        Avatar(String nombre, Color c1, Color c2, int tam) {
            this.iniciales = iniciales(nombre);
            this.c1 = c1;
            this.c2 = c2;
            setOpaque(false);
            Dimension d = new Dimension(tam, tam);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, w * 0.42, h * 0.42));
            g2.setColor(Color.WHITE);
            float tamFuente = Math.max(10f, w * 0.36f);
            g2.setFont(negrita(tamFuente));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(iniciales)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(iniciales, tx, ty);
            g2.dispose();
        }
    }

    static JComponent avatar(String nombre, Color c1, Color c2, int tam) {
        return new Avatar(nombre, c1, c2, tam);
    }

    // ------------------------------------------------------------------
    // Tablas
    // ------------------------------------------------------------------
    static class RenderCabecera extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
            l.setFont(negrita(10.8f));
            l.setForeground(MUTED);
            l.setBackground(SUPERFICIE);
            l.setOpaque(true);
            l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                    new EmptyBorder(0, 12, 0, 12)));
            l.setText(value == null ? "" : value.toString().toUpperCase(new Locale("es", "MX")));
            l.setHorizontalAlignment(SwingConstants.LEFT);
            return l;
        }
    }

    static class RenderCelda extends DefaultTableCellRenderer {
        private final int alineacion;

        RenderCelda(int alineacion) {
            this.alineacion = alineacion;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setHorizontalAlignment(alineacion);
            setFont(regular(13f));
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setForeground(TEXTO_2);
            setBackground(isSelected ? SELECCION : (row % 2 == 1 ? SUPERFICIE_2 : SUPERFICIE));
            setOpaque(true);
            setValue(value == null ? "" : value);
            return this;
        }
    }

    static class RenderPildora extends JComponent implements TableCellRenderer {
        private final String tipo;
        private String texto = "";
        private Color fg = TEXTO_2;
        private Color bg = new Color(0xEEF2F7);
        private Color fondoFila = SUPERFICIE;

        RenderPildora(String tipo) {
            this.tipo = tipo;
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            texto = value == null ? "" : value.toString();
            fondoFila = isSelected ? SELECCION : (row % 2 == 1 ? SUPERFICIE_2 : SUPERFICIE);
            Color[] colores = coloresPildora(texto, tipo);
            fg = colores[0];
            bg = colores[1];
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(fondoFila);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setFont(negrita(11.5f));
            FontMetrics fm = g2.getFontMetrics();
            int alto = 24;
            int ancho = fm.stringWidth(texto) + 22;
            int y = (getHeight() - alto) / 2;
            g2.setColor(bg);
            g2.fillRoundRect(12, y, ancho, alto, alto, alto);
            g2.setColor(fg);
            g2.drawString(texto, 12 + 11, y + (alto - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    static Color[] coloresPildora(String texto, String tipo) {
        String v = texto == null ? "" : texto.trim().toLowerCase(new Locale("es", "MX"));
        if ("rol".equals(tipo)) {
            if (v.startsWith("admin")) {
                return new Color[]{new Color(0x8A6A1F), GOLD_SUAVE};
            }
            if (v.startsWith("recepcion")) {
                return new Color[]{AZUL, AZUL_SUAVE};
            }
            if (v.startsWith("analista")) {
                return new Color[]{MORADO, MORADO_SUAVE};
            }
        } else if ("login".equals(tipo)) {
            if (v.startsWith("sí") || v.startsWith("si") || v.startsWith("pendiente")) {
                return new Color[]{AVISO, AVISO_SUAVE};
            }
            if (v.startsWith("no") || v.startsWith("activo")) {
                return new Color[]{EXITO, EXITO_SUAVE};
            }
        } else {
            if (v.startsWith("activ") || v.startsWith("disponible") || v.startsWith("libre")) {
                return new Color[]{EXITO, EXITO_SUAVE};
            }
            if (v.startsWith("ocupada")) {
                return new Color[]{PELIGRO, PELIGRO_SUAVE};
            }
            if (v.startsWith("limpieza") || v.startsWith("mantenimiento") || v.startsWith("pendiente")) {
                return new Color[]{AVISO, AVISO_SUAVE};
            }
            if (v.startsWith("concluida") || v.startsWith("finalizada")) {
                return new Color[]{AZUL, AZUL_SUAVE};
            }
            if (v.startsWith("cancelada")) {
                return new Color[]{new Color(0x64748B), new Color(0xEEF2F7)};
            }
        }
        return new Color[]{TEXTO_2, new Color(0xEEF2F7)};
    }

    static void estilizarTabla(JTable tabla, int[] alineaciones) {
        tabla.setRowHeight(44);
        tabla.setFont(regular(13f));
        tabla.setForeground(TEXTO);
        tabla.setBackground(SUPERFICIE);
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(TEXTO);
        tabla.setShowGrid(false);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setFillsViewportHeight(true);
        tabla.setFocusable(false);
        tabla.setRowSelectionAllowed(true);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_LAST_COLUMN);

        JTableHeader header = tabla.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 42));
        header.setDefaultRenderer(new RenderCabecera());
        header.setBackground(SUPERFICIE);
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder());

        for (int i = 0; i < tabla.getColumnCount(); i++) {
            int alineacion = (alineaciones != null && i < alineaciones.length) ? alineaciones[i] : SwingConstants.LEFT;
            tabla.getColumnModel().getColumn(i).setCellRenderer(new RenderCelda(alineacion));
        }
    }

    static void pildora(JTable tabla, int columna, String tipo) {
        if (columna >= 0 && columna < tabla.getColumnCount()) {
            tabla.getColumnModel().getColumn(columna).setCellRenderer(new RenderPildora(tipo));
        }
    }

    static class ScrollUI extends BasicScrollBarUI {
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return botonInvisible();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return botonInvisible();
        }

        private JButton botonInvisible() {
            JButton b = new JButton();
            Dimension cero = new Dimension(0, 0);
            b.setPreferredSize(cero);
            b.setMinimumSize(cero);
            b.setMaximumSize(cero);
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // pista transparente
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isThumbRollover() ? new Color(0xA9B6C8) : new Color(0xC9D3E0));
            g2.fillRoundRect(r.x + 2, r.y + 2, Math.max(4, r.width - 4), Math.max(4, r.height - 4), 8, 8);
            g2.dispose();
        }
    }

    static void estilizarScroll(JScrollPane sp) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setViewportBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setBackground(SUPERFICIE);
        JScrollBar v = sp.getVerticalScrollBar();
        v.setUI(new ScrollUI());
        v.setPreferredSize(new Dimension(10, 0));
        v.setOpaque(false);
        v.setUnitIncrement(18);
        JScrollBar h = sp.getHorizontalScrollBar();
        h.setUI(new ScrollUI());
        h.setPreferredSize(new Dimension(0, 10));
        h.setOpaque(false);
        h.setUnitIncrement(18);
    }

    // ------------------------------------------------------------------
    // Calendario / fecha
    // ------------------------------------------------------------------
    static String nombreMesCorto(int mes) {
        String[] meses = {"ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic"};
        return (mes >= 1 && mes <= 12) ? meses[mes - 1] : "";
    }

    // ------------------------------------------------------------------
    // Diálogos: cabecera oscura reutilizable
    // ------------------------------------------------------------------
    static JPanel cabeceraDialogo(String titulo, String subtitulo) {
        JPanel p = new JPanel(new BorderLayout(0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, NAVY, getWidth(), getHeight(), NAVY_3));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(201, 160, 68, 60));
                g2.setStroke(new BasicStroke(10f));
                g2.drawOval(getWidth() - 70, -46, 120, 120);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(20, 24, 18, 24));
        JLabel t = new JLabel(titulo);
        t.setFont(titulo(19f));
        t.setForeground(Color.WHITE);
        JLabel s = new JLabel(subtitulo);
        s.setFont(regular(12.5f));
        s.setForeground(new Color(0xC7D2E0));
        p.add(t, BorderLayout.NORTH);
        p.add(s, BorderLayout.SOUTH);
        return p;
    }

    static void configurarDialogo(JDialog d, int ancho, int alto) {
        d.setSize(ancho, alto);
        d.setLocationRelativeTo(d.getOwner());
        d.setResizable(false);
        d.getContentPane().setBackground(SUPERFICIE);
    }
}
