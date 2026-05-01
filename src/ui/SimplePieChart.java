package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.Map;

public class SimplePieChart extends JPanel {
    private final Map<String, Integer> data;
    private final Map<String, Color> colors;

    public SimplePieChart(Map<String, Integer> data, Map<String, Color> colors) {
        this.data = data;
        this.colors = colors;
        setOpaque(false);
        setPreferredSize(new Dimension(200, 200));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (data == null || data.isEmpty()) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int total = data.values().stream().mapToInt(Integer::intValue).sum();
        if (total == 0) return;

        int width = getWidth();
        int height = getHeight();
        int size = Math.min(width, height) - 20;
        int x = (width - size) / 2;
        int y = (height - size) / 2;

        double startAngle = 90;

        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            double angle = (entry.getValue() * 360.0) / total;
            g2.setColor(colors.getOrDefault(entry.getKey(), UiUtils.PRIMARY));
            g2.fill(new Arc2D.Double(x, y, size, size, startAngle, -angle, Arc2D.PIE));
            startAngle -= angle;
        }

        // Draw legend
        int legendX = x + size + 20;
        int legendY = y + 20;
        for (Map.Entry<String, Integer> entry : data.entrySet()) {
            if (legendX + 100 > width) break; // Not enough space for legend
            g2.setColor(colors.getOrDefault(entry.getKey(), UiUtils.PRIMARY));
            g2.fillRect(legendX, legendY, 12, 12);
            g2.setColor(UiUtils.TEXT_PRIMARY);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString(entry.getKey() + " (" + entry.getValue() + ")", legendX + 20, legendY + 11);
            legendY += 20;
        }

        g2.dispose();
    }
}
