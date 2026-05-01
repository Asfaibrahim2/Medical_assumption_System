package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class HowItWorksDialog extends JDialog {

    public HowItWorksDialog(JFrame parent) {
        super(parent, "How Medical Assumption Detection Works", true);
        setSize(700, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiUtils.APP_BG);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setOpaque(false);

        JLabel title = new JLabel("System Logic Overview");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(UiUtils.PRIMARY_DARK);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(title);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        mainPanel.add(createStepPanel(
                "1. Care Action Logged",
                "A doctor orders a test, procedure, or follow-up. The system records this as a Care Action.",
                UiUtils.PRIMARY));

        mainPanel.add(createStepPanel(
                "2. Hidden Assumption Created",
                "Every Care Action automatically generates an invisible 'Assumption' (e.g., 'Patient will complete the test within 48h').",
                new Color(14, 165, 233)));

        mainPanel.add(createStepPanel(
                "3. Continuous Monitoring",
                "The database constantly monitors the elapsed time against the assumption's Expected Time Window.",
                UiUtils.WARNING));

        mainPanel.add(createStepPanel(
                "4. Failure Detection & Scoring",
                "If time expires without verification, it triggers a 'FAILURE'. A Risk Score is assigned based on severity.",
                UiUtils.DANGER));

        mainPanel.add(createStepPanel(
                "5. Dashboard Insights",
                "Hospital admins view these aggregated failures by department to identify systemic bottlenecks and improve reliability.",
                UiUtils.SUCCESS));

        JScrollPane scroll = new JScrollPane(mainPanel);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);

        JButton closeBtn = UiUtils.createPrimaryButton("Close Guide");
        closeBtn.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setOpaque(false);
        bottom.add(closeBtn);
        bottom.setBorder(new EmptyBorder(10, 0, 20, 0));
        add(bottom, BorderLayout.SOUTH);
    }

    private JPanel createStepPanel(String titleText, String descText, Color accent) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 6, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiUtils.CARD_BORDER),
                        new EmptyBorder(15, 15, 15, 15)
                )
        ));
        panel.setMaximumSize(new Dimension(600, 100));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(UiUtils.TEXT_PRIMARY);

        JTextArea desc = new JTextArea(descText);
        desc.setWrapStyleWord(true);
        desc.setLineWrap(true);
        desc.setEditable(false);
        desc.setFocusable(false);
        desc.setOpaque(false);
        desc.setFont(new Font("SansSerif", Font.PLAIN, 14));
        desc.setForeground(UiUtils.TEXT_MUTED);

        panel.add(title, BorderLayout.NORTH);
        panel.add(desc, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(panel, BorderLayout.CENTER);
        wrapper.setBorder(new EmptyBorder(0, 0, 15, 0));
        return wrapper;
    }
}
