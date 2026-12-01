
import javax.swing.*;
import java.awt.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class ElectricityTracker extends JFrame {

    private JTextField previousField;
    private JTextField currentField;
    private JLabel resultLabel;

    public ElectricityTracker() {
        setTitle("Home Electricity Pattern Tracker");
        setSize(550, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(
            new GridLayout(7, 1, 10, 10)
        );

        panel.setBorder(
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        );

        JLabel heading = new JLabel(
            "Home Electricity Pattern Tracker",
            SwingConstants.CENTER
        );

        previousField = new JTextField();
        currentField = new JTextField();

        JButton calculateButton =
            new JButton("Calculate Units");

        JButton historyButton =
            new JButton("View Reading History");

        JButton chartButton =
            new JButton("View Monthly Chart");

        resultLabel =
            new JLabel("Enter your meter readings",
                       SwingConstants.CENTER);

        // Calculate button
        calculateButton.addActionListener(
            e -> calculateUnits()
        );

        // Reading history button
        historyButton.addActionListener(e -> {
            JTextArea area = new JTextArea(
                DatabaseManager.getReadingHistory(), 15, 45
            );

            area.setEditable(false);

            JOptionPane.showMessageDialog(
                this,
                new JScrollPane(area),
                "Electricity Reading History",
                JOptionPane.INFORMATION_MESSAGE
            );
        });

        // Monthly chart button
        chartButton.addActionListener(
            e -> showMonthlyChart()
        );

        // Add all components to the same panel
        panel.add(heading);
        panel.add(createRow(
            "Previous reading:", previousField
        ));
        panel.add(createRow(
            "Current reading:", currentField
        ));
        panel.add(calculateButton);
        panel.add(historyButton);
        panel.add(chartButton);
        panel.add(resultLabel);

        add(panel);
    }

    private JPanel createRow(
        String label, JTextField field
    ) {
        JPanel row = new JPanel(
            new GridLayout(1, 2, 10, 5)
        );

        row.add(new JLabel(label));
        row.add(field);

        return row;
    }

    private void calculateUnits() {
        try {
            double previous = Double.parseDouble(
                previousField.getText().trim()
            );

            double current = Double.parseDouble(
                currentField.getText().trim()
            );

            if (previous < 0 || current < previous) {
                JOptionPane.showMessageDialog(
                    this,
                    "Current reading must be at least " +
                    "the previous reading."
                );
                return;
            }

            double units = current - previous;

            resultLabel.setText(
                String.format(
                    "Units consumed: %.2f kWh", units
                )
            );

            String today =
                java.time.LocalDate.now().toString();

            DatabaseManager.saveReading(
                today, previous, current, units
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric readings."
            );
        }
    }

    public static void showMonthlyChart() {
        DefaultCategoryDataset dataset =
            new DefaultCategoryDataset();

        java.util.Map<String, Double> monthlyUsage =
            DatabaseManager.getMonthlyUsage();

        for (java.util.Map.Entry<String, Double> entry
                : monthlyUsage.entrySet()) {

            dataset.addValue(
                entry.getValue(),
                "Units Used",
                entry.getKey()
            );
        }

        JFreeChart chart = ChartFactory.createLineChart(
        "Monthly Electricity Usage",
        "Month",
        "Units Consumed (kWh)",
     dataset
       );

        JFrame frame =
            new JFrame("Electricity Usage Chart");

        frame.setContentPane(new ChartPanel(chart));
        frame.setSize(800, 500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(
            JFrame.DISPOSE_ON_CLOSE
        );
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        DatabaseManager.createTable();

        SwingUtilities.invokeLater(() -> {
            new ElectricityTracker().setVisible(true);
        });
    }
}