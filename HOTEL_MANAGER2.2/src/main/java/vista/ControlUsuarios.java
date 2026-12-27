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
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ControlUsuarios extends JPanel {

    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private UsuarioDAO usuarioDAO;
    private JLabel lblConteo;

    public ControlUsuarios() {
        usuarioDAO = new UsuarioDAO();

        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // Cabecera de página
        JPanel topPanel = new JPanel(new BorderLayout(15, 0));
        topPanel.setOpaque(false);
        topPanel.add(Estilo.encabezado("Personal / Usuarios",
                "Cuentas con acceso al sistema. Los usuarios nuevos cambian su contraseña en el primer ingreso."), BorderLayout.WEST);

        JButton btnNuevo = Estilo.dorado("+   Registrar usuario", 190, 42);
        btnNuevo.addActionListener(e -> {
            CrearUsuario dial = new CrearUsuario((Frame) SwingUtilities.getWindowAncestor(this));
            dial.setVisible(true);
            cargarDatos();
        });
        JPanel nuevoWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        nuevoWrap.setOpaque(false);
        nuevoWrap.add(btnNuevo);
        topPanel.add(nuevoWrap, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Card contenedora de la Tabla
        Estilo.PanelRedondo tableCard = Estilo.tarjeta(new BorderLayout(0, 10), 16, 18);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setOpaque(false);
        lblConteo = new JLabel("");
        lblConteo.setFont(Estilo.negrita(12f));
        lblConteo.setForeground(Estilo.MUTED);
        barra.add(lblConteo, BorderLayout.WEST);
        tableCard.add(barra, BorderLayout.NORTH);

        String[] columnas = {"ID Usuario", "Nombre de usuario", "Rol asignado", "Primer login"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaUsuarios = new JTable(modeloTabla);
        Estilo.estilizarTabla(tablaUsuarios, new int[]{
            SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.LEFT
        });
        Estilo.pildora(tablaUsuarios, 2, "rol");
        Estilo.pildora(tablaUsuarios, 3, "login");
        tablaUsuarios.getColumnModel().getColumn(0).setPreferredWidth(90);
        tablaUsuarios.getColumnModel().getColumn(1).setPreferredWidth(260);
        tablaUsuarios.getColumnModel().getColumn(2).setPreferredWidth(180);
        tablaUsuarios.getColumnModel().getColumn(3).setPreferredWidth(160);

        JScrollPane scroll = new JScrollPane(tablaUsuarios);
        Estilo.estilizarScroll(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        // Barra inferior para la eliminación de usuarios
        JPanel botPanel = new JPanel(new BorderLayout());
        botPanel.setOpaque(false);
        botPanel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JLabel lblHint = new JLabel("Selecciona un usuario para revocar su acceso al sistema.");
        lblHint.setFont(Estilo.regular(12f));
        lblHint.setForeground(Estilo.MUTED);
        botPanel.add(lblHint, BorderLayout.WEST);

        JButton btnEliminar = Estilo.peligro("Eliminar seleccionado", 196, 38);
        btnEliminar.addActionListener(e -> eliminarUsuario());
        JPanel eliminarWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        eliminarWrap.setOpaque(false);
        eliminarWrap.add(btnEliminar);
        botPanel.add(eliminarWrap, BorderLayout.EAST);

        tableCard.add(botPanel, BorderLayout.SOUTH);
        add(tableCard, BorderLayout.CENTER);

        cargarDatos();
    }

    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        List<Usuario> lista = usuarioDAO.obtenerTodos();
        for (Usuario u : lista) {
            modeloTabla.addRow(new Object[]{
                u.getIdUsuario(), u.getNombre(), u.getRol(), (u.getPrimerLogin() == 1 ? "Pendiente" : "Activo")
            });
        }
        if (lblConteo != null) {
            int n = lista != null ? lista.size() : 0;
            lblConteo.setText(n + (n == 1 ? " usuario registrado" : " usuarios registrados"));
        }
    }

    private void eliminarUsuario() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar un usuario de la lista.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        String nombre = (String) modeloTabla.getValueAt(fila, 1);

        int conf = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar al usuario '" + nombre + "'?", "Confirmar acción", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            if (usuarioDAO.eliminar(id)) {
                JOptionPane.showMessageDialog(this, "Usuario revocado correctamente.");
                cargarDatos();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo eliminar el usuario seleccionado.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
