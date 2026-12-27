/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author deadpooy
 */

import dao.ClienteDAO;
import modelo.Cliente;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class Clientes extends JPanel {

    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;
    private ClienteDAO clienteDAO;
    private List<Cliente> listaInterna;
    private JTextField txtBuscar;
    private JLabel lblConteo;

    public Clientes() {
        clienteDAO = new ClienteDAO();
        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // Cabecera de página
        JPanel topPanel = new JPanel(new BorderLayout(15, 0));
        topPanel.setOpaque(false);
        topPanel.add(Estilo.encabezado("Huéspedes",
                "Directorio de clientes registrados; busca por nombre o número de teléfono."), BorderLayout.WEST);

        JButton btnNuevo = Estilo.dorado("+   Nuevo huésped", 176, 42);
        btnNuevo.addActionListener(e -> {
            CrearCliente dialog = new CrearCliente((Frame) SwingUtilities.getWindowAncestor(this));
            dialog.setVisible(true);
            cargarClientes();
        });
        JPanel nuevoWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        nuevoWrap.setOpaque(false);
        nuevoWrap.add(btnNuevo);
        topPanel.add(nuevoWrap, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Tarjeta con buscador + tabla
        Estilo.PanelRedondo mainCard = Estilo.tarjeta(new BorderLayout(0, 10), 16, 18);

        JPanel barra = new JPanel(new BorderLayout(12, 0));
        barra.setOpaque(false);
        JPanel filtrosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtrosPanel.setOpaque(false);
        filtrosPanel.add(Estilo.etiqueta("Buscar"));

        txtBuscar = new JTextField(22);
        Estilo.campo(txtBuscar);
        txtBuscar.setPreferredSize(new Dimension(300, 38));
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { cargarClientes(); }
            @Override
            public void removeUpdate(DocumentEvent e) { cargarClientes(); }
            @Override
            public void changedUpdate(DocumentEvent e) { cargarClientes(); }
        });
        filtrosPanel.add(txtBuscar);
        barra.add(filtrosPanel, BorderLayout.WEST);

        lblConteo = new JLabel("");
        lblConteo.setFont(Estilo.negrita(12f));
        lblConteo.setForeground(Estilo.MUTED);
        JPanel conteoWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        conteoWrap.setOpaque(false);
        conteoWrap.add(lblConteo);
        barra.add(conteoWrap, BorderLayout.EAST);
        mainCard.add(barra, BorderLayout.NORTH);

        // Columnas limpias sin ID Cliente expuesto
        String[] columnas = {"N°", "Nombre completo", "Teléfono"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaClientes = new JTable(modeloTabla);
        Estilo.estilizarTabla(tablaClientes, new int[]{
            SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT
        });
        tablaClientes.getColumnModel().getColumn(0).setPreferredWidth(60);
        tablaClientes.getColumnModel().getColumn(1).setPreferredWidth(520);
        tablaClientes.getColumnModel().getColumn(2).setPreferredWidth(240);

        JScrollPane scroll = new JScrollPane(tablaClientes);
        Estilo.estilizarScroll(scroll);
        mainCard.add(scroll, BorderLayout.CENTER);
        add(mainCard, BorderLayout.CENTER);

        cargarClientes();
    }

    private void cargarClientes() {
        modeloTabla.setRowCount(0);

        listaInterna = clienteDAO.obtenerTodos();
        String busqueda = txtBuscar.getText().trim().toLowerCase();

        int index = 1;
        for (Cliente c : listaInterna) {
            if (!busqueda.isEmpty()) {
                boolean coincideNombre = c.getNomCliente().toLowerCase().contains(busqueda);
                boolean coincideTelefono = c.getNumCliente().toLowerCase().contains(busqueda);
                if (!coincideNombre && !coincideTelefono) {
                    continue;
                }
            }

            Object[] fila = {
                index,
                c.getNomCliente(),
                c.getNumCliente()
            };
            modeloTabla.addRow(fila);
            index++;
        }
        if (lblConteo != null) {
            int mostrados = index - 1;
            int total = listaInterna != null ? listaInterna.size() : 0;
            lblConteo.setText(mostrados + " de " + total + (total == 1 ? " huésped" : " huéspedes"));
        }
    }
}
