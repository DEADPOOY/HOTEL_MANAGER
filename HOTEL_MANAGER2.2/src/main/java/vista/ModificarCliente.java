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

public class ModificarCliente extends JDialog {
    private JTextField txtNombre, txtDoc;
    private ClienteDAO clienteDAO;
    private Cliente clienteActual;

    public ModificarCliente(Frame padre, Cliente c) {
        super(padre, "Modificar Huésped", true);
        this.clienteActual = c;
        this.clienteDAO = new ClienteDAO();
        Estilo.configurarDialogo(this, 440, 400);
        setLayout(new BorderLayout());
        getContentPane().setBackground(Estilo.SUPERFICIE);

        add(Estilo.cabeceraDialogo("Modificar huésped",
                "Actualiza los datos de contacto de " + c.getNomCliente() + "."), BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setBackground(Estilo.SUPERFICIE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 8, 24));

        txtNombre = new JTextField(clienteActual.getNomCliente());
        Estilo.campo(txtNombre);
        form.add(Estilo.campoConEtiqueta("Nombre completo", txtNombre));
        form.add(Box.createVerticalStrut(12));

        txtDoc = new JTextField(clienteActual.getNumCliente());
        Estilo.campo(txtDoc);
        form.add(Estilo.campoConEtiqueta("Documento / Celular", txtDoc));

        add(form, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setBackground(Estilo.SUPERFICIE);
        acciones.setBorder(BorderFactory.createEmptyBorder(10, 24, 18, 24));
        JButton btnCancelar = Estilo.fantasma("Cancelar", 104, 40);
        JButton btnActualizar = Estilo.dorado("Actualizar datos", 156, 42);
        btnCancelar.addActionListener(e -> dispose());
        btnActualizar.addActionListener(e -> {
            String nombre = txtNombre.getText().trim();
            String celular = txtDoc.getText().trim();
            if (nombre.isEmpty() || celular.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Complete todos los campos.", "Campos incompletos", JOptionPane.WARNING_MESSAGE);
                return;
            }
            clienteActual.setNomCliente(nombre);
            clienteActual.setNumCliente(celular);
            if (clienteDAO.actualizar(clienteActual)) {
                JOptionPane.showMessageDialog(this, "Actualizado con éxito.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar el huésped.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        acciones.add(btnCancelar);
        acciones.add(btnActualizar);
        add(acciones, BorderLayout.SOUTH);
    }
}
