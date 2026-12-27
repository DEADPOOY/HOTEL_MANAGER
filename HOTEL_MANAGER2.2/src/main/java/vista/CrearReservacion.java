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
import dao.ClienteDAO;
import dao.HabitacionDAO;
import modelo.Reservacion;
import modelo.Cliente;
import modelo.Habitacion;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.Date;
import java.util.List;

public class CrearReservacion extends JDialog {

    private JComboBox<Cliente> comboClientes;
    private JComboBox<Habitacion> comboHabitaciones;
    private JTextField txtHoras;
    private JLabel lblTotal;
    private JLabel lblDetalleTotal;

    private ReservacionDAO reservacionDAO;
    private ClienteDAO clienteDAO;
    private HabitacionDAO habitacionDAO;

    public CrearReservacion(Frame padre) {
        super(padre, "Nueva Reservación - HOTEL MANAGER", true);
        reservacionDAO = new ReservacionDAO();
        clienteDAO = new ClienteDAO();
        habitacionDAO = new HabitacionDAO();

        Estilo.configurarDialogo(this, 476, 580);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Estilo.SUPERFICIE);

        add(Estilo.cabeceraDialogo("Nueva reservación",
                "Registra la estancia de un huésped en una habitación disponible."), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setBackground(Estilo.SUPERFICIE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 6, 24));

        // 1. Desplegable de Clientes
        comboClientes = new JComboBox<>();
        llenarComboClientes();
        Estilo.combo(comboClientes);
        form.add(Estilo.campoConEtiqueta("Huésped", comboClientes));
        form.add(Box.createVerticalStrut(12));

        // 2. Desplegable de Habitaciones
        comboHabitaciones = new JComboBox<>();
        llenarComboHabitaciones();
        Estilo.combo(comboHabitaciones);
        form.add(Estilo.campoConEtiqueta("Habitación disponible", comboHabitaciones));
        form.add(Box.createVerticalStrut(12));

        // 3. Campo de Horas
        txtHoras = new JTextField();
        Estilo.campo(txtHoras);
        form.add(Estilo.campoConEtiqueta("Periodo de estadía (horas)", txtHoras));
        form.add(Box.createVerticalStrut(8));

        // Accesos rápidos de duración
        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblRapido = new JLabel("Duración rápida:");
        lblRapido.setFont(Estilo.regular(11.5f));
        lblRapido.setForeground(Estilo.MUTED);
        chips.add(lblRapido);
        for (String h : new String[]{"2", "4", "6", "8"}) {
            JButton chip = Estilo.fantasma(h + " h", 52, 28);
            chip.setFont(Estilo.negrita(11.5f));
            chip.addActionListener(e -> txtHoras.setText(h));
            chips.add(chip);
        }
        form.add(chips);
        form.add(Box.createVerticalStrut(12));

        // Resumen en vivo
        Estilo.PanelRedondo resumen = new Estilo.PanelRedondo(new BorderLayout(12, 0), 14, Estilo.NAVY, null);
        resumen.setBorder(BorderFactory.createEmptyBorder(13, 16, 13, 16));
        resumen.setAlignmentX(Component.LEFT_ALIGNMENT);
        resumen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        lblDetalleTotal = new JLabel("Selecciona huésped, habitación y horas");
        lblDetalleTotal.setFont(Estilo.regular(11.5f));
        lblDetalleTotal.setForeground(new Color(0xB9C7D9));
        resumen.add(lblDetalleTotal, BorderLayout.CENTER);
        lblTotal = new JLabel("$0.00");
        lblTotal.setFont(Estilo.titulo(22f));
        lblTotal.setForeground(new Color(0xE2BE69));
        resumen.add(lblTotal, BorderLayout.EAST);
        form.add(resumen);

        add(form, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setBackground(Estilo.SUPERFICIE);
        acciones.setBorder(BorderFactory.createEmptyBorder(10, 24, 18, 24));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        JButton btnCancelar = Estilo.fantasma("Cancelar", 104, 40);
        JButton btnGuardar = Estilo.dorado("Confirmar reservación", 196, 42);
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> guardarReservacion());
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        acciones.add(botones, BorderLayout.EAST);
        add(acciones, BorderLayout.SOUTH);

        comboClientes.addActionListener(e -> actualizarResumen());
        comboHabitaciones.addActionListener(e -> actualizarResumen());
        txtHoras.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { actualizarResumen(); }
            @Override
            public void removeUpdate(DocumentEvent e) { actualizarResumen(); }
            @Override
            public void changedUpdate(DocumentEvent e) { actualizarResumen(); }
        });
        actualizarResumen();
    }

    private void actualizarResumen() {
        if (lblTotal == null || lblDetalleTotal == null) {
            return;
        }
        Habitacion h = (Habitacion) comboHabitaciones.getSelectedItem();
        Cliente c = (Cliente) comboClientes.getSelectedItem();
        if (h == null) {
            lblTotal.setText("$0.00");
            lblDetalleTotal.setText("No hay habitaciones disponibles");
            return;
        }
        String texto = txtHoras.getText().trim();
        double horas;
        try {
            horas = texto.isEmpty() ? 0 : Double.parseDouble(texto);
        } catch (NumberFormatException ex) {
            lblTotal.setText("$0.00");
            lblDetalleTotal.setText("Ingresa un número válido de horas");
            return;
        }
        if (horas <= 0) {
            lblTotal.setText("$0.00");
            lblDetalleTotal.setText("Hab. " + h.getNumHabitacion() + " · " + Estilo.dinero(h.getPrecioHora()) + " por hora");
            return;
        }
        lblTotal.setText(Estilo.dinero(horas * h.getPrecioHora()));
        lblDetalleTotal.setText("Hab. " + h.getNumHabitacion() + " · " + Estilo.horas(horas)
                + " × " + Estilo.dinero(h.getPrecioHora()) + " /h");
    }

    private void llenarComboClientes() {
        try {
            List<Cliente> clientes = clienteDAO.obtenerTodos();
            for (Cliente c : clientes) {
                comboClientes.addItem(c);
            }
        } catch (Exception e) {
            System.out.println("Error al cargar clientes en combo");
        }
    }

    private void llenarComboHabitaciones() {
        try {
            List<Habitacion> habitaciones = habitacionDAO.obtenerPorEstado("Disponible");
            for (Habitacion h : habitaciones) {
                comboHabitaciones.addItem(h);
            }
        } catch (Exception e) {
            System.out.println("Error al cargar habitaciones en combo");
        }
    }

    private void guardarReservacion() {
        try {
            Cliente clienteSeleccionado = (Cliente) comboClientes.getSelectedItem();
            Habitacion habSeleccionada = (Habitacion) comboHabitaciones.getSelectedItem();

            if (clienteSeleccionado == null || habSeleccionada == null) {
                JOptionPane.showMessageDialog(this, "Debe seleccionar un huésped y una habitación válida.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String textoHoras = txtHoras.getText().trim();
            if (textoHoras.isEmpty()) {
                JOptionPane.showMessageDialog(this, "El campo de horas no puede estar vacío.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double horas = Double.parseDouble(textoHoras);
            if (horas <= 0) {
                JOptionPane.showMessageDialog(this, "El periodo de estadía debe ser mayor a cero.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Date ahora = new Date();
            long finMs = ahora.getTime() + (long) (horas * 3600000);
            Date fechaFin = new Date(finMs);
            double total = horas * habSeleccionada.getPrecioHora();

            Reservacion r = new Reservacion(0, clienteSeleccionado.getIdCliente(), habSeleccionada.getIdHabitacion(), ahora, ahora, fechaFin, horas, total, "Activa");

            if (reservacionDAO.insertar(r)) {
                // Ajusta este método de tu HabitacionDAO si se llama diferente en tu proyecto (ej: actualizarEstado)
                habitacionDAO.cambiarEstado(habSeleccionada.getIdHabitacion(), "Ocupada");
                JOptionPane.showMessageDialog(this, "Reservación creada con éxito.\nMonto total a liquidar: " + Estilo.dinero(total));
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "La base de datos rechazó la inserción del registro.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese un valor numérico válido (ej: 12 o 4.5) en las horas.", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            System.out.println("[CRITICAL] Error al guardar reservación: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
