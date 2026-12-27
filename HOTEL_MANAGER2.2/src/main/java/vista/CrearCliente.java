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
import java.awt.*;

public class CrearCliente extends JDialog {
    private JTextField txtNombre, txtDoc;
    private ClienteDAO clienteDAO;

    public CrearCliente(Frame padre) {
        super(padre, "Registrar Huésped", true);
        clienteDAO = new ClienteDAO();
        Estilo.configurarDialogo(this, 440, 400);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Estilo.SUPERFICIE);

        add(Estilo.cabeceraDialogo("Nuevo huésped",
                "Registra los datos de contacto del nuevo huésped."), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setBackground(Estilo.SUPERFICIE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 8, 24));

        txtNombre = new JTextField();
        Estilo.campo(txtNombre);
        form.add(Estilo.campoConEtiqueta("Nombre completo", txtNombre));
        form.add(Box.createVerticalStrut(12));

        txtDoc = new JTextField();
        Estilo.campo(txtDoc);
        form.add(Estilo.campoConEtiqueta("Celular", txtDoc));
        form.add(Box.createVerticalStrut(8));

        JLabel nota = new JLabel("El huésped quedará disponible para asignarle una reservación.");
        nota.setFont(Estilo.regular(11.5f));
        nota.setForeground(Estilo.MUTED);
        nota.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(nota);

        add(form, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setBackground(Estilo.SUPERFICIE);
        acciones.setBorder(BorderFactory.createEmptyBorder(10, 24, 18, 24));
        JButton btnCancelar = Estilo.fantasma("Cancelar", 104, 40);
        JButton btnGuardar = Estilo.dorado("Guardar huésped", 150, 42);
        btnCancelar.addActionListener(e -> dispose());
        btnGuardar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String celular = txtDoc.getText().trim();
            if (nombre.isEmpty() || celular.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Cliente c = new Cliente(0, nombre, celular);
            if (clienteDAO.insertar(c)) {
                JOptionPane.showMessageDialog(this, "Huésped registrado correctamente.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo registrar el huésped. Verifique la conexión a la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        acciones.add(btnCancelar);
        acciones.add(btnGuardar);
        add(acciones, BorderLayout.SOUTH);
    }
}
