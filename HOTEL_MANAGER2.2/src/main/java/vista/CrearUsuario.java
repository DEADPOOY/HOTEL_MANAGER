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

public class CrearUsuario extends JDialog {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JComboBox<String> cbRol;
    private UsuarioDAO usuarioDAO;

    public CrearUsuario(Frame padre) {
        super(padre, "Registrar Colaborador", true);
        usuarioDAO = new UsuarioDAO();
        Estilo.configurarDialogo(this, 450, 500);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Estilo.SUPERFICIE);

        add(Estilo.cabeceraDialogo("Registrar colaborador",
                "Crea una cuenta de acceso para el personal del hotel."), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setBackground(Estilo.SUPERFICIE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 8, 24));

        txtUser = new JTextField();
        Estilo.campo(txtUser);
        form.add(Estilo.campoConEtiqueta("Nombre de usuario (login)", txtUser));
        form.add(Box.createVerticalStrut(12));

        txtPass = new JPasswordField();
        Estilo.campo(txtPass);
        form.add(Estilo.campoConEtiqueta("Contraseña temporal", txtPass));
        form.add(Box.createVerticalStrut(12));

        cbRol = new JComboBox<>(new String[]{"Administrador", "Recepcionista", "Analista"});
        Estilo.combo(cbRol);
        form.add(Estilo.campoConEtiqueta("Rol del sistema", cbRol));
        form.add(Box.createVerticalStrut(12));

        Estilo.PanelRedondo aviso = new Estilo.PanelRedondo(new BorderLayout(10, 0), 12, Estilo.GOLD_SUAVE, new Color(0xEFE1C2));
        aviso.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        aviso.setAlignmentX(Component.LEFT_ALIGNMENT);
        aviso.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        JLabel lblAviso = new JLabel("<html>Al iniciar sesión por primera vez se pedirá cambiar la contraseña.</html>");
        lblAviso.setFont(Estilo.regular(11.5f));
        lblAviso.setForeground(new Color(0x7A5C16));
        aviso.add(lblAviso, BorderLayout.CENTER);
        form.add(aviso);

        add(form, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setBackground(Estilo.SUPERFICIE);
        acciones.setBorder(BorderFactory.createEmptyBorder(10, 24, 18, 24));
        JButton btnCancelar = Estilo.fantasma("Cancelar", 104, 40);
        JButton btnCrear = Estilo.dorado("Dar de alta", 140, 42);
        btnCancelar.addActionListener(e -> dispose());
        btnCrear.addActionListener(e -> {
            String u = txtUser.getText().trim();
            String c = new String(txtPass.getPassword()).trim();
            String r = (String) cbRol.getSelectedItem();

            if (u.isEmpty() || c.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete el usuario y la contraseña temporal.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Usuario nuevo = new Usuario(0, u, c, r, 1); // 1 indica primer_login activado para forzar cambio
            if (usuarioDAO.insertar(nuevo)) {
                JOptionPane.showMessageDialog(this, "Usuario registrado de manera exitosa.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo registrar el usuario. Verifique que el nombre no esté repetido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        acciones.add(btnCancelar);
        acciones.add(btnCrear);
        add(acciones, BorderLayout.SOUTH);
    }
}
