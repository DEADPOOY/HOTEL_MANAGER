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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class Personal extends JPanel {

    private static final String TODOS_LOS_ROLES = "Todos los roles";

    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;
    private UsuarioDAO usuarioDAO;
    private List<Usuario> listaInterna;
    private JTextField txtBuscar;
    private JComboBox<String> cbFiltroRol;
    private JLabel lblConteo;

    public Personal() {
        usuarioDAO = new UsuarioDAO();
        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        add(Estilo.encabezado("Personal",
                "Consulta el equipo registrado y filtra las cuentas por rol de acceso."), BorderLayout.NORTH);

        Estilo.PanelRedondo mainCard = Estilo.tarjeta(new BorderLayout(0, 10), 16, 18);

        JPanel filtrosPanel = new JPanel(new BorderLayout(12, 0));
        filtrosPanel.setOpaque(false);

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izq.setOpaque(false);
        izq.add(Estilo.etiqueta("Buscar"));
        txtBuscar = new JTextField(16);
        Estilo.campo(txtBuscar);
        txtBuscar.setPreferredSize(new Dimension(230, 38));
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { cargarUsuarios(); }
            @Override
            public void removeUpdate(DocumentEvent e) { cargarUsuarios(); }
            @Override
            public void changedUpdate(DocumentEvent e) { cargarUsuarios(); }
        });
        izq.add(txtBuscar);

        JLabel lblRol = Estilo.etiqueta("Rol");
        lblRol.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        izq.add(lblRol);

        cbFiltroRol = new JComboBox<>(new String[]{
                TODOS_LOS_ROLES, "Administrador", "Recepcionista", "Analista"
        });
        Estilo.combo(cbFiltroRol);
        cbFiltroRol.setPreferredSize(new Dimension(172, 38));
        cbFiltroRol.addActionListener(e -> cargarUsuarios());
        izq.add(cbFiltroRol);
        filtrosPanel.add(izq, BorderLayout.WEST);

        lblConteo = new JLabel("");
        lblConteo.setFont(Estilo.negrita(12f));
        lblConteo.setForeground(Estilo.MUTED);
        JPanel conteoWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        conteoWrap.setOpaque(false);
        conteoWrap.add(lblConteo);
        filtrosPanel.add(conteoWrap, BorderLayout.EAST);
        mainCard.add(filtrosPanel, BorderLayout.NORTH);

        String[] columnas = {"N°", "Nombre de usuario", "Rol de acceso", "Estado operativo"};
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
        tablaUsuarios.getColumnModel().getColumn(0).setPreferredWidth(60);
        tablaUsuarios.getColumnModel().getColumn(1).setPreferredWidth(300);
        tablaUsuarios.getColumnModel().getColumn(2).setPreferredWidth(200);
        tablaUsuarios.getColumnModel().getColumn(3).setPreferredWidth(180);

        JScrollPane scroll = new JScrollPane(tablaUsuarios);
        Estilo.estilizarScroll(scroll);
        mainCard.add(scroll, BorderLayout.CENTER);
        add(mainCard, BorderLayout.CENTER);

        cargarUsuarios();
    }

    private void cargarUsuarios() {
        modeloTabla.setRowCount(0);
        listaInterna = usuarioDAO.obtenerTodos();

        String busqueda = txtBuscar.getText().trim().toLowerCase();
        String rolSeleccionado = cbFiltroRol.getSelectedItem() != null
                ? cbFiltroRol.getSelectedItem().toString()
                : TODOS_LOS_ROLES;

        int index = 1;
        for (Usuario u : listaInterna) {
            if (!busqueda.isEmpty() && !u.getNombre().toLowerCase().contains(busqueda)) {
                continue;
            }
            if (!rolSeleccionado.equals(TODOS_LOS_ROLES)
                    && !u.getRol().equalsIgnoreCase(rolSeleccionado)) {
                continue;
            }

            Object[] fila = {
                index,
                u.getNombre(),
                u.getRol(),
                u.getPrimerLogin() == 1 ? "Pendiente" : "Activo"
            };
            modeloTabla.addRow(fila);
            index++;
        }
        if (lblConteo != null) {
            int mostrados = index - 1;
            int total = listaInterna != null ? listaInterna.size() : 0;
            lblConteo.setText(mostrados + " de " + total + (total == 1 ? " usuario" : " usuarios"));
        }
    }
}
