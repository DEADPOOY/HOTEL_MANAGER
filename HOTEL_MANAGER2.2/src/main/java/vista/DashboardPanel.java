/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author deadpooy
 */

import dao.HabitacionDAO;
import dao.ReservacionDAO;
import modelo.Habitacion;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.List;

public class DashboardPanel extends JPanel {

    private HabitacionDAO habitacionDAO;
    private ReservacionDAO reservacionDAO;

    private static final Color VERDE = new Color(0x1E9E6A);
    private static final Color ROJO = new Color(0xD9534F);
    private static final Color AMBAR = new Color(0xD5AF58);

    public DashboardPanel() {
        habitacionDAO = new HabitacionDAO();
        reservacionDAO = new ReservacionDAO();

        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        List<Habitacion> todas = habitacionDAO.obtenerTodos();
        int totalHabitaciones = todas.size();
        int disponibles = 0;
        int ocupadas = 0;
        int enLimpieza = 0;
        for (Habitacion h : todas) {
            String estado = h.getEstado() == null ? "" : h.getEstado().trim();
            if (estado.equalsIgnoreCase("Disponible") || estado.equalsIgnoreCase("Libre")) {
                disponibles++;
            } else if (estado.equalsIgnoreCase("Ocupada")) {
                ocupadas++;
            } else {
                enLimpieza++;
            }
        }

        // CORRECCIÓN DEFINITIVA LÍNEA 38: Usar el método unificado con la nueva vista limpia
        List<String[]> reservasActivas = reservacionDAO.obtenerVistaTabla("Activa");
        int reservacionesActivas = reservasActivas != null ? reservasActivas.size() : 0;

        double porCobrar = 0;
        if (reservasActivas != null) {
            for (String[] fila : reservasActivas) {
                try {
                    porCobrar += Double.parseDouble(fila[7]);
                } catch (Exception e) {
                    // Fila sin monto válido
                }
            }
        }

        add(crearHero(totalHabitaciones, ocupadas, disponibles), BorderLayout.NORTH);

        // --- MÉTRICAS (SUPERIOR) ---
        JPanel metricsPanel = new JPanel(new GridLayout(1, 4, 16, 0));
        metricsPanel.setOpaque(false);
        metricsPanel.add(tarjetaMetrica("Habitaciones totales", String.valueOf(totalHabitaciones),
                "Distribuidas en " + habitacionDAO.obtenerPisos().size() + " pisos", "habitacion",
                new Color(0x1D4ED8), new Color(0xE8F0FE)));
        metricsPanel.add(tarjetaMetrica("Disponibles", String.valueOf(disponibles),
                "Listas para recibir huéspedes", "check", new Color(0x15803D), new Color(0xE6F5EB)));
        metricsPanel.add(tarjetaMetrica("Ocupadas", String.valueOf(ocupadas),
                "Con una reservación en curso", "reserva", new Color(0xC62828), new Color(0xFDECEC)));
        metricsPanel.add(tarjetaMetrica("Reservas activas", String.valueOf(reservacionesActivas),
                "Por cobrar: " + Estilo.dinero(porCobrar), "dinero", new Color(0x9A7420), new Color(0xF8F1E1)));

        // --- CUERPO CENTRAL ---
        JPanel cuerpoPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        cuerpoPanel.setOpaque(false);
        cuerpoPanel.add(crearTarjetaEstados(disponibles, ocupadas, enLimpieza, totalHabitaciones));
        cuerpoPanel.add(crearTarjetaReservas(reservasActivas));

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(metricsPanel, BorderLayout.NORTH);
        centro.add(cuerpoPanel, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    private JPanel crearHero(int total, int ocupadas, int disponibles) {
        JPanel hero = new JPanel(new BorderLayout(20, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x101E33), getWidth(), getHeight(), new Color(0x203B5F)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.setColor(new Color(255, 255, 255, 14));
                g2.setStroke(new BasicStroke(18f));
                g2.drawOval(getWidth() - 160, -86, 230, 230);
                g2.setColor(new Color(201, 160, 68, 90));
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(getWidth() - 290, -120, 240, 240);
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        hero.setPreferredSize(new Dimension(0, 124));

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("RESUMEN OPERATIVO");
        eyebrow.setFont(Estilo.negrita(10.5f));
        eyebrow.setForeground(new Color(0xE2BE69));
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titulo = new JLabel("Tu hotel, de un vistazo");
        titulo.setFont(Estilo.titulo(25f));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Estado de las habitaciones y reservaciones activas en tiempo real.");
        sub.setFont(Estilo.regular(12.5f));
        sub.setForeground(new Color(0xC3CFDF));
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        textos.add(eyebrow);
        textos.add(Box.createVerticalStrut(5));
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(sub);
        textos.add(Box.createVerticalGlue());
        hero.add(textos, BorderLayout.CENTER);
        return hero;
    }

    private JPanel tarjetaMetrica(String titulo, String valor, String detalle, String icono, Color fg, Color bg) {
        Estilo.PanelRedondo card = Estilo.tarjeta(new BorderLayout(), 16, 18);
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel lblTitulo = new JLabel(titulo.toUpperCase());
        lblTitulo.setFont(Estilo.negrita(10.5f));
        lblTitulo.setForeground(Estilo.MUTED);
        top.add(lblTitulo, BorderLayout.WEST);
        JPanel iconoWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        iconoWrap.setOpaque(false);
        iconoWrap.add(Estilo.cuadroIcono(icono, fg, bg, 36));
        top.add(iconoWrap, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(Estilo.titulo(34f));
        lblValor.setForeground(Estilo.TEXTO);
        lblValor.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        card.add(lblValor, BorderLayout.CENTER);

        JLabel lblDetalle = new JLabel(detalle);
        lblDetalle.setFont(Estilo.regular(11.8f));
        lblDetalle.setForeground(Estilo.MUTED);
        card.add(lblDetalle, BorderLayout.SOUTH);
        return card;
    }

    private JPanel crearTarjetaEstados(int disponibles, int ocupadas, int enLimpieza, int total) {
        Estilo.PanelRedondo card = Estilo.tarjeta(new BorderLayout(0, 10), 20, 22);

        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        JLabel t = new JLabel("Estado de habitaciones");
        t.setFont(Estilo.titulo(16f));
        t.setForeground(Estilo.TEXTO);
        cab.add(t, BorderLayout.WEST);
        JLabel s = new JLabel("Distribución actual");
        s.setFont(Estilo.regular(12f));
        s.setForeground(Estilo.MUTED);
        cab.add(s, BorderLayout.EAST);
        card.add(cab, BorderLayout.NORTH);

        Donut donut = new Donut(new int[]{disponibles, ocupadas, enLimpieza},
                new Color[]{VERDE, ROJO, AMBAR}, ocupadas, total);
        JPanel donutWrap = new JPanel(new GridBagLayout());
        donutWrap.setOpaque(false);
        donutWrap.add(donut);
        card.add(donutWrap, BorderLayout.CENTER);

        JPanel leyenda = new JPanel(new GridLayout(1, 3, 12, 0));
        leyenda.setOpaque(false);
        leyenda.add(leyendaItem("Disponibles", disponibles, VERDE));
        leyenda.add(leyendaItem("Ocupadas", ocupadas, ROJO));
        leyenda.add(leyendaItem("Limpieza / Mant.", enLimpieza, AMBAR));
        card.add(leyenda, BorderLayout.SOUTH);
        return card;
    }

    private JPanel leyendaItem(String texto, int cantidad, Color color) {
        Estilo.PanelRedondo p = new Estilo.PanelRedondo(new BorderLayout(0, 2), 12, Estilo.SUPERFICIE_2, Estilo.BORDE);
        p.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        JLabel lblCantidad = new JLabel(String.valueOf(cantidad));
        lblCantidad.setFont(Estilo.titulo(20f));
        lblCantidad.setForeground(Estilo.TEXTO);
        JLabel lblTexto = new JLabel(texto);
        lblTexto.setFont(Estilo.regular(11.2f));
        lblTexto.setForeground(Estilo.MUTED);
        lblTexto.setIcon(new PuntoColor(color, 8));
        lblTexto.setIconTextGap(6);
        p.add(lblCantidad, BorderLayout.NORTH);
        p.add(lblTexto, BorderLayout.SOUTH);
        return p;
    }

    private JPanel crearTarjetaReservas(List<String[]> reservas) {
        Estilo.PanelRedondo card = Estilo.tarjeta(new BorderLayout(0, 12), 20, 22);

        JPanel cab = new JPanel(new BorderLayout());
        cab.setOpaque(false);
        JPanel tituloWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tituloWrap.setOpaque(false);
        JLabel t = new JLabel("Reservaciones activas");
        t.setFont(Estilo.titulo(16f));
        t.setForeground(Estilo.TEXTO);
        tituloWrap.add(t);
        int n = reservas != null ? reservas.size() : 0;
        if (n > 0) {
            JLabel badge = Estilo.pildora(String.valueOf(n), new Color(0x8A6A1F), Estilo.GOLD_SUAVE);
            badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            tituloWrap.add(Box.createHorizontalStrut(8));
            tituloWrap.add(badge);
        }
        cab.add(tituloWrap, BorderLayout.WEST);
        JLabel s = new JLabel("En curso ahora mismo");
        s.setFont(Estilo.regular(12f));
        s.setForeground(Estilo.MUTED);
        cab.add(s, BorderLayout.EAST);
        card.add(cab, BorderLayout.NORTH);

        JPanel lista = new JPanel();
        lista.setOpaque(false);
        lista.setLayout(new BoxLayout(lista, BoxLayout.Y_AXIS));

        if (reservas == null || reservas.isEmpty()) {
            Estilo.PanelRedondo vacio = new Estilo.PanelRedondo(new GridBagLayout(), 14, Estilo.SUPERFICIE_2, Estilo.BORDE);
            JLabel lblVacio = new JLabel("No hay reservaciones activas en este momento.");
            lblVacio.setFont(Estilo.regular(12.5f));
            lblVacio.setForeground(Estilo.MUTED);
            vacio.add(lblVacio);
            lista.add(vacio);
        } else {
            int max = Math.min(reservas.size(), 5);
            Color[][] gradientes = {
                {new Color(0x2D4A73), new Color(0x16283F)},
                {new Color(0xB88B2E), new Color(0xE2BE69)},
                {new Color(0x1E7A5A), new Color(0x3E9E7C)},
                {new Color(0x5B4B8A), new Color(0x7C6BB0)},
                {new Color(0xA04A3F), new Color(0xC76B5E)}
            };
            for (int i = 0; i < max; i++) {
                String[] fila = reservas.get(i);
                lista.add(filaReserva(fila, gradientes[i % gradientes.length]));
                if (i < max - 1) {
                    JPanel sep = new JPanel();
                    sep.setBackground(Estilo.BORDE);
                    sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                    sep.setPreferredSize(new Dimension(10, 1));
                    lista.add(Box.createVerticalStrut(8));
                    lista.add(sep);
                    lista.add(Box.createVerticalStrut(8));
                }
            }
            if (reservas.size() > max) {
                lista.add(Box.createVerticalStrut(10));
                JLabel mas = new JLabel("+ " + (reservas.size() - max) + " reservaciones más en el módulo de Reservaciones");
                mas.setFont(Estilo.regular(11.5f));
                mas.setForeground(Estilo.MUTED);
                lista.add(mas);
            }
        }

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(lista, BorderLayout.NORTH);
        card.add(wrap, BorderLayout.CENTER);
        return card;
    }

    private JPanel filaReserva(String[] fila, Color[] gradiente) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        JComponent avatar = Estilo.avatar(fila[1], gradiente[0], gradiente[1], 38);
        p.add(avatar, BorderLayout.WEST);

        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(fila[1]);
        nombre.setFont(Estilo.negrita(13f));
        nombre.setForeground(Estilo.TEXTO);
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel detalle = new JLabel("Hab. " + fila[2] + " · " + fila[3] + " · " + Estilo.horas(fila[6]));
        detalle.setFont(Estilo.regular(11.5f));
        detalle.setForeground(Estilo.MUTED);
        detalle.setAlignmentX(Component.LEFT_ALIGNMENT);
        centro.add(Box.createVerticalStrut(4));
        centro.add(nombre);
        centro.add(Box.createVerticalStrut(2));
        centro.add(detalle);
        p.add(centro, BorderLayout.CENTER);

        JPanel der = new JPanel();
        der.setOpaque(false);
        der.setLayout(new BoxLayout(der, BoxLayout.Y_AXIS));
        JLabel total = new JLabel(Estilo.dinero(fila[7]));
        total.setFont(Estilo.negrita(13.5f));
        total.setForeground(Estilo.TEXTO);
        total.setAlignmentX(Component.RIGHT_ALIGNMENT);
        JLabel fin = new JLabel("Hasta " + Estilo.fechaCorta(fila[5]));
        fin.setFont(Estilo.regular(11f));
        fin.setForeground(Estilo.MUTED);
        fin.setAlignmentX(Component.RIGHT_ALIGNMENT);
        der.add(Box.createVerticalStrut(4));
        der.add(total);
        der.add(Box.createVerticalStrut(2));
        der.add(fin);
        p.add(der, BorderLayout.EAST);
        return p;
    }

    /** Gráfica de dona con el porcentaje de ocupación al centro. */
    private static class Donut extends JComponent {
        private final int[] valores;
        private final Color[] colores;
        private final int ocupadas;
        private final int total;

        Donut(int[] valores, Color[] colores, int ocupadas, int total) {
            this.valores = valores;
            this.colores = colores;
            this.ocupadas = ocupadas;
            this.total = total;
            setOpaque(false);
            setPreferredSize(new Dimension(196, 196));
            setMinimumSize(new Dimension(170, 170));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int size = Math.min(getWidth(), getHeight());
            int grosor = Math.max(16, Math.round(size * 0.115f));
            int x = (getWidth() - size) / 2 + grosor / 2 + 2;
            int y = (getHeight() - size) / 2 + grosor / 2 + 2;
            int diametro = size - grosor - 4;

            g2.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(0xEEF2F7));
            g2.draw(new Arc2D.Double(x, y, diametro, diametro, 0, 360, Arc2D.OPEN));

            int suma = 0;
            for (int v : valores) {
                suma += v;
            }
            if (suma > 0) {
                g2.setStroke(new BasicStroke(grosor, BasicStroke.CAP_BUTT, BasicStroke.CAP_BUTT));
                double inicio = 90;
                int activos = 0;
                for (int v : valores) {
                    if (v > 0) {
                        activos++;
                    }
                }
                double hueco = activos > 1 ? 2.2 : 0;
                for (int i = 0; i < valores.length; i++) {
                    if (valores[i] <= 0) {
                        continue;
                    }
                    double barrido = 360.0 * valores[i] / suma;
                    g2.setColor(colores[i]);
                    g2.draw(new Arc2D.Double(x, y, diametro, diametro, inicio - hueco / 2, -(barrido - hueco), Arc2D.OPEN));
                    inicio -= barrido;
                }
            }

            int pct = total > 0 ? Math.round(ocupadas * 100f / total) : 0;
            g2.setColor(Estilo.TEXTO);
            g2.setFont(Estilo.titulo(Math.max(26f, size * 0.19f)));
            FontMetrics fm = g2.getFontMetrics();
            String valor = pct + "%";
            g2.drawString(valor, (getWidth() - fm.stringWidth(valor)) / 2, getHeight() / 2 + fm.getAscent() / 2 - 4);

            g2.setColor(Estilo.MUTED);
            g2.setFont(Estilo.negrita(10.5f));
            FontMetrics fm2 = g2.getFontMetrics();
            String etiqueta = "OCUPACIÓN";
            g2.drawString(etiqueta, (getWidth() - fm2.stringWidth(etiqueta)) / 2, getHeight() / 2 + fm.getAscent() / 2 + 14);
            g2.dispose();
        }
    }

    /** Punto de color para las leyendas. */
    private static class PuntoColor implements Icon {
        private final Color color;
        private final int tam;

        PuntoColor(Color color, int tam) {
            this.color = color;
            this.tam = tam;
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
            g2.setColor(color);
            g2.fillOval(x, y, tam, tam);
            g2.dispose();
        }
    }
}
