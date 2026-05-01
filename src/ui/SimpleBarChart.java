package ui;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class SimpleBarChart extends JPanel {
    private final Map<String, Integer> data;
    private final Map<String, Color> colors;
    private final String title;

    public SimpleBarChart(String title, Map<String, Integer> data, Map<String, Color> colors) {
        this.title = title;
        this.data = data;
        this.colors = colors;
        setOpaque(false);
        setPreferredSize(new Dimension(300, 200));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int max = data.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        if (max == 0) max = 1;

        int width = getWidth();
        int height = getHeight();
        int padding = 30;
        int bottomPadding = 40;

        // Draw title
        if (title != null) {
            g2.setColor(UiUtils.TEXT_PRIMARY);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.drawString(title, padding, 20);
        }

        int startY = 30;
        int chartHeight = height - startY - bottomPadding;
        int chartWidth = width - 2 * padding;

        // Draw Axes
        g2.setColor(UiUtils.CARD_BORDER);
        g2.drawLine(padding, startY, padding, startY + chartHeight); // Y
        g2.drawLine(padding, startY + chartHeight, padding + chartWidth, startY + chartHeight); // X

        int barCount = data.size();
        int barSpace = chartWidth / barCount;
        int barWidth = (int) (barSpace * 0.6);

        int x = padding + (barSpace - barWidth) / 2;

        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            int value = entry.getValue();
            int barHeight = (int) (((double) value / max) * chartHeight);
            int barY = startY + chartHeight - barHeight;

            g2.setColor(colors.getOrDefault(entry.getKey(), UiUtils.PRIMARY));
            g2.fillRect(x, barY, barWidth, barHeight);

            // Draw label
            g2.setColor(UiUtils.TEXT_PRIMARY);
            String label = entry.getKey();
            FontMetrics fm = g2.getFontMetrics();
            int labelWidth = fm.stringWidth(label);
            g2.drawString(label, x + (barWidth - labelWidth) / 2, startY + chartHeight + 15);

            // Draw value
            String valStr = String.valueOf(value);
            int valWidth = fm.stringWidth(valStr);
            g2.drawString(valStr, x + (barWidth - valWidth) / 2, barY - 5);

            x += barSpace;
        }

        g2.dispose();
    }
}
