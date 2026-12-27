/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package vista;

/**
 *
 * @author deadpooy
 */

import dao.ReservacionDAO;
import modelo.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class Reservaciones extends JPanel {

    private JTable tablaReservas;
    private DefaultTableModel modeloTabla;
    private ReservacionDAO reservacionDAO;
    private List<String[]> registrosActuales;
    private JLabel lblConteo;

    public Reservaciones(Usuario usuario) {
        // 1. Inicializar el DAO e interfaz básica
        this.reservacionDAO = new ReservacionDAO();

        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // 2. CONSTRUIR EL MODELO Y LAS COLUMNAS PRIMERO (Crítico para evitar NullPointerException)
        String[] columnas = {"N°", "Huésped", "Habitación", "Tipo", "Inicio", "Fin", "Horas", "Total", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaReservas = new JTable(modeloTabla);
        Estilo.estilizarTabla(tablaReservas, new int[]{
            SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.LEFT,
            SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.RIGHT, SwingConstants.LEFT
        });
        Estilo.pildora(tablaReservas, 8, "estado");
        int[] anchos = {46, 220, 90, 96, 132, 132, 64, 104, 104};
        for (int i = 0; i < anchos.length; i++) {
            tablaReservas.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        // 3. Encabezado de la página
        JPanel topPanel = new JPanel(new BorderLayout(15, 0));
        topPanel.setOpaque(false);

        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        JPanel filaTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filaTitulo.setOpaque(false);
        JLabel titulo = Estilo.titulo("Reservaciones activas");
        filaTitulo.add(titulo);
        lblConteo = Estilo.pildora("0", new Color(0x8A6A1F), Estilo.GOLD_SUAVE);
        filaTitulo.add(Box.createHorizontalStrut(10));
        filaTitulo.add(lblConteo);
        filaTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel subtitulo = Estilo.subtitulo("Estancias en curso; puedes registrar una nueva o cancelar una seleccionada.");
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        titulos.add(filaTitulo);
        titulos.add(Box.createVerticalStrut(4));
        titulos.add(subtitulo);
        topPanel.add(titulos, BorderLayout.WEST);

        JButton btnNueva = Estilo.dorado("+   Nueva reservación", 196, 42);
        btnNueva.addActionListener(e -> {
            CrearReservacion dialog = new CrearReservacion((Frame) SwingUtilities.getWindowAncestor(this));
            dialog.setVisible(true);
            cargarDatos();
        });
        JPanel accionWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        accionWrap.setOpaque(false);
        accionWrap.add(btnNueva);
        topPanel.add(accionWrap, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 4. Tarjeta central contenedora de la tabla
        Estilo.PanelRedondo tableCard = Estilo.tarjeta(new BorderLayout(), 16, 18);

        JScrollPane scroll = new JScrollPane(tablaReservas);
        Estilo.estilizarScroll(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        // 5. Pie de la tarjeta con botones de acción
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JLabel lblHint = new JLabel("Selecciona una fila de la tabla para habilitar la cancelación.");
        lblHint.setFont(Estilo.regular(12f));
        lblHint.setForeground(Estilo.MUTED);
        bottomPanel.add(lblHint, BorderLayout.WEST);

        JButton btnCancelar = Estilo.peligro("Cancelar reserva seleccionada", 240, 38);
        btnCancelar.addActionListener(e -> cancelarReserva());
        JPanel cancelarWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        cancelarWrap.setOpaque(false);
        cancelarWrap.add(btnCancelar);
        bottomPanel.add(cancelarWrap, BorderLayout.EAST);

        tableCard.add(bottomPanel, BorderLayout.SOUTH);
        add(tableCard, BorderLayout.CENTER);

        cargarDatos();
    }

    public void cargarDatos() {
        // Validación de seguridad para que la app no colapse si se invoca antes de tiempo
        if (modeloTabla == null) {
            return;
        }

        modeloTabla.setRowCount(0);
        registrosActuales = reservacionDAO.obtenerVistaTabla("Activa");

        if (registrosActuales != null) {
            for (String[] fila : registrosActuales) {
                Object[] filaVisual = {
                    fila[0], fila[1], fila[2], fila[3],
                    Estilo.fechaCorta(fila[4]), Estilo.fechaCorta(fila[5]),
                    Estilo.horas(fila[6]), Estilo.dinero(fila[7]), fila[8]
                };
                modeloTabla.addRow(filaVisual);
            }
        }
        if (lblConteo != null) {
            int n = registrosActuales != null ? registrosActuales.size() : 0;
            lblConteo.setText(n + (n == 1 ? " activa" : " activas"));
        }

        revalidate();
        repaint();
    }

    private void cancelarReserva() {
        int filaSeleccionada = tablaReservas.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una reservación de la lista.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idReal = Integer.parseInt(registrosActuales.get(filaSeleccionada)[9]);
        String huesped = modeloTabla.getValueAt(filaSeleccionada, 1).toString();

        int conf = JOptionPane.showConfirmDialog(this, "¿Seguro de cancelar la reservación de " + huesped + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            if (reservacionDAO.cancelar(idReal)) {
                JOptionPane.showMessageDialog(this, "Reservación cancelada correctamente.");
                cargarDatos();
            }
        }
    }
}
