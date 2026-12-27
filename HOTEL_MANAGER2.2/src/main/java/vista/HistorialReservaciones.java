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
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistorialReservaciones extends JPanel {

    private static final String[] COLUMNAS = {
        "ID", "Huésped", "Hab.", "Tipo", "Check-In", "Check-Out", "Horas", "Monto Total", "Estado"
    };

    private JTable tablaHistorial;
    private DefaultTableModel modeloTabla;
    private ReservacionDAO reservacionDAO;
    private JLabel lblTotalIngresos;
    private JLabel lblTotalReservas;
    private JLabel lblActivas;
    private JLabel lblConcluidas;
    private JLabel lblCanceladas;
    private List<String[]> datosHistorial;
    private double ingresosAcumulados;

    public HistorialReservaciones() {
        reservacionDAO = new ReservacionDAO();

        setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        // --- Cabecera ---
        JPanel topPanel = new JPanel(new BorderLayout(0, 14));
        topPanel.setOpaque(false);

        JPanel filaCabecera = new JPanel(new BorderLayout(15, 0));
        filaCabecera.setOpaque(false);
        filaCabecera.add(Estilo.encabezado("Reportes / Historial",
                "Historial general y auditoría de reservaciones: ingresos, estados y exportación a CSV."), BorderLayout.WEST);

        JButton btnDescargar = Estilo.dorado("Descargar historial", 186, 42);
        btnDescargar.addActionListener(e -> descargarHistorial());
        JPanel descargaWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        descargaWrap.setOpaque(false);
        descargaWrap.add(btnDescargar);
        filaCabecera.add(descargaWrap, BorderLayout.EAST);
        topPanel.add(filaCabecera, BorderLayout.NORTH);

        // --- Métricas ---
        JPanel metricas = new JPanel(new GridLayout(1, 4, 14, 0));
        metricas.setOpaque(false);

        lblTotalIngresos = new JLabel("$0.00");
        metricas.add(tarjetaIngresos(lblTotalIngresos));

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

        // --- Tabla ---
        Estilo.PanelRedondo mainCard = Estilo.tarjeta(new BorderLayout(), 16, 18);

        modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaHistorial = new JTable(modeloTabla);
        Estilo.estilizarTabla(tablaHistorial, new int[]{
            SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.LEFT,
            SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.RIGHT, SwingConstants.LEFT
        });
        Estilo.pildora(tablaHistorial, 8, "estado");
        int[] anchos = {48, 236, 62, 92, 126, 126, 62, 114, 104};
        for (int i = 0; i < anchos.length; i++) {
            tablaHistorial.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        JScrollPane scroll = new JScrollPane(tablaHistorial);
        Estilo.estilizarScroll(scroll);
        mainCard.add(scroll, BorderLayout.CENTER);
        add(mainCard, BorderLayout.CENTER);

        cargarHistorialCompleto();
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

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel t = new JLabel("INGRESOS BRUTOS");
        t.setFont(Estilo.negrita(10.5f));
        t.setForeground(new Color(0xE2BE69));
        top.add(t, BorderLayout.WEST);
        card.add(top, BorderLayout.NORTH);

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

    private void cargarHistorialCompleto() {
        modeloTabla.setRowCount(0);
        datosHistorial = reservacionDAO.obtenerReservacionesDetalladas();
        ingresosAcumulados = 0;
        int activas = 0;
        int concluidas = 0;
        int canceladas = 0;
        int total = 0;

        if (datosHistorial != null) {
            for (String[] fila : datosHistorial) {
                modeloTabla.addRow(new Object[]{
                    fila[0], fila[1], fila[2], fila[3],
                    Estilo.fechaCorta(fila[4]), Estilo.fechaCorta(fila[5]),
                    Estilo.horas(fila[6]), Estilo.dinero(fila[7]), fila[8]
                });
                total++;
                String estado = fila[8] == null ? "" : fila[8].trim();
                if (estado.equalsIgnoreCase("Activa")) {
                    activas++;
                } else if (estado.equalsIgnoreCase("Concluida")) {
                    concluidas++;
                } else if (estado.equalsIgnoreCase("Cancelada")) {
                    canceladas++;
                }
                if (estado.equalsIgnoreCase("Cancelada")) {
                    continue;
                }
                try {
                    double monto = Double.parseDouble(fila[7]);
                    ingresosAcumulados += monto;
                } catch (Exception e) {
                    // Ignorar filas con monto no numérico
                }
            }
        }

        lblTotalIngresos.setText(Estilo.dinero(ingresosAcumulados));
        lblTotalReservas.setText(String.valueOf(total));
        lblCanceladas.setText(canceladas + (canceladas == 1 ? " cancelada" : " canceladas"));
        lblActivas.setText(String.valueOf(activas));
        lblConcluidas.setText(String.valueOf(concluidas));
    }

    private void descargarHistorial() {
        if (datosHistorial == null || datosHistorial.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No hay registros en el historial para exportar.",
                    "Sin datos",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Guardar historial de reservaciones");
        selector.setSelectedFile(new File("historial_reservaciones_" + fecha + ".csv"));

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getAbsolutePath() + ".csv");
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(archivo))) {
            writer.write("Reporte generado: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
            writer.newLine();
            writer.write("Ingresos brutos acumulados: $" + ingresosAcumulados);
            writer.newLine();
            writer.newLine();
            writer.write(String.join(",", COLUMNAS));
            writer.newLine();

            for (String[] fila : datosHistorial) {
                StringBuilder linea = new StringBuilder();
                for (int i = 0; i < fila.length; i++) {
                    if (i > 0) {
                        linea.append(",");
                    }
                    linea.append(escaparCsv(fila[i]));
                }
                writer.write(linea.toString());
                writer.newLine();
            }

            JOptionPane.showMessageDialog(this,
                    "Historial exportado correctamente en:\n" + archivo.getAbsolutePath(),
                    "Descarga completada",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo guardar el archivo.\n" + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private String escaparCsv(String valor) {
        if (valor == null) {
            return "\"\"";
        }
        String texto = valor.replace("\"", "\"\"");
        return "\"" + texto + "\"";
    }
}
