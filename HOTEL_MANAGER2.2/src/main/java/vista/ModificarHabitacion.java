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
import modelo.Habitacion;
import javax.swing.*;
import java.awt.*;

public class ModificarHabitacion extends JDialog {

    private JComboBox<String> cbEstado;
    private JButton btnGuardar, btnCancelar;
    private HabitacionDAO habitacionDAO;
    private Habitacion habitacionActual;

    public ModificarHabitacion(Frame parent, Habitacion h) {
        super(parent, "Gestionar Habitación " + h.getNumHabitacion(), true);
        this.habitacionActual = h;
        this.habitacionDAO = new HabitacionDAO();

        Estilo.configurarDialogo(this, 440, 470);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Estilo.SUPERFICIE);

        add(Estilo.cabeceraDialogo("Gestionar habitación",
                "Hab. " + h.getNumHabitacion() + " · " + h.getTipo()), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(Estilo.SUPERFICIE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(BorderFactory.createEmptyBorder(18, 24, 8, 24));

        // Ficha resumen de la habitación
        Estilo.PanelRedondo info = new Estilo.PanelRedondo(new GridLayout(4, 2, 12, 6), 14, Estilo.SUPERFICIE_2, Estilo.BORDE);
        info.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);
        info.setMaximumSize(new Dimension(Integer.MAX_VALUE, 138));
        info.setPreferredSize(new Dimension(360, 138));
        info.add(dato("Piso", String.valueOf(h.getPiso())));
        info.add(dato("Capacidad", h.getNumCapacidad() + (h.getNumCapacidad() == 1 ? " persona" : " personas")));
        info.add(dato("Precio por hora", Estilo.dinero(h.getPrecioHora())));
        info.add(dato("Estado actual", h.getEstado() == null ? "Disponible" : h.getEstado()));
        body.add(info);
        body.add(Box.createVerticalStrut(16));

        // Estados que usa tu BD actual: Disponible, Ocupada, Limpieza
        cbEstado = new JComboBox<>(new String[]{"Disponible", "Ocupada", "Limpieza", "Mantenimiento"});
        Estilo.combo(cbEstado);
        if (h.getEstado() != null) {
            cbEstado.setSelectedItem(h.getEstado().equalsIgnoreCase("Libre") ? "Disponible" : h.getEstado());
        }
        body.add(Estilo.campoConEtiqueta("Nuevo estado de la habitación", cbEstado));
        body.add(Box.createVerticalStrut(8));

        JLabel hint = new JLabel("<html>Disponible: lista para reservar · Ocupada: huésped en curso<br>Limpieza / Mantenimiento: fuera de servicio</html>");
        hint.setFont(Estilo.regular(11.5f));
        hint.setForeground(Estilo.MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(hint);

        add(body, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setBackground(Estilo.SUPERFICIE);
        acciones.setBorder(BorderFactory.createEmptyBorder(8, 24, 18, 24));

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        btnCancelar = Estilo.fantasma("Cancelar", 104, 40);
        btnGuardar = Estilo.dorado("Actualizar estado", 172, 42);

        btnGuardar.addActionListener(e -> {
            String nuevoEstado = cbEstado.getSelectedItem().toString();
            // Llama correctamente a HabitacionDAO
            boolean exito = habitacionDAO.actualizarEstadoManual(habitacionActual.getIdHabitacion(), nuevoEstado);
            if (exito) {
                JOptionPane.showMessageDialog(this, "Estado actualizado con éxito.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error al actualizar en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnCancelar.addActionListener(e -> dispose());
        botones.add(btnCancelar);
        botones.add(btnGuardar);
        acciones.add(botones, BorderLayout.EAST);
        add(acciones, BorderLayout.SOUTH);
    }

    private JPanel dato(String etiqueta, String valor) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l = new JLabel(etiqueta);
        l.setFont(Estilo.regular(12f));
        l.setForeground(Estilo.MUTED);
        JLabel v = new JLabel(valor);
        v.setFont(Estilo.negrita(12.5f));
        v.setForeground(Estilo.TEXTO);
        v.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(l, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }
}
