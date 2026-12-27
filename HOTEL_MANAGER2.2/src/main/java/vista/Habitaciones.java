package vista;

/**
 *
 * @author deadpooy
 */

import dao.HabitacionDAO;
import modelo.Habitacion;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

public class Habitaciones extends JPanel {

    private static final String TODOS_LOS_PISOS = "Todos los pisos";
    private static final String TODOS_LOS_ESTADOS = "Todos los estados";

    private JPanel gridPanel;
    private HabitacionDAO habitacionDAO;
    private JTextField txtBuscarNumero;
    private JComboBox<String> cbFiltroPiso;
    private JComboBox<String> cbFiltroEstado;
    private JLabel lblConteo;
    private JScrollPane scroll;

    public Habitaciones() {
        habitacionDAO = new HabitacionDAO();

        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // --- Cabecera + filtros ---
        JPanel topPanel = new JPanel(new BorderLayout(0, 14));
        topPanel.setOpaque(false);

        JPanel filaCabecera = new JPanel(new BorderLayout(15, 0));
        filaCabecera.setOpaque(false);
        filaCabecera.add(Estilo.encabezado("Habitaciones",
                "Consulta disponibilidad, precios y gestiona el estado de cada habitación."), BorderLayout.WEST);

        JButton btnNueva = Estilo.dorado("+   Nueva habitación", 188, 42);
        btnNueva.addActionListener(e -> {
            CrearHabitacion dial = new CrearHabitacion((Frame) SwingUtilities.getWindowAncestor(this));
            dial.setVisible(true);
            cargarFiltroPisos();
            refrescarGrid();
        });
        JPanel nuevaWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        nuevaWrap.setOpaque(false);
        nuevaWrap.add(btnNueva);
        filaCabecera.add(nuevaWrap, BorderLayout.EAST);
        topPanel.add(filaCabecera, BorderLayout.NORTH);

        Estilo.PanelRedondo filtrosCard = Estilo.tarjeta(new BorderLayout(12, 0), 12, 16);
        JPanel filtrosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filtrosPanel.setOpaque(false);

        JLabel lblBuscar = Estilo.etiqueta("Buscar N°");
        filtrosPanel.add(lblBuscar);

        txtBuscarNumero = new JTextField(11);
        Estilo.campo(txtBuscarNumero);
        txtBuscarNumero.setPreferredSize(new Dimension(150, 38));
        txtBuscarNumero.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refrescarGrid(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refrescarGrid(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refrescarGrid(); }
        });
        filtrosPanel.add(txtBuscarNumero);

        JLabel lblPiso = Estilo.etiqueta("Piso");
        lblPiso.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        filtrosPanel.add(lblPiso);

        cbFiltroPiso = new JComboBox<>();
        Estilo.combo(cbFiltroPiso);
        cbFiltroPiso.setPreferredSize(new Dimension(168, 38));
        cbFiltroPiso.addActionListener(e -> refrescarGrid());
        filtrosPanel.add(cbFiltroPiso);

        JLabel lblEstado = Estilo.etiqueta("Estado");
        lblEstado.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        filtrosPanel.add(lblEstado);

        cbFiltroEstado = new JComboBox<>(new String[]{
                TODOS_LOS_ESTADOS, "Disponible", "Ocupada", "Limpieza", "Mantenimiento"
        });
        Estilo.combo(cbFiltroEstado);
        cbFiltroEstado.setPreferredSize(new Dimension(196, 38));
        cbFiltroEstado.addActionListener(e -> refrescarGrid());
        filtrosPanel.add(cbFiltroEstado);

        filtrosCard.add(filtrosPanel, BorderLayout.CENTER);

        JPanel accionesPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesPanel.setOpaque(false);
        lblConteo = new JLabel("");
        lblConteo.setFont(Estilo.negrita(11.5f));
        lblConteo.setForeground(Estilo.MUTED);
        accionesPanel.add(lblConteo);
        JButton btnRecargar = Estilo.fantasma("Recargar", 104, 38);
        btnRecargar.addActionListener(e -> {
            cargarFiltroPisos();
            refrescarGrid();
        });
        accionesPanel.add(btnRecargar);
        filtrosCard.add(accionesPanel, BorderLayout.EAST);

        topPanel.add(filtrosCard, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // --- Rejilla de habitaciones ---
        gridPanel = new JPanel(new GridLayout(0, 4, 16, 16));
        gridPanel.setOpaque(false);

        scroll = new JScrollPane(gridPanel);
        Estilo.estilizarScroll(scroll);
        scroll.getViewport().setBackground(Estilo.FONDO);
        scroll.setBackground(Estilo.FONDO);
        scroll.getVerticalScrollBar().setUnitIncrement(22);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        cargarFiltroPisos();
        refrescarGrid();
    }

    private void cargarFiltroPisos() {
        String seleccionActual = cbFiltroPiso.getSelectedItem() != null
                ? cbFiltroPiso.getSelectedItem().toString()
                : TODOS_LOS_PISOS;

        cbFiltroPiso.removeAllItems();
        cbFiltroPiso.addItem(TODOS_LOS_PISOS);
        for (int piso : habitacionDAO.obtenerPisos()) {
            cbFiltroPiso.addItem(String.valueOf(piso));
        }

        boolean existeSeleccion = false;
        for (int i = 0; i < cbFiltroPiso.getItemCount(); i++) {
            if (cbFiltroPiso.getItemAt(i).equals(seleccionActual)) {
                cbFiltroPiso.setSelectedIndex(i);
                existeSeleccion = true;
                break;
            }
        }
        if (!existeSeleccion) {
            cbFiltroPiso.setSelectedIndex(0);
        }
    }

    public void refrescarGrid() {
        gridPanel.removeAll();
        List<Habitacion> lista = habitacionDAO.obtenerTodos();

        String busqueda = txtBuscarNumero.getText().trim().toLowerCase();
        String pisoSeleccionado = cbFiltroPiso.getSelectedItem() != null
                ? cbFiltroPiso.getSelectedItem().toString()
                : TODOS_LOS_PISOS;
        Integer pisoFiltro = pisoSeleccionado.equals(TODOS_LOS_PISOS) ? null : Integer.parseInt(pisoSeleccionado);
        String estadoSeleccionado = cbFiltroEstado.getSelectedItem() != null
                ? cbFiltroEstado.getSelectedItem().toString()
                : TODOS_LOS_ESTADOS;

        int coincidencias = 0;
        for (Habitacion h : lista) {
            if (!busqueda.isEmpty() && !h.getNumHabitacion().toLowerCase().contains(busqueda)) {
                continue;
            }
            if (pisoFiltro != null && h.getPiso() != pisoFiltro) {
                continue;
            }
            if (!estadoSeleccionado.equals(TODOS_LOS_ESTADOS) && !coincideEstado(h.getEstado(), estadoSeleccionado)) {
                continue;
            }
            coincidencias++;
            gridPanel.add(crearTarjetaHabitacion(h));
        }

        if (coincidencias == 0) {
            JPanel vacio = new JPanel(new GridBagLayout());
            vacio.setOpaque(false);
            JLabel lblVacio = new JLabel("No se encontraron habitaciones con los filtros aplicados.");
            lblVacio.setFont(Estilo.regular(13.5f));
            lblVacio.setForeground(Estilo.MUTED);
            vacio.add(lblVacio);
            gridPanel.add(vacio);
        }

        gridPanel.revalidate();
        gridPanel.repaint();
        if (lblConteo != null) {
            lblConteo.setText(coincidencias + " de " + lista.size() + " habitaciones");
        }
    }

    private JPanel crearTarjetaHabitacion(Habitacion h) {
        String estadoActual = h.getEstado() == null ? "Disponible" : h.getEstado();
        Color[] colores = Estilo.coloresPildora(estadoActual, "estado");
        boolean enLimpieza = estadoActual.equalsIgnoreCase("Limpieza") || estadoActual.equalsIgnoreCase("Mantenimiento");

        Color fondo = enLimpieza ? new Color(0xFFFBF3) : Estilo.SUPERFICIE;
        Color borde = enLimpieza ? new Color(0xF0E2C4) : Estilo.BORDE;
        Estilo.PanelRedondo card = new Estilo.PanelRedondo(new BorderLayout(0, 8), 18, fondo, borde);
        card.setBorder(BorderFactory.createEmptyBorder(15, 16, 15, 16));
        card.setPreferredSize(new Dimension(240, 200));

        // Cabecera: número + píldora de estado
        JPanel cab = new JPanel(new BorderLayout(8, 0));
        cab.setOpaque(false);
        JPanel numWrap = new JPanel();
        numWrap.setOpaque(false);
        numWrap.setLayout(new BoxLayout(numWrap, BoxLayout.Y_AXIS));
        JLabel lblEyebrow = new JLabel("HABITACIÓN");
        lblEyebrow.setFont(Estilo.negrita(9.5f));
        lblEyebrow.setForeground(Estilo.MUTED);
        lblEyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblNum = new JLabel(h.getNumHabitacion());
        lblNum.setFont(Estilo.titulo(25f));
        lblNum.setForeground(Estilo.TEXTO);
        lblNum.setAlignmentX(Component.LEFT_ALIGNMENT);
        numWrap.add(lblEyebrow);
        numWrap.add(lblNum);
        cab.add(numWrap, BorderLayout.WEST);

        String textoEstado = estadoActual.equalsIgnoreCase("Limpieza") ? "Limpieza" : estadoActual;
        JLabel pildora = Estilo.pildora(textoEstado, colores[0], colores[1]);
        JPanel pildoraWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        pildoraWrap.setOpaque(false);
        pildoraWrap.add(pildora);
        cab.add(pildoraWrap, BorderLayout.EAST);
        card.add(cab, BorderLayout.NORTH);

        // Detalles
        JPanel datosPanel = new JPanel();
        datosPanel.setOpaque(false);
        datosPanel.setLayout(new BoxLayout(datosPanel, BoxLayout.Y_AXIS));

        JLabel lblTipoPiso = new JLabel(h.getTipo() + "  ·  Piso " + h.getPiso());
        lblTipoPiso.setFont(Estilo.negrita(13f));
        lblTipoPiso.setForeground(Estilo.TEXTO_2);
        lblTipoPiso.setAlignmentX(Component.LEFT_ALIGNMENT);
        datosPanel.add(lblTipoPiso);
        datosPanel.add(Box.createVerticalStrut(3));

        JLabel lblCap = new JLabel("Capacidad para " + h.getNumCapacidad()
                + (h.getNumCapacidad() == 1 ? " persona" : " personas"));
        lblCap.setFont(Estilo.regular(12f));
        lblCap.setForeground(Estilo.MUTED);
        lblCap.setAlignmentX(Component.LEFT_ALIGNMENT);
        datosPanel.add(lblCap);
        datosPanel.add(Box.createVerticalStrut(7));

        JPanel precioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        precioPanel.setOpaque(false);
        precioPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblPrecio = new JLabel(Estilo.dinero(h.getPrecioHora()));
        lblPrecio.setFont(Estilo.titulo(18f));
        lblPrecio.setForeground(Estilo.TEXTO);
        JLabel lblHora = new JLabel("  / hora");
        lblHora.setFont(Estilo.regular(11.5f));
        lblHora.setForeground(Estilo.MUTED);
        precioPanel.add(lblPrecio);
        precioPanel.add(lblHora);
        datosPanel.add(precioPanel);
        card.add(datosPanel, BorderLayout.CENTER);

        JButton btnModificar = Estilo.fantasma("Gestionar", 0, 34);
        btnModificar.setFont(Estilo.negrita(12.5f));
        btnModificar.addActionListener(e -> {
            ModificarHabitacion dialog = new ModificarHabitacion((Frame) SwingUtilities.getWindowAncestor(this), h);
            dialog.setVisible(true);
            refrescarGrid();
        });
        card.add(btnModificar, BorderLayout.SOUTH);
        return card;
    }

    private boolean coincideEstado(String estadoActual, String filtro) {
        if (estadoActual == null) {
            return false;
        }
        String estado = estadoActual.trim();
        return switch (filtro) {
            case "Disponible" -> estado.equalsIgnoreCase("Disponible") || estado.equalsIgnoreCase("Libre");
            case "Ocupada" -> estado.equalsIgnoreCase("Ocupada");
            case "Mantenimiento" -> estado.equalsIgnoreCase("Limpieza") || estado.equalsIgnoreCase("Mantenimiento");
            default -> true;
        };
    }
}
