package controladores;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import modelos.Temperatura;
import servicios.TemperaturaServicio;

public class TemperaturaControlador {

    // Grafica de barras
    public static void graficarPromedios(JPanel pnlGrafica,
            List<Temperatura> datos,
            LocalDate desde, LocalDate hasta) {

        var datosFiltrados = TemperaturaServicio.filtrarPorRango(datos, desde, hasta);
        Map<String, Double> promedios = TemperaturaServicio.getPromedioPorCiudad(datosFiltrados);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        promedios.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .forEach(e -> dataset.addValue(e.getValue(), "Temperatura promedio (C)", e.getKey()));

        JFreeChart chart = ChartFactory.createBarChart(
                "Temperatura Promedio por Ciudad (" + desde + " a " + hasta + ")",
                "Ciudad",
                "Temperatura promedio (C)",
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(240, 248, 255));
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(41, 128, 185));
        renderer.setMaximumBarWidth(0.08);

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setRange(0, 40);

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setMaximumCategoryLabelWidthRatio(1.0f);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(700, 400));

        pnlGrafica.removeAll();
        pnlGrafica.setLayout(new BorderLayout());
        pnlGrafica.add(chartPanel, BorderLayout.CENTER);
        pnlGrafica.revalidate();
        pnlGrafica.repaint();
    }

    public static void mostrarExtremos(JPanel pnlExtremos,
            List<Temperatura> datos,
            LocalDate fecha) {

        Optional<Temperatura> masCalurosa = TemperaturaServicio.getCiudadMasCalurosa(datos, fecha);
        Optional<Temperatura> menosCalurosa = TemperaturaServicio.getCiudadMenosCalurosa(datos, fecha);
        List<Temperatura> todasEnFecha = TemperaturaServicio.getPorFecha(datos, fecha);

        pnlExtremos.removeAll();
        pnlExtremos.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.anchor = GridBagConstraints.WEST;

        Font titleFont = new Font("SansSerif", Font.BOLD, 14);
        Font normalFont = new Font("SansSerif", Font.PLAIN, 13);

        // fecha
        gbc.gridy = 0; gbc.gridx = 0; gbc.gridwidth = 2;
        JLabel lblFecha = new JLabel("Resultados para el: " + fecha);
        lblFecha.setFont(titleFont);
        pnlExtremos.add(lblFecha, gbc);

        gbc.gridwidth = 1;

        // Ciudad mas calurosa
        gbc.gridy = 1; gbc.gridx = 0;
        JLabel lblCalLbl = new JLabel("Ciudad MAS calurosa:");
        lblCalLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblCalLbl.setForeground(new Color(192, 57, 43));
        pnlExtremos.add(lblCalLbl, gbc);

        gbc.gridx = 1;
        String calurosa = masCalurosa.map(t -> t.getCiudad() + "  ->  " + t.getTemperatura() + " C")
                .orElse("Sin datos");
        JLabel lblCalVal = new JLabel(calurosa);
        lblCalVal.setFont(normalFont);
        lblCalVal.setForeground(new Color(192, 57, 43));
        pnlExtremos.add(lblCalVal, gbc);

        // Ciudad menos calurosa
        gbc.gridy = 2; gbc.gridx = 0;
        JLabel lblFrLbl = new JLabel("Ciudad MENOS calurosa:");
        lblFrLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblFrLbl.setForeground(new Color(41, 128, 185));
        pnlExtremos.add(lblFrLbl, gbc);

        gbc.gridx = 1;
        String menosCalurosaStr = menosCalurosa.map(t -> t.getCiudad() + "  ->  " + t.getTemperatura() + " C")
                .orElse("Sin datos");
        JLabel lblFrVal = new JLabel(menosCalurosaStr);
        lblFrVal.setFont(normalFont);
        lblFrVal.setForeground(new Color(41, 128, 185));
        pnlExtremos.add(lblFrVal, gbc);

        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        JLabel sep = new JLabel("----------------------------------------------------");
        sep.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sep.setForeground(Color.LIGHT_GRAY);
        pnlExtremos.add(sep, gbc);

        // Tabla 
        gbc.gridwidth = 1;
        gbc.gridy = 4; gbc.gridx = 0;
        JLabel lblTodas = new JLabel("Todas las ciudades ese dia:");
        lblTodas.setFont(new Font("SansSerif", Font.BOLD, 12));
        pnlExtremos.add(lblTodas, gbc);

        final int[] row = {5};
        todasEnFecha.forEach(t -> {
            gbc.gridy = row[0]; gbc.gridx = 0;
            pnlExtremos.add(new JLabel("  - " + t.getCiudad()), gbc);
            gbc.gridx = 1;
            pnlExtremos.add(new JLabel(t.getTemperatura() + " C"), gbc);
            row[0]++;
        });

        if (todasEnFecha.isEmpty()) {
            gbc.gridy = 5; gbc.gridx = 0; gbc.gridwidth = 2;
            pnlExtremos.add(new JLabel("No hay datos para la fecha seleccionada."), gbc);
        }

        pnlExtremos.revalidate();
        pnlExtremos.repaint();
    }
}
