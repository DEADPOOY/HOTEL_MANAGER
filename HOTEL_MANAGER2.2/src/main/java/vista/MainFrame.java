/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author deadpooy
 */

import modelo.Usuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainFrame extends JFrame {

    private Usuario usuarioLogueado;
    private JPanel panelContenido;
    private CardLayout cardLayout;
    private JLabel lblModuloActual;
    private JLabel lblModuloSub;
    private final List<BotonMenu> botonesMenu = new ArrayList<>();
    private final Map<String, String> subtitulos = new LinkedHashMap<>();

    public MainFrame(Usuario usuario) {
        this.usuarioLogueado = usuario;

        setTitle("HOT-MAN · " + usuarioLogueado.getNombre());
        setSize(1380, 840);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(Estilo.FONDO);
        setLayout(new BorderLayout());

        // 1. ÁREA DE CONTENIDO CENTRAL (CardLayout)
        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(Estilo.FONDO);

        String rol = usuarioLogueado.getRol().toLowerCase();
        boolean esAnalista = rol.contains("analista");
        boolean esAdmin = rol.contains("admin") || rol.contains("administrador");

        // 2. SIDEBAR IZQUIERDA (Fija 256px)
        JPanel sidebar = crearSidebar();
        agregarSeparadorSidebar(sidebar);
        JLabel lblSeccion = new JLabel("MENÚ PRINCIPAL");
        lblSeccion.setFont(Estilo.negrita(10f));
        lblSeccion.setForeground(new Color(0x7E93AE));
        lblSeccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSeccion.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 0));
        sidebar.add(lblSeccion);

        DashboardPanel principal = new DashboardPanel();
        registrarModulo("Principal", "Panorama general del hotel", principal);
        agregarBotonMenu(sidebar, "Principal", "Principal", "dashboard", "Vista general de la operación");

        if (esAnalista && !esAdmin) {
            HistorialReservaciones historial = new HistorialReservaciones();
            registrarModulo("Reportes", "Historial general, auditoría e ingresos", historial);
            agregarBotonMenu(sidebar, "Reportes / Historial", "Reportes", "reporte", "Historial de reservaciones e ingresos");
        } else {
            Reservaciones reservaciones = new Reservaciones(usuarioLogueado);
            Habitaciones habitaciones = new Habitaciones();
            Clientes clientes = new Clientes();

            registrarModulo("Reservaciones", "Reservas activas y atención en recepción", reservaciones);
            registrarModulo("Habitaciones", "Estado y disponibilidad de las habitaciones", habitaciones);
            registrarModulo("Clientes", "Directorio de huéspedes registrados", clientes);

            agregarBotonMenu(sidebar, "Reservaciones", "Reservaciones", "reserva", "Reservas activas y atención en recepción");
            agregarBotonMenu(sidebar, "Habitaciones", "Habitaciones", "habitacion", "Estado y disponibilidad de las habitaciones");
            agregarBotonMenu(sidebar, "Huéspedes", "Clientes", "huesped", "Directorio de huéspedes registrados");

            if (esAdmin) {
                ControlUsuarios controlUsuarios = new ControlUsuarios();
                registrarModulo("Usuarios", "Personal con acceso al sistema", controlUsuarios);
                agregarBotonMenu(sidebar, "Personal / Usuarios", "Usuarios", "usuario", "Personal con acceso al sistema");

                HistorialReservaciones historial = new HistorialReservaciones();
                registrarModulo("Reportes", "Historial general, auditoría e ingresos", historial);
                agregarBotonMenu(sidebar, "Reportes / Historial", "Reportes", "reporte", "Historial de reservaciones e ingresos");
            }
        }

        // Pie del sidebar: tarjeta de usuario + cerrar sesión
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(crearTarjetaUsuarioSidebar());
        sidebar.add(Box.createVerticalStrut(10));

        JButton btnLogout = new BotonMenu("Cerrar sesión", "salir", true);
        btnLogout.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogout.addActionListener(e -> {
            dispose();
            new InicioSesion().setVisible(true);
        });
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        // 3. HEADER SUPERIOR
        add(crearHeader(), BorderLayout.NORTH);
        add(panelContenido, BorderLayout.CENTER);

        mostrarModulo("Principal");
    }

    private JPanel crearSidebar() {
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x101E33), 0, getHeight(), new Color(0x0A1424)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Halo dorado decorativo en la esquina superior
                g2.setPaint(new RadialGradientPaint(new Point(getWidth() - 20, 10), 220f,
                        new float[]{0f, 1f}, new Color[]{new Color(201, 160, 68, 46), new Color(201, 160, 68, 0)}));
                g2.fillRect(0, 0, getWidth(), 280);
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(256, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));

        // Marca
        JPanel marca = new JPanel(new BorderLayout(11, 0));
        marca.setOpaque(false);
        marca.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        marca.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        marca.add(new MarcaLogo(42), BorderLayout.WEST);

        JPanel marcaTexto = new JPanel();
        marcaTexto.setOpaque(false);
        marcaTexto.setLayout(new BoxLayout(marcaTexto, BoxLayout.Y_AXIS));
        JLabel lblLogo = new JLabel("HOT-MAN");
        lblLogo.setFont(Estilo.titulo(21f));
        lblLogo.setForeground(new Color(0xE4C171));
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblTag = new JLabel("GESTIÓN HOTELERA");
        lblTag.setFont(Estilo.negrita(9.2f));
        lblTag.setForeground(new Color(0x8DA2BD));
        lblTag.setAlignmentX(Component.LEFT_ALIGNMENT);
        marcaTexto.add(Box.createVerticalStrut(2));
        marcaTexto.add(lblLogo);
        marcaTexto.add(lblTag);
        marca.add(marcaTexto, BorderLayout.CENTER);
        sidebar.add(marca);
        sidebar.add(Box.createVerticalStrut(22));

        return sidebar;
    }

    private void agregarSeparadorSidebar(JPanel sidebar) {
        JPanel sep = new JPanel();
        sep.setBackground(new Color(255, 255, 255, 20));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setPreferredSize(new Dimension(10, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(16));
    }

    private JPanel crearTarjetaUsuarioSidebar() {
        Estilo.PanelRedondo card = new Estilo.PanelRedondo(new BorderLayout(10, 0), 14,
                new Color(255, 255, 255, 16), new Color(255, 255, 255, 28));
        card.setBorder(BorderFactory.createEmptyBorder(11, 11, 11, 11));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        card.setPreferredSize(new Dimension(224, 64));

        JComponent avatar = Estilo.avatar(usuarioLogueado.getNombre(), new Color(0xE2BE69), new Color(0xB88B2E), 38);
        JPanel avatarWrap = Estilo.transparente(new GridBagLayout());
        avatarWrap.add(avatar);
        card.add(avatarWrap, BorderLayout.WEST);

        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel nombre = new JLabel(usuarioLogueado.getNombre());
        nombre.setFont(Estilo.negrita(13f));
        nombre.setForeground(Color.WHITE);
        nombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel rol = new JLabel(usuarioLogueado.getRol().toUpperCase(new Locale("es", "MX")));
        rol.setFont(Estilo.negrita(9.5f));
        rol.setForeground(new Color(0xE2BE69));
        rol.setAlignmentX(Component.LEFT_ALIGNMENT);
        textos.add(Box.createVerticalStrut(4));
        textos.add(nombre);
        textos.add(Box.createVerticalStrut(2));
        textos.add(rol);
        card.add(textos, BorderLayout.CENTER);
        return card;
    }

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Estilo.SUPERFICIE);
        header.setPreferredSize(new Dimension(0, 76));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.BORDE),
                BorderFactory.createEmptyBorder(0, 28, 0, 28)));

        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));

        lblModuloActual = new JLabel("Principal");
        lblModuloActual.setFont(Estilo.titulo(21f));
        lblModuloActual.setForeground(Estilo.TEXTO);
        lblModuloActual.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblModuloSub = new JLabel("Panorama general del hotel");
        lblModuloSub.setFont(Estilo.regular(12.5f));
        lblModuloSub.setForeground(Estilo.MUTED);
        lblModuloSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        titulos.add(Box.createVerticalGlue());
        titulos.add(lblModuloActual);
        titulos.add(Box.createVerticalStrut(3));
        titulos.add(lblModuloSub);
        titulos.add(Box.createVerticalGlue());
        header.add(titulos, BorderLayout.WEST);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        acciones.setOpaque(false);

        String hoy = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE d MMM yyyy", new Locale("es", "MX")));
        if (hoy.length() > 0) {
            hoy = Character.toUpperCase(hoy.charAt(0)) + hoy.substring(1);
        }
        hoy = hoy.replace(".", "");
        JLabel lblFecha = new JLabel(hoy);
        lblFecha.setFont(Estilo.negrita(12f));
        lblFecha.setForeground(Estilo.TEXTO_2);
        lblFecha.setIcon(Estilo.icono("reserva", 16, Estilo.GOLD));
        lblFecha.setIconTextGap(8);
        Estilo.PanelRedondo fechaChip = new Estilo.PanelRedondo(new BorderLayout(), 22, Estilo.SUPERFICIE_2, Estilo.BORDE);
        fechaChip.setBorder(BorderFactory.createEmptyBorder(7, 13, 7, 13));
        fechaChip.add(lblFecha, BorderLayout.CENTER);
        acciones.add(fechaChip);

        Estilo.PanelRedondo usuarioChip = new Estilo.PanelRedondo(new BorderLayout(9, 0), 22,
                Estilo.SUPERFICIE, Estilo.BORDE);
        usuarioChip.setBorder(BorderFactory.createEmptyBorder(5, 6, 5, 14));
        usuarioChip.add(Estilo.avatar(usuarioLogueado.getNombre(), new Color(0x2D4A73), new Color(0x16283F), 32), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        JLabel lblNombre = new JLabel(usuarioLogueado.getNombre());
        lblNombre.setFont(Estilo.negrita(12.5f));
        lblNombre.setForeground(Estilo.TEXTO);
        lblNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblRol = new JLabel(usuarioLogueado.getRol());
        lblRol.setFont(Estilo.regular(11f));
        lblRol.setForeground(Estilo.MUTED);
        lblRol.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.add(Box.createVerticalStrut(4));
        info.add(lblNombre);
        info.add(Box.createVerticalStrut(1));
        info.add(lblRol);
        usuarioChip.add(info, BorderLayout.CENTER);
        acciones.add(usuarioChip);

        header.add(acciones, BorderLayout.EAST);
        return header;
    }

    private void registrarModulo(String nombre, String subtitulo, JPanel panel) {
        panelContenido.add(panel, nombre);
        subtitulos.put(nombre, subtitulo);
    }

    private void agregarBotonMenu(JPanel sidebar, String texto, String cardName, String icono, String subtitulo) {
        BotonMenu btn = new BotonMenu(texto, icono, false);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> mostrarModulo(cardName));
        botonesMenu.add(btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(4));
    }

    /** Cambia el módulo visible y sincroniza el encabezado y el menú lateral. */
    void mostrarModulo(String cardName) {
        cardLayout.show(panelContenido, cardName);
        lblModuloActual.setText(tituloModulo(cardName));
        lblModuloSub.setText(subtitulos.getOrDefault(cardName, ""));
        for (BotonMenu b : botonesMenu) {
            b.setActivo(cardName.equals(b.getCardName()));
        }
    }

    private String tituloModulo(String cardName) {
        switch (cardName) {
            case "Clientes":
                return "Huéspedes";
            case "Usuarios":
                return "Personal / Usuarios";
            case "Reportes":
                return "Reportes / Historial";
            default:
                return cardName;
        }
    }

    /** Marca geométrica de la marca: rombo dorado con una H. */
    private static class MarcaLogo extends JComponent {
        private final int tam;

        MarcaLogo(int tam) {
            this.tam = tam;
            Dimension d = new Dimension(tam, tam);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0xE9C97B), w, h, new Color(0xB78A2C)));
            g2.fillRoundRect(0, 0, w, h, 13, 13);
            g2.setColor(new Color(0x0F1B2D));
            g2.setFont(Estilo.titulo(Math.round(h * 0.52f)));
            FontMetrics fm = g2.getFontMetrics();
            String letra = "H";
            int tx = (w - fm.stringWidth(letra)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(letra, tx, ty);
            g2.dispose();
        }
    }

    /** Botón del menú lateral con icono vectorial y estado activo. */
    static class BotonMenu extends JButton {
        private final String cardName;
        private final String tipoIcono;
        private final boolean peligro;
        private boolean activo;

        BotonMenu(String texto, String icono, boolean peligro) {
            super(texto);
            this.cardName = texto;
            this.tipoIcono = icono;
            this.peligro = peligro;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setPreferredSize(new Dimension(220, 46));
        }

        String getCardName() {
            return cardName;
        }

        void setActivo(boolean activo) {
            this.activo = activo;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean hover = getModel().isRollover();
            if (activo) {
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
                g2.setColor(new Color(0xE2BE69));
                g2.fillRoundRect(0, 11, 4, h - 22, 4, 4);
            } else if (hover) {
                g2.setColor(new Color(255, 255, 255, 10));
                g2.fillRoundRect(0, 0, w, h, 12, 12);
            }
            Color colorIcono = activo ? new Color(0xE2BE69) : new Color(0x8FA3BE);
            if (peligro) {
                colorIcono = hover ? new Color(0xFCA5A5) : new Color(0xD89B9B);
            }
            new Estilo.Icono(tipoIcono, 19, colorIcono).paintIcon(this, g2, 15, (h - 19) / 2);

            g2.setFont(activo ? Estilo.negrita(13.5f) : Estilo.regular(13.5f));
            Color colorTexto = activo ? Color.WHITE : new Color(0xC6D2E2);
            if (peligro) {
                colorTexto = hover ? new Color(0xFCA5A5) : new Color(0xDDA9A9);
            }
            g2.setColor(colorTexto);
            FontMetrics fm = g2.getFontMetrics();
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), 46, ty);
            g2.dispose();
        }
    }
}
