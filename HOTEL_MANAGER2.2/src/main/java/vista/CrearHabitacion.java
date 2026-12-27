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

public class CrearHabitacion extends JDialog {
    private JTextField txtNum, txtPiso, txtPrecio, txtCap;
    private JComboBox<String> cbTipo;
    private HabitacionDAO habitacionDAO;

    public CrearHabitacion(Frame padre) {
        super(padre, "Nueva Habitación", true);
        habitacionDAO = new HabitacionDAO();
        Estilo.configurarDialogo(this, 500, 520);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Estilo.SUPERFICIE);

        add(Estilo.cabeceraDialogo("Nueva habitación",
                "Registra el número, tipo, tarifa y capacidad de la nueva habitación."), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setBackground(Estilo.SUPERFICIE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 8, 24));

        txtNum = new JTextField();
        Estilo.campo(txtNum);
        txtPiso = new JTextField();
        Estilo.campo(txtPiso);
        JPanel fila1 = new JPanel(new GridLayout(1, 2, 14, 0));
        fila1.setOpaque(false);
        fila1.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila1.add(Estilo.campoConEtiqueta("Número de habitación", txtNum));
        fila1.add(Estilo.campoConEtiqueta("Piso", txtPiso));
        form.add(fila1);
        form.add(Box.createVerticalStrut(12));

        cbTipo = new JComboBox<>(new String[]{"Individual", "Doble", "Triple"});
        Estilo.combo(cbTipo);
        form.add(Estilo.campoConEtiqueta("Tipo de habitación", cbTipo));
        form.add(Box.createVerticalStrut(12));

        txtPrecio = new JTextField();
        Estilo.campo(txtPrecio);
        txtCap = new JTextField();
        Estilo.campo(txtCap);
        JPanel fila2 = new JPanel(new GridLayout(1, 2, 14, 0));
        fila2.setOpaque(false);
        fila2.setAlignmentX(Component.LEFT_ALIGNMENT);
        fila2.add(Estilo.campoConEtiqueta("Precio por hora ($)", txtPrecio));
        fila2.add(Estilo.campoConEtiqueta("Capacidad máxima", txtCap));
        form.add(fila2);
        form.add(Box.createVerticalStrut(10));
        JLabel nota = new JLabel("La habitación se crea con estado Disponible.");
        nota.setFont(Estilo.regular(11.5f));
        nota.setForeground(Estilo.MUTED);
        nota.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(nota);

        add(form, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setBackground(Estilo.SUPERFICIE);
        acciones.setBorder(BorderFactory.createEmptyBorder(10, 24, 18, 24));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        JButton btnCancelar = Estilo.fantasma("Cancelar", 104, 40);
        JButton btn = Estilo.dorado("Guardar habitación", 176, 42);
        btnCancelar.addActionListener(e -> dispose());
        btn.addActionListener(e -> guardarHabitacion());
        botones.add(btnCancelar);
        botones.add(btn);
        acciones.add(botones, BorderLayout.EAST);
        add(acciones, BorderLayout.SOUTH);
    }

    private void guardarHabitacion() {
        String num = txtNum.getText().trim();
        String tipo = cbTipo.getSelectedItem().toString();
        String pisoTexto = txtPiso.getText().trim();
        String precioTexto = txtPrecio.getText().trim();
        String capTexto = txtCap.getText().trim();

        if (num.isEmpty() || pisoTexto.isEmpty() || precioTexto.isEmpty() || capTexto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int piso = Integer.parseInt(pisoTexto);
            double precio = Double.parseDouble(precioTexto);
            int capacidad = Integer.parseInt(capTexto);

            if (piso < 0 || precio <= 0 || capacidad <= 0) {
                JOptionPane.showMessageDialog(this, "Piso, precio y capacidad deben ser valores positivos.", "Datos inválidos", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (habitacionDAO.existePorNumeroYPiso(num, piso)) {
                JOptionPane.showMessageDialog(this,
                        "Ya existe la habitación N° " + num + " en el piso " + piso + ".",
                        "Habitación duplicada", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Habitacion h = new Habitacion(0, num, tipo, piso, precio, capacidad, "Disponible");
            if (habitacionDAO.insertar(h)) {
                JOptionPane.showMessageDialog(this, "Habitación registrada correctamente.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo guardar la habitación. Verifique que el número no esté duplicado y que la base de datos esté activa.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Piso, precio y capacidad deben ser valores numéricos válidos.", "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }
}
