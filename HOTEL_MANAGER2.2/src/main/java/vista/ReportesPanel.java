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
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ReportesPanel extends JPanel {

    private JTable tablaAnalisis;
    private DefaultTableModel modeloTabla;
    private ReservacionDAO reservacionDAO;
    private JLabel lblIngresosBrutos;
    private JLabel lblTotalReservas;
    private JLabel lblActivas;
    private JLabel lblConcluidas;
    private JLabel lblCanceladas;

    public ReportesPanel() {
        // 1. Inicializar el DAO primero
        reservacionDAO = new ReservacionDAO();

        // 2. Configurar el contenedor principal
        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // 3. Encabezado + métricas
        JPanel topPanel = new JPanel(new BorderLayout(0, 14));
        topPanel.setOpaque(false);
        topPanel.add(Estilo.encabezado("Reportes / Historial",
                "Historial general y auditoría de reservaciones con ingresos brutos acumulados."), BorderLayout.NORTH);

        JPanel metricas = new JPanel(new GridLayout(1, 4, 14, 0));
        metricas.setOpaque(false);

        // OBLIGATORIO: Crear el Label ANTES de llamar a generarMétricas
        lblIngresosBrutos = new JLabel("$0.00");
        metricas.add(tarjetaIngresos(lblIngresosBrutos));

        lblTotalReservas = new JLabel("0");
        lblCanceladas = new JLabel("Incluye canceladas");
        metricas.add(tarjetaMetrica("Reservaciones totales", lblTotalReservas, lblCanceladas, "reserva",
                new Color(0x1D4ED8), new Color(0xE8F0FE)));

        lblActivas = new JLabel("0");
        metricas.add(tarjetaMetrica("Activas", lblActivas, new JLabel("En curso ahora mismo"), "check",
                new Color(0x15803D), new Color(0xE6F5EB)));

        lblConcluidas = new JLabel("0");
        metricas.add(tarjetaMetrica("Concluidas", lblConcluidas, new JLabel("Estancias finalizadas"), "reporte",
                new Color(0x9A7420), new Color(0xF8F1E1)));

        topPanel.add(metricas, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 4. Crear la tarjeta de la tabla
        Estilo.PanelRedondo mainCard = Estilo.tarjeta(new BorderLayout(), 16, 18);

        String[] columnas = {"N°", "Huésped", "Hab.", "Tipo", "Check-In", "Check-Out", "Horas", "Monto Total", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaAnalisis = new JTable(modeloTabla);
        Estilo.estilizarTabla(tablaAnalisis, new int[]{
            SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.LEFT,
            SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.RIGHT, SwingConstants.LEFT
        });
        Estilo.pildora(tablaAnalisis, 8, "estado");
        int[] anchos = {48, 236, 62, 92, 126, 126, 62, 114, 104};
        for (int i = 0; i < anchos.length; i++) {
            tablaAnalisis.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        JScrollPane scroll = new JScrollPane(tablaAnalisis);
        Estilo.estilizarScroll(scroll);
        mainCard.add(scroll, BorderLayout.CENTER);
        add(mainCard, BorderLayout.CENTER);

        // 5. LLAMADA FINAL: Ahora que todo está creado en memoria, cargamos los datos seguros
        generarMétricas();
    }

    private JPanel tarjetaIngresos(JLabel valor) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x101E33), getWidth(), getHeight(), new Color(0x203B5F)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(201, 160, 68, 70));
                g2.setStroke(new BasicStroke(12f));
                g2.drawOval(getWidth() - 62, -44, 104, 104);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel t = new JLabel("INGRESOS BRUTOS ACUMULADOS");
        t.setFont(Estilo.negrita(10.5f));
        t.setForeground(new Color(0xE2BE69));
        card.add(t, BorderLayout.NORTH);

        valor.setFont(Estilo.titulo(28f));
        valor.setForeground(Color.WHITE);
        valor.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        card.add(valor, BorderLayout.CENTER);

        JLabel detalle = new JLabel("Sin reservaciones canceladas");
        detalle.setFont(Estilo.regular(11.8f));
        detalle.setForeground(new Color(0xB9C7D9));
        card.add(detalle, BorderLayout.SOUTH);
        return card;
    }

    private JPanel tarjetaMetrica(String titulo, JLabel valor, JLabel detalle, String icono, Color fg, Color bg) {
        Estilo.PanelRedondo card = Estilo.tarjeta(new BorderLayout(), 16, 18);
        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel t = new JLabel(titulo.toUpperCase());
        t.setFont(Estilo.negrita(10.5f));
        t.setForeground(Estilo.MUTED);
        top.add(t, BorderLayout.WEST);
        JPanel iconoWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        iconoWrap.setOpaque(false);
        iconoWrap.add(Estilo.cuadroIcono(icono, fg, bg, 34));
        top.add(iconoWrap, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        valor.setFont(Estilo.titulo(28f));
        valor.setForeground(Estilo.TEXTO);
        valor.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        card.add(valor, BorderLayout.CENTER);

        detalle.setFont(Estilo.regular(11.8f));
        detalle.setForeground(Estilo.MUTED);
        card.add(detalle, BorderLayout.SOUTH);
        return card;
    }

    public void generarMétricas() {
        modeloTabla.setRowCount(0);
        List<String[]> datos = reservacionDAO.obtenerHistorialGeneral();

        double ingresosTotales = 0;
        int activas = 0;
        int concluidas = 0;
        int canceladas = 0;
        int total = 0;
        if (datos != null) {
            for (String[] row : datos) {
                modeloTabla.addRow(new Object[]{
                    row[0], row[1], row[2], row[3],
                    Estilo.fechaCorta(row[4]), Estilo.fechaCorta(row[5]),
                    Estilo.horas(row[6]), Estilo.dinero(row[7]), row[8]
                });
                total++;
                String estado = row[8] == null ? "" : row[8].trim();
                if (estado.equalsIgnoreCase("Activa")) {
                    activas++;
                } else if (estado.equalsIgnoreCase("Concluida")) {
                    concluidas++;
                } else if (estado.equalsIgnoreCase("Cancelada")) {
                    canceladas++;
                }
                if (!estado.equalsIgnoreCase("Cancelada")) {
                    try {
                        if (row[7] != null && !row[7].trim().isEmpty() && !row[7].equalsIgnoreCase("null")) {
                            ingresosTotales += Double.parseDouble(row[7]);
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("[WARNING] Error al parsear precio en fila.");
                    }
                }
            }
        }

        // Aquí ya no dará NullPointerException porque el label ya existe
        if (lblIngresosBrutos != null) {
            lblIngresosBrutos.setText(Estilo.dinero(ingresosTotales));
        }
        if (lblTotalReservas != null) {
            lblTotalReservas.setText(String.valueOf(total));
            lblCanceladas.setText(canceladas + (canceladas == 1 ? " cancelada" : " canceladas"));
            lblActivas.setText(String.valueOf(activas));
            lblConcluidas.setText(String.valueOf(concluidas));
        }

        revalidate();
        repaint();
    }
}
