package ui;

import db.DBConnection;
import service.AnalyticsService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

public class MainApp extends JFrame {

    private final AnalyticsService analyticsService = new AnalyticsService();

    private final JLabel totalPatientsValue = createBigValueLabel("-");
    private final JLabel totalFailuresValue = createBigValueLabel("-");
    private final JLabel avgRiskValue = createBigValueLabel("-");
    private final JLabel reliabilityValue = createBigValueLabel("-");

    private final JTextArea overviewArea = new JTextArea();
    private final JTextArea alertsArea = new JTextArea();
    
    private final JPanel chartContainer = new JPanel(new GridLayout(2, 2, 10, 10));
    private final JTable deptTable = new JTable();

    public MainApp() {
        setTitle("Medical Assumption Failure Detection System - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1180, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiUtils.APP_BG);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMainContent(), BorderLayout.CENTER);

        setContentPane(root);
        loadAnalytics();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(UiUtils.SIDEBAR_BG);
        sidebar.setLayout(new BorderLayout());

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(new EmptyBorder(24, 20, 20, 20));

        JLabel appTitle = new JLabel(
                "<html><div style='color:white;font-size:18px;font-weight:bold;'>Medical Assumption<br/>Failure Detection</div></html>");
        JLabel appSub = new JLabel("Hospital workflow dashboard");
        appSub.setForeground(UiUtils.SIDEBAR_TEXT);
        appSub.setFont(new Font("SansSerif", Font.PLAIN, 12));

        top.add(appTitle);
        top.add(Box.createVerticalStrut(8));
        top.add(appSub);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setBorder(new EmptyBorder(10, 16, 20, 16));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        JButton dashboardBtn = createSidebarButton("Dashboard");
        dashboardBtn.setEnabled(false);

        JButton addPatientBtn = createSidebarButton("Add Patient");
        JButton viewPatientsBtn = createSidebarButton("View Patients");
        JButton addCareActionBtn = createSidebarButton("Add Care Action");
        JButton manageAssumptionsBtn = createSidebarButton("Manage Assumptions");
        JButton viewFailuresBtn = createSidebarButton("View Failures");
        JButton viewRiskScoresBtn = createSidebarButton("View Risk Scores");
        JButton refreshBtn = createSidebarButton("Refresh Dashboard");

        addPatientBtn.addActionListener(e -> new AddPatient(this).setVisible(true));
        viewPatientsBtn.addActionListener(e -> new ViewPatients(this).setVisible(true));
        addCareActionBtn.addActionListener(e -> new AddCareAction(this).setVisible(true));
        manageAssumptionsBtn.addActionListener(e -> new AssumptionManagement(this).setVisible(true));
        viewFailuresBtn.addActionListener(e -> new ViewFailures(this).setVisible(true));
        viewRiskScoresBtn.addActionListener(e -> new RiskScoreView(this).setVisible(true));
        refreshBtn.addActionListener(e -> loadAnalytics());

        menu.add(sectionLabel("MAIN"));
        menu.add(Box.createVerticalStrut(8));
        menu.add(dashboardBtn);
        menu.add(Box.createVerticalStrut(16));

        menu.add(sectionLabel("OPERATIONS"));
        menu.add(Box.createVerticalStrut(8));
        JButton systemGuideBtn = createSidebarButton("System Guide");
        systemGuideBtn.addActionListener(e -> new HowItWorksDialog(this).setVisible(true));

        menu.add(addPatientBtn);
        menu.add(Box.createVerticalStrut(8));
        menu.add(viewPatientsBtn);
        menu.add(Box.createVerticalStrut(8));
        menu.add(addCareActionBtn);
        menu.add(Box.createVerticalStrut(8));
        menu.add(manageAssumptionsBtn);
        menu.add(Box.createVerticalStrut(8));
        menu.add(viewFailuresBtn);
        menu.add(Box.createVerticalStrut(8));
        menu.add(viewRiskScoresBtn);
        menu.add(Box.createVerticalStrut(18));
        menu.add(sectionLabel("TOOLS"));
        menu.add(Box.createVerticalStrut(8));
        menu.add(systemGuideBtn);
        menu.add(Box.createVerticalStrut(8));
        menu.add(refreshBtn);

        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);
        return sidebar;
    }

    private JPanel buildMainContent() {
        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(UiUtils.APP_BG);
        main.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleWrap = new JPanel();
        titleWrap.setOpaque(false);
        titleWrap.setLayout(new BoxLayout(titleWrap, BoxLayout.Y_AXIS));

        JLabel pageTitle = UiUtils.createPageTitle("Dashboard Overview");

        JLabel subtitle = new JLabel("Monitor patient flow assumptions, failures, and risk signals");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(UiUtils.TEXT_MUTED);

        titleWrap.add(pageTitle);
        titleWrap.add(Box.createVerticalStrut(4));
        titleWrap.add(subtitle);

        JButton refreshTopBtn = UiUtils.createPrimaryButton("Refresh Analytics");
        refreshTopBtn.addActionListener(e -> loadAnalytics());

        header.add(titleWrap, BorderLayout.WEST);
        header.add(refreshTopBtn, BorderLayout.EAST);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 16));
        kpiGrid.setOpaque(false);
        kpiGrid.add(UiUtils.createKpiCard("Total Patients", "Loading...", UiUtils.PRIMARY));
        kpiGrid.add(UiUtils.createKpiCard("Total Failures", "Loading...", UiUtils.DANGER));
        kpiGrid.add(UiUtils.createKpiCard("Avg Risk Score", "Loading...", UiUtils.WARNING));
        kpiGrid.add(UiUtils.createKpiCard("Reliability", "Loading...", UiUtils.SUCCESS));
        
        // We need to replace the labels in kpiGrid with our stored labels so they update.
        kpiGrid.removeAll();
        kpiGrid.add(createCustomKpiCard("Total Patients", totalPatientsValue, UiUtils.PRIMARY));
        kpiGrid.add(createCustomKpiCard("Total Failures", totalFailuresValue, UiUtils.DANGER));
        kpiGrid.add(createCustomKpiCard("Avg Risk Score", avgRiskValue, UiUtils.WARNING));
        kpiGrid.add(createCustomKpiCard("Reliability", reliabilityValue, UiUtils.SUCCESS));

        JPanel lowerGrid = new JPanel(new GridLayout(1, 2, 18, 18));
        lowerGrid.setOpaque(false);

        JPanel left = new JPanel(new GridLayout(2, 1, 16, 16));
        left.setOpaque(false);

        JPanel overviewCard = UiUtils.createCardPanel("Operational Summary", new BorderLayout());
        setupTextArea(overviewArea);
        overviewCard.add(new JScrollPane(overviewArea), BorderLayout.CENTER);

        JPanel quickActionsCard = UiUtils.createCardPanel("Quick Actions", new BorderLayout());
        quickActionsCard.add(buildQuickActions(), BorderLayout.CENTER);

        left.add(overviewCard);
        left.add(quickActionsCard);

        JPanel right = new JPanel(new GridLayout(2, 1, 16, 16));
        right.setOpaque(false);

        JPanel alertsCard = UiUtils.createCardPanel("Alerts & Recommendations", new BorderLayout());
        setupTextArea(alertsArea);
        alertsCard.add(new JScrollPane(alertsArea), BorderLayout.CENTER);

        JPanel chartCard = UiUtils.createCardPanel("Visual Insight Area", new BorderLayout());
        chartContainer.setOpaque(false);
        chartCard.add(chartContainer, BorderLayout.CENTER);
        
        JPanel deptCard = UiUtils.createCardPanel("Department-Wise Failures & Risks", new BorderLayout());
        UiUtils.styleTable(deptTable);
        deptCard.add(UiUtils.wrapTable(deptTable), BorderLayout.CENTER);

        right.add(alertsCard);
        right.add(deptCard);

        lowerGrid.add(left);
        lowerGrid.add(right);

        JPanel body = new JPanel(new BorderLayout(18, 18));
        body.setOpaque(false);
        body.add(kpiGrid, BorderLayout.NORTH);
        body.add(lowerGrid, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(body, BorderLayout.CENTER);

        return main;
    }
    
    private JPanel createCustomKpiCard(String title, JLabel valueLabel, Color accent) {
        JPanel card = UiUtils.createKpiCard(title, " ", accent);
        // Replace the dummy label safely
        for (Component c : card.getComponents()) {
            if (c instanceof JLabel && " ".equals(((JLabel) c).getText())) {
                card.remove(c);
                break;
            }
        }
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(UiUtils.TEXT_PRIMARY);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildQuickActions() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 12, 12));
        panel.setOpaque(false);

        JButton addPatient = UiUtils.createPrimaryButton("Add New Patient");
        JButton addCareAction = UiUtils.createPrimaryButton("Log Care Action");
        JButton manageAssumption = new JButton("Review Assumptions");
        UiUtils.styleSecondaryButton(manageAssumption);
        JButton failures = new JButton("Open Failure Records");
        UiUtils.styleSecondaryButton(failures);
        
        JButton loadDemo = new JButton("Load Demo Data");
        UiUtils.styleSecondaryButton(loadDemo);

        addPatient.addActionListener(e -> new AddPatient(this).setVisible(true));
        addCareAction.addActionListener(e -> new AddCareAction(this).setVisible(true));
        manageAssumption.addActionListener(e -> new AssumptionManagement(this).setVisible(true));
        failures.addActionListener(e -> new ViewFailures(this).setVisible(true));
        loadDemo.addActionListener(e -> loadDemoData());

        panel.add(addPatient);
        panel.add(addCareAction);
        panel.add(manageAssumption);
        panel.add(failures);
        panel.add(loadDemo);

        return panel;
    }

    private JLabel createBigValueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 28));
        label.setForeground(UiUtils.TEXT_PRIMARY);
        return label;
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UiUtils.SIDEBAR_TEXT);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        return label;
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setFocusPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(30, 41, 59));
        button.setBorder(new EmptyBorder(10, 14, 10, 14));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void setupTextArea(JTextArea area) {
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 14));
        area.setForeground(UiUtils.TEXT_PRIMARY);
        area.setBackground(UiUtils.CARD_BG);
        area.setBorder(new EmptyBorder(8, 4, 4, 4));
    }

    private void loadAnalytics() {
        totalPatientsValue.setText("Loading...");
        totalFailuresValue.setText("Loading...");
        avgRiskValue.setText("Loading...");
        reliabilityValue.setText("Loading...");

        overviewArea.setText("Loading operational summary...");
        alertsArea.setText("Loading alerts and recommendations...");
        
        chartContainer.removeAll();
        chartContainer.revalidate();
        chartContainer.repaint();

        UiUtils.runInBackground(this, () -> {
            int patients = analyticsService.totalPatients();
            int failures = analyticsService.totalFailures();
            Double avg = analyticsService.averageRiskScore();
            double reliability = analyticsService.reliabilityScore();
            
            Map<String, Integer> statusCounts = analyticsService.getAssumptionStatusCounts();
            Map<String, Integer> riskCounts = analyticsService.getRiskLevelCounts();
            
            Map<String, Integer> deptFailures = analyticsService.getDepartmentFailureCounts();
            Map<String, Double> deptRisks = analyticsService.getDepartmentAverageRisk();

            return new Object[] { patients, failures, avg, reliability, statusCounts, riskCounts, deptFailures, deptRisks };
        }, result -> {
            int patients = (int) result[0];
            int failures = (int) result[1];
            Double avg = (Double) result[2];
            double reliability = (double) result[3];
            
            @SuppressWarnings("unchecked")
            Map<String, Integer> statusCounts = (Map<String, Integer>) result[4];
            @SuppressWarnings("unchecked")
            Map<String, Integer> riskCounts = (Map<String, Integer>) result[5];
            @SuppressWarnings("unchecked")
            Map<String, Integer> deptFailures = (Map<String, Integer>) result[6];
            @SuppressWarnings("unchecked")
            Map<String, Double> deptRisks = (Map<String, Double>) result[7];

            totalPatientsValue.setText(String.valueOf(patients));
            totalFailuresValue.setText(String.valueOf(failures));
            avgRiskValue.setText(avg == null ? "N/A" : String.format("%.2f", avg));
            reliabilityValue.setText(String.format("%.1f%%", reliability));

            overviewArea.setText(
                    "• Total registered patients: " + patients + "\n\n" +
                            "• Total recorded failures: " + failures + "\n\n" +
                            "• Average risk score: " + (avg == null ? "N/A" : String.format("%.2f", avg)) + "\n\n" +
                            "• Dashboard reliability estimate: " + String.format("%.1f%%", reliability) + "\n\n" +
                            "This dashboard helps administrators observe workflow reliability, assumption breakdowns, and risk patterns in care delivery.");

            alertsArea.setText(
                    "1. Review assumption records regularly to identify hidden workflow failures.\n\n" +
                            "2. High failure counts can indicate delayed follow-ups, incomplete tests, or communication gaps.\n\n"
                            +
                            "3. Use the 'Manage Assumptions' module to verify, complete, or flag assumptions.\n\n" +
                            "4. Use 'View Failures' and 'View Risk Scores' to monitor patterns and severity trends.");
                            
            // Update charts
            Map<String, Color> statusColors = new HashMap<>();
            statusColors.put("Pending", UiUtils.WARNING);
            statusColors.put("Completed", UiUtils.SUCCESS);
            statusColors.put("Failed", UiUtils.DANGER);
            chartContainer.add(new SimpleBarChart("Assumption Status", statusCounts, statusColors));
            
            Map<String, Color> riskColors = new HashMap<>();
            riskColors.put("HIGH", UiUtils.DANGER);
            riskColors.put("MEDIUM", UiUtils.WARNING);
            riskColors.put("LOW", UiUtils.SUCCESS);
            chartContainer.add(new SimplePieChart(riskCounts, riskColors));
            
            // Add Department Failures Chart
            Map<String, Color> deptColors = new HashMap<>();
            chartContainer.add(new SimpleBarChart("Dept Failures", deptFailures, deptColors));
            
            chartContainer.revalidate();
            chartContainer.repaint();
            
            // Update Department table
            javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(
                    new String[]{"Department", "Failures", "Avg Risk Score"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) { return false; }
            };
            
            java.util.Set<String> allDepts = new java.util.HashSet<>();
            allDepts.addAll(deptFailures.keySet());
            allDepts.addAll(deptRisks.keySet());
            
            for (String dept : allDepts) {
                Integer fCount = deptFailures.getOrDefault(dept, 0);
                Double rAvg = deptRisks.get(dept);
                model.addRow(new Object[]{dept, fCount, rAvg == null ? "0.00" : String.format("%.2f", rAvg)});
            }
            deptTable.setModel(model);
            
        }, ex -> {
            totalPatientsValue.setText("DB Error");
            totalFailuresValue.setText("DB Error");
            avgRiskValue.setText("DB Error");
            reliabilityValue.setText("DB Error");
            overviewArea.setText("Unable to load dashboard summary.");
            alertsArea.setText("Unable to load dashboard recommendations.");
            UiUtils.showError(this, ex, "Failed to load dashboard analytics.");
        });
    }

    private void loadDemoData() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "This will inject massive demo data into your database and delete previous test entries.\nAre you sure?",
                "Load Demo Data", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        UiUtils.runInBackground(this, () -> {
            try (Connection conn = DBConnection.getInstance().getConnection();
                 Statement stmt = conn.createStatement()) {
                
                BufferedReader reader = new BufferedReader(new FileReader("database/data.sql"));
                String line;
                StringBuilder sqlBuilder = new StringBuilder();

                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("--")) continue;
                    
                    sqlBuilder.append(line).append(" ");
                    if (line.endsWith(";")) {
                        String sql = sqlBuilder.toString().replace(";", "").trim();
                        if (!sql.isEmpty() && !sql.equalsIgnoreCase("COMMIT")) {
                            try {
                                stmt.executeUpdate(sql);
                            } catch (Exception ignored) { }
                        }
                        sqlBuilder.setLength(0);
                    }
                }
                reader.close();
                // conn.commit(); removed due to auto-commit enabled
            }
            return null;
        }, result -> {
            JOptionPane.showMessageDialog(this, "Demo data successfully injected! Refreshing dashboard...", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadAnalytics();
        }, ex -> {
            UiUtils.showError(this, ex, "Failed to load demo data.");
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UiUtils.setSystemLookAndFeel();
            DBLoginDialog loginDialog = new DBLoginDialog(null);
            loginDialog.setVisible(true);

            if (loginDialog.isConnected()) {
                new MainApp().setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}