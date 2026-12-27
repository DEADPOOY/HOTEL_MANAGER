/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author deadpooy
 */

import dao.UsuarioDAO;
import modelo.Usuario;
import javax.swing.*;
import java.awt.*;

public class InicioSesion extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private UsuarioDAO usuarioDAO;

    public InicioSesion() {
        usuarioDAO = new UsuarioDAO();

        setTitle("HOT-MAN · Inicio de sesión");
        setSize(920, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(Estilo.SUPERFICIE);
        setLayout(new BorderLayout());

        add(crearPanelMarca(), BorderLayout.WEST);
        add(crearPanelFormulario(), BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------
    // Panel izquierdo: identidad de la marca
    // ------------------------------------------------------------------
    private JPanel crearPanelMarca() {
        JPanel marca = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x101E33), getWidth(), getHeight(), new Color(0x1D3454)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Anillos decorativos dorados
                g2.setColor(new Color(201, 160, 68, 42));
                g2.setStroke(new BasicStroke(26f));
                g2.drawOval(getWidth() - 180, getHeight() - 200, 300, 300);
                g2.setColor(new Color(255, 255, 255, 14));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(getWidth() - 120, getHeight() - 260, 240, 240);
                g2.setColor(new Color(201, 160, 68, 120));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(-70, 250, 150, 150);
                g2.dispose();
            }
        };
        marca.setPreferredSize(new Dimension(400, 0));
        marca.setLayout(new BoxLayout(marca, BoxLayout.Y_AXIS));
        marca.setBorder(BorderFactory.createEmptyBorder(40, 42, 28, 36));

        // Logotipo
        JPanel logoRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logoRow.setOpaque(false);
        logoRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        logoRow.add(new MarcaLogo(46));
        JLabel lblLogo = new JLabel("HOT-MAN");
        lblLogo.setFont(Estilo.titulo(26f));
        lblLogo.setForeground(new Color(0xE4C171));
        lblLogo.setBorder(BorderFactory.createEmptyBorder(0, 12, 5, 0));
        logoRow.add(lblLogo);
        marca.add(logoRow);
        marca.add(Box.createVerticalStrut(48));

        JLabel titular = new JLabel("<html>Cada habitación,<br>cada reserva,<br><span style='color:#E2BE69'>en su lugar.</span></html>");
        titular.setFont(Estilo.titulo(31f));
        titular.setForeground(Color.WHITE);
        titular.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.add(titular);
        marca.add(Box.createVerticalStrut(16));

        JLabel parrafo = new JLabel("<html><div style='width:280px'>Sistema de gestión hotelera para recepción, administración y análisis de ingresos, con control de habitaciones en tiempo real.</div></html>");
        parrafo.setFont(Estilo.regular(13f));
        parrafo.setForeground(new Color(0xC3CFDF));
        parrafo.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.add(parrafo);
        marca.add(Box.createVerticalGlue());

        marca.add(feature("Reservaciones y habitaciones en tiempo real"));
        marca.add(Box.createVerticalStrut(12));
        marca.add(feature("Roles: administrador, recepcionista y analista"));
        marca.add(Box.createVerticalStrut(12));
        marca.add(feature("Historial, reportes y exportación a CSV"));
        marca.add(Box.createVerticalGlue());

        JLabel pie = new JLabel("HOT-MAN · Proyecto escolar · 2026");
        pie.setFont(Estilo.regular(11f));
        pie.setForeground(new Color(0x8197B4));
        pie.setAlignmentX(Component.LEFT_ALIGNMENT);
        marca.add(pie);
        return marca;
    }

    private JPanel feature(String texto) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        Estilo.PanelRedondo punto = new Estilo.PanelRedondo(new GridBagLayout(), 16, new Color(201, 160, 68, 38), new Color(201, 160, 68, 90));
        Dimension d = new Dimension(24, 24);
        punto.setPreferredSize(d);
        punto.setMinimumSize(d);
        punto.setMaximumSize(d);
        JLabel check = new JLabel(Estilo.icono("check", 13, new Color(0xE2BE69)));
        punto.add(check);
        p.add(punto);
        JLabel l = new JLabel(texto);
        l.setFont(Estilo.regular(12.5f));
        l.setForeground(new Color(0xD5DEEA));
        l.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        p.add(l);
        return p;
    }

    // ------------------------------------------------------------------
    // Panel derecho: formulario
    // ------------------------------------------------------------------
    private JPanel crearPanelFormulario() {
        JPanel form = new JPanel();
        form.setBackground(Estilo.SUPERFICIE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(58, 54, 40, 54));

        JLabel eyebrow = new JLabel("BIENVENIDO");
        eyebrow.setFont(Estilo.negrita(10.5f));
        eyebrow.setForeground(Estilo.GOLD);
        eyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(eyebrow);
        form.add(Box.createVerticalStrut(6));

        JLabel titulo = new JLabel("Inicia sesión");
        titulo.setFont(Estilo.titulo(28f));
        titulo.setForeground(Estilo.TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(titulo);
        form.add(Box.createVerticalStrut(6));

        JLabel sub = new JLabel("<html>Ingresa tus credenciales para acceder al panel del hotel.</html>");
        sub.setFont(Estilo.regular(13f));
        sub.setForeground(Estilo.MUTED);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(26));

        // Usuario
        JLabel lblUser = Estilo.etiqueta("Nombre de usuario");
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblUser);
        form.add(Box.createVerticalStrut(6));
        txtUsuario = new JTextField();
        Estilo.campo(txtUsuario);
        txtUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtUsuario.setPreferredSize(new Dimension(300, 42));
        form.add(txtUsuario);
        form.add(Box.createVerticalStrut(14));

        // Contraseña
        JLabel lblPass = Estilo.etiqueta("Contraseña");
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblPass);
        form.add(Box.createVerticalStrut(6));
        txtContrasena = new JPasswordField();
        Estilo.campo(txtContrasena);
        txtContrasena.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtContrasena.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        txtContrasena.setPreferredSize(new Dimension(300, 42));
        form.add(txtContrasena);
        form.add(Box.createVerticalStrut(24));

        // Botón Ingresar (ocupa todo el ancho)
        JButton btnIngresar = Estilo.dorado("Iniciar sesión", 300, 46);
        btnIngresar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnIngresar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnIngresar.setFont(Estilo.negrita(14f));
        btnIngresar.addActionListener(e -> ejecutarLogin());
        form.add(btnIngresar);
        form.add(Box.createVerticalStrut(20));

        // Aviso de primer ingreso
        Estilo.PanelRedondo aviso = new Estilo.PanelRedondo(new BorderLayout(10, 0), 12, Estilo.SUPERFICIE_2, Estilo.BORDE);
        aviso.setBorder(BorderFactory.createEmptyBorder(11, 13, 11, 13));
        aviso.setAlignmentX(Component.LEFT_ALIGNMENT);
        aviso.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        aviso.add(new JLabel(Estilo.icono("llave", 18, Estilo.GOLD)), BorderLayout.WEST);
        JLabel lblAviso = new JLabel("<html>Si es tu primer ingreso, el sistema te pedirá<br>crear una nueva contraseña.</html>");
        lblAviso.setFont(Estilo.regular(11.5f));
        lblAviso.setForeground(Estilo.TEXTO_2);
        aviso.add(lblAviso, BorderLayout.CENTER);
        form.add(aviso);
        form.add(Box.createVerticalGlue());

        txtUsuario.addActionListener(e -> txtContrasena.requestFocusInWindow());
        txtContrasena.addActionListener(e -> ejecutarLogin());
        return form;
    }

    private void ejecutarLogin() {
        String nombre = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword()).trim();

        if (nombre.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor complete todos los campos.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Usuario user = usuarioDAO.login(nombre, contrasena);

        if (user != null) {
            if (user.getPrimerLogin() == 1) {
                // Forzar cambio de contraseña en primer ingreso
                String nueva = JOptionPane.showInputDialog(this, "Primer ingreso detectado. Ingrese su nueva contraseña:", "Cambio de Contraseña", JOptionPane.QUESTION_MESSAGE);
                if (nueva != null && !nueva.trim().isEmpty()) {
                    usuarioDAO.cambiarContrasena(user.getIdUsuario(), nueva.trim());
                    user.setPrimerLogin(0);
                    JOptionPane.showMessageDialog(this, "Contraseña actualizada con éxito. Ingrese de nuevo.");
                    txtContrasena.setText("");
                    return;
                } else {
                    JOptionPane.showMessageDialog(this, "Acción cancelada o inválida.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            dispose();
            // Abrir el contenedor principal inyectando el usuario autenticado para validar roles
            new MainFrame(user).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas. Intente de nuevo.", "Error de Autenticación", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Marca geométrica: cuadrado redondeado dorado con una H azul marino. */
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
            g2.fillRoundRect(0, 0, w, h, 14, 14);
            g2.setColor(new Color(0x0F1B2D));
            g2.setFont(Estilo.titulo(Math.round(h * 0.52f)));
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth("H")) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString("H", tx, ty);
            g2.dispose();
        }
    }
}
