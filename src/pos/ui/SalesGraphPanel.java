package pos.ui;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import javax.swing.*;
import java.awt.*;

public class SalesGraphPanel extends JPanel {

    private DefaultCategoryDataset barDataset;
    private DefaultCategoryDataset lineDataset;
    private JPanel chartContainer;

    public SalesGraphPanel() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ── TOP: controls ────────────────────────────────────
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));

        JLabel viewLabel = new JLabel("Chart type:");
        viewLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        JButton barBtn  = new JButton("Bar Chart");
        JButton lineBtn = new JButton("Line Chart");
        styleButton(barBtn,  new Color(41, 128, 185));
        styleButton(lineBtn, new Color(39, 174, 96));

        JLabel periodLabel = new JLabel("     Period:");
        periodLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        JComboBox<String> periodBox = new JComboBox<>(
            new String[]{"This Week", "This Month", "Last 6 Months"}
        );
        periodBox.setFont(new Font("Arial", Font.PLAIN, 13));

        controlPanel.add(viewLabel);
        controlPanel.add(barBtn);
        controlPanel.add(lineBtn);
        controlPanel.add(periodLabel);
        controlPanel.add(periodBox);
        add(controlPanel, BorderLayout.NORTH);

        // ── CENTER: chart display area ───────────────────────
        chartContainer = new JPanel(new BorderLayout());
        add(chartContainer, BorderLayout.CENTER);

        // ── BOTTOM: summary cards ────────────────────────────
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 12, 0));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        summaryPanel.add(makeSummaryCard("Total Sales Today",  "KSh 4,250.00", new Color(41, 128, 185)));
        summaryPanel.add(makeSummaryCard("Total This Week",    "KSh 21,780.00", new Color(39, 174, 96)));
        summaryPanel.add(makeSummaryCard("Best Selling Day",   "Wednesday",     new Color(142, 68, 173)));
        add(summaryPanel, BorderLayout.SOUTH);

        // Load default chart
        loadBarChart(getWeekDataset());

        // ── BUTTON ACTIONS ───────────────────────────────────
        barBtn.addActionListener(e ->
            loadBarChart(getDatasetForPeriod((String) periodBox.getSelectedItem())));

        lineBtn.addActionListener(e ->
            loadLineChart(getDatasetForPeriod((String) periodBox.getSelectedItem())));

        periodBox.addActionListener(e -> {
            // Reload whichever chart is currently showing with new period data
            loadBarChart(getDatasetForPeriod((String) periodBox.getSelectedItem()));
        });
    }

    // ── BAR CHART ────────────────────────────────────────────
    private void loadBarChart(DefaultCategoryDataset dataset) {
        JFreeChart chart = ChartFactory.createBarChart(
            "Sales Overview",
            "Period",
            "Amount (KSh)",
            dataset,
            PlotOrientation.VERTICAL,
            false, true, false
        );

        // Style the chart
        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(245, 245, 245));
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(41, 128, 185));
        renderer.setDrawBarOutline(false);

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelFont(new Font("Arial", Font.PLAIN, 11));

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setTickLabelFont(new Font("Arial", Font.PLAIN, 11));

        displayChart(chart);
    }

    // ── LINE CHART ───────────────────────────────────────────
    private void loadLineChart(DefaultCategoryDataset dataset) {
        JFreeChart chart = ChartFactory.createLineChart(
            "Sales Trend",
            "Period",
            "Amount (KSh)",
            dataset,
            PlotOrientation.VERTICAL,
            false, true, false
        );

        chart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(new Color(245, 245, 245));
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(39, 174, 96));
        renderer.setSeriesStroke(0, new BasicStroke(2.5f));
        renderer.setBaseShapesVisible(true);

        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelFont(new Font("Arial", Font.PLAIN, 11));

        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();
        rangeAxis.setTickLabelFont(new Font("Arial", Font.PLAIN, 11));

        displayChart(chart);
    }

    // ── DISPLAY CHART IN PANEL ───────────────────────────────
    private void displayChart(JFreeChart chart) {
        chartContainer.removeAll();
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(800, 380));
        chartPanel.setMouseWheelEnabled(true);
        chartContainer.add(chartPanel, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
    }

    // ── MOCK DATASETS ────────────────────────────────────────
    private DefaultCategoryDataset getWeekDataset() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(3200, "Sales", "Monday");
        dataset.addValue(4750, "Sales", "Tuesday");
        dataset.addValue(5100, "Sales", "Wednesday");
        dataset.addValue(3800, "Sales", "Thursday");
        dataset.addValue(4250, "Sales", "Friday");
        dataset.addValue(6200, "Sales", "Saturday");
        dataset.addValue(2900, "Sales", "Sunday");
        return dataset;
    }

    private DefaultCategoryDataset getMonthDataset() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(18500, "Sales", "Week 1");
        dataset.addValue(21300, "Sales", "Week 2");
        dataset.addValue(19800, "Sales", "Week 3");
        dataset.addValue(24600, "Sales", "Week 4");
        return dataset;
    }

    private DefaultCategoryDataset getSixMonthDataset() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(82000,  "Sales", "December");
        dataset.addValue(74500,  "Sales", "January");
        dataset.addValue(91200,  "Sales", "February");
        dataset.addValue(88700,  "Sales", "March");
        dataset.addValue(96400,  "Sales", "April");
        dataset.addValue(104300, "Sales", "May");
        return dataset;
    }

    private DefaultCategoryDataset getDatasetForPeriod(String period) {
        switch (period) {
            case "This Month":     return getMonthDataset();
            case "Last 6 Months": return getSixMonthDataset();
            default:               return getWeekDataset();
        }
    }

    // ── SUMMARY CARD ─────────────────────────────────────────
    private JPanel makeSummaryCard(String label, String value, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        card.setBackground(new Color(
            color.getRed(), color.getGreen(), color.getBlue(), 30));

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(new Font("Arial", Font.PLAIN, 12));
        labelLbl.setForeground(Color.DARK_GRAY);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Arial", Font.BOLD, 16));
        valueLbl.setForeground(color.darker());

        card.add(labelLbl);
        card.add(valueLbl);
        return card;
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(110, 32));
    }
}