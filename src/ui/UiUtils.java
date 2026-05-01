package ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class UiUtils {

    public static final Color APP_BG = new Color(241, 245, 249);
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);
    public static final Color SIDEBAR_TEXT = new Color(226, 232, 240);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color CARD_BORDER = new Color(226, 232, 240);
    public static final Color PRIMARY = new Color(14, 116, 144);
    public static final Color PRIMARY_DARK = new Color(8, 88, 111);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color WARNING = new Color(245, 158, 11);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);
    public static final Color TABLE_HEADER = new Color(226, 232, 240);
    public static final Color TABLE_SELECTION = new Color(207, 250, 254);

    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 22);
    private static final Font SECTION_FONT = new Font("SansSerif", Font.BOLD, 16);
    private static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font SMALL_FONT = new Font("SansSerif", Font.PLAIN, 12);

    private UiUtils() {
    }

    public static void setSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        UIManager.put("Label.font", BODY_FONT);
        UIManager.put("Button.font", BODY_FONT);
        UIManager.put("TextField.font", BODY_FONT);
        UIManager.put("ComboBox.font", BODY_FONT);
        UIManager.put("Table.font", BODY_FONT);
        UIManager.put("TableHeader.font", BODY_FONT.deriveFont(Font.BOLD));
        UIManager.put("OptionPane.messageFont", BODY_FONT);
        UIManager.put("OptionPane.buttonFont", BODY_FONT);
    }

    public static void showError(Component parent, Exception ex, String friendlyMessage) {
        String msg = friendlyMessage + "\n\n" + (ex.getMessage() == null ? ex.toString() : ex.getMessage());
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static int parseIntField(JTextField field, String fieldName) {
        String s = field.getText().trim();
        if (s.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(fieldName + " must be a number.");
        }
    }

    public static String requireText(JTextField field, String fieldName) {
        String s = field.getText().trim();
        if (s.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return s;
    }

    public static JPanel createRootPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        panel.setBackground(APP_BG);
        return panel;
    }

    public static JPanel createCardPanel(String title, LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(true);
        panel.setBackground(CARD_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(16, 16, 16, 16)));

        if (title != null && !title.trim().isEmpty()) {
            TitledBorder titledBorder = BorderFactory.createTitledBorder(
                    new LineBorder(CARD_BORDER, 1, true),
                    title,
                    TitledBorder.LEFT,
                    TitledBorder.TOP,
                    SECTION_FONT,
                    TEXT_PRIMARY);
            panel.setBorder(new CompoundBorder(titledBorder, new EmptyBorder(12, 12, 12, 12)));
        }

        return panel;
    }

    public static JPanel createKpiCard(String title, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new MatteBorder(0, 5, 0, 0, accent),
                new CompoundBorder(
                        new LineBorder(CARD_BORDER, 1, true),
                        new EmptyBorder(14, 16, 14, 16))));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(SMALL_FONT.deriveFont(Font.BOLD));
        titleLabel.setForeground(TEXT_MUTED);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(TEXT_PRIMARY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    public static JLabel createPageTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(SECTION_FONT);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFocusPainted(false);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton createDangerButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFocusPainted(false);
        button.setBackground(DANGER);
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JButton createSuccessButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFocusPainted(false);
        button.setBackground(SUCCESS);
        button.setForeground(Color.WHITE);
        button.setBorder(new EmptyBorder(10, 16, 10, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static void styleSecondaryButton(JButton button) {
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFocusPainted(false);
        button.setBackground(Color.WHITE);
        button.setForeground(TEXT_PRIMARY);
        button.setBorder(new CompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(10, 16, 10, 16)));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setBorder(new CompoundBorder(
                new LineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 34));
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(BODY_FONT);
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(new LineBorder(CARD_BORDER, 1, true));
        comboBox.setPreferredSize(new Dimension(comboBox.getPreferredSize().width, 34));
    }

    public static void styleCheckBox(JCheckBox checkBox) {
        checkBox.setOpaque(false);
        checkBox.setForeground(TEXT_PRIMARY);
        checkBox.setFont(BODY_FONT);
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setGridColor(new Color(226, 232, 240));
        table.setSelectionBackground(TABLE_SELECTION);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(BODY_FONT);

        JTableHeader header = table.getTableHeader();
        header.setBackground(TABLE_HEADER);
        header.setForeground(TEXT_PRIMARY);
        header.setFont(BODY_FONT.deriveFont(Font.BOLD));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        renderer.setHorizontalAlignment(SwingConstants.LEFT);
        table.setDefaultRenderer(Object.class, renderer);
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(CARD_BORDER, 1, true));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    public static JPanel createFormGridPanel() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 12, 12));
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel createFlowPanel(int alignment) {
        JPanel panel = new JPanel(new FlowLayout(alignment, 10, 0));
        panel.setOpaque(false);
        return panel;
    }

    public static JPanel createVerticalPanel() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    public static JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_MUTED);
        label.setFont(BODY_FONT);
        return label;
    }

    public static JLabel createStatusBadge(String text, Color bg, Color fg) {
        JLabel label = new JLabel(" " + text + " ");
        label.setOpaque(true);
        label.setBackground(bg);
        label.setForeground(fg);
        label.setFont(SMALL_FONT.deriveFont(Font.BOLD));
        label.setBorder(new EmptyBorder(4, 8, 4, 8));
        return label;
    }

    public static Color riskColor(String riskLevel) {
        if (riskLevel == null)
            return TEXT_MUTED;
        String s = riskLevel.trim().toUpperCase();
        if ("HIGH".equals(s))
            return DANGER;
        if ("MEDIUM".equals(s))
            return WARNING;
        if ("LOW".equals(s))
            return SUCCESS;
        return PRIMARY;
    }

    public static Color statusColor(String status) {
        if (status == null)
            return TEXT_MUTED;
        String s = status.trim().toUpperCase();
        if ("FAILED".equals(s))
            return DANGER;
        if ("OVERDUE".equals(s))
            return WARNING;
        if ("VERIFIED".equals(s) || "COMPLETED".equals(s))
            return SUCCESS;
        return PRIMARY;
    }

    public static String safeText(Object value) {
        return value == null ? "-" : value.toString();
    }

    public static <T> void runInBackground(
            Component parent,
            Callable<T> task,
            Consumer<T> onSuccess,
            Consumer<Exception> onError) {
        SwingWorker<T, Void> worker = new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception ex) {
                    Exception mapped = ex instanceof Exception ? ex : new RuntimeException(ex);
                    onError.accept(mapped);
                }
            }
        };
        worker.execute();
    }
}