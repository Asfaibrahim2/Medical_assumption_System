package ui;

import model.AssumptionRow;
import service.AssumptionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class AssumptionManagement extends JFrame {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] { "Assumption ID", "Type", "Expected Time", "Risk Level", "Action ID", "Status" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final AssumptionService assumptionService = new AssumptionService();
    private final JComboBox<String> statusFilter = new JComboBox<>(
            new String[] { "ALL", "PENDING", "COMPLETED", "FAILED", "OVERDUE" });
    private final JComboBox<String> riskFilter = new JComboBox<>(new String[] { "ALL", "HIGH", "MEDIUM", "LOW" });
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    public AssumptionManagement(JFrame parent) {
        setTitle("Assumption Management");
        setSize(1040, 560);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = UiUtils.createRootPanel();

        JLabel title = UiUtils.createPageTitle("Assumption Management");

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);

        JPanel topCard = UiUtils.createCardPanel("Assumptions Dashboard", new BorderLayout(12, 12));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);

        JLabel statusLabel = new JLabel("Status:");
        JLabel riskLabel = new JLabel("Risk:");
        UiUtils.styleComboBox(statusFilter);
        UiUtils.styleComboBox(riskFilter);

        JButton applyBtn = UiUtils.createPrimaryButton("Apply Filters");
        JButton resetBtn = new JButton("Reset");
        JButton refreshBtn = new JButton("Refresh");
        JButton markCompletedBtn = UiUtils.createSuccessButton("Mark Completed");
        JButton markFailedBtn = UiUtils.createDangerButton("Mark Failed");

        UiUtils.styleSecondaryButton(resetBtn);
        UiUtils.styleSecondaryButton(refreshBtn);

        filters.add(statusLabel);
        filters.add(statusFilter);
        filters.add(riskLabel);
        filters.add(riskFilter);
        filters.add(applyBtn);
        filters.add(resetBtn);
        filters.add(refreshBtn);
        filters.add(markCompletedBtn);
        filters.add(markFailedBtn);

        UiUtils.styleTable(table);
        table.setRowSorter(sorter);
        JScrollPane scrollPane = UiUtils.wrapTable(table);

        topCard.add(filters, BorderLayout.NORTH);
        topCard.add(scrollPane, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(topCard, BorderLayout.CENTER);
        setContentPane(root);

        applyBtn.addActionListener(e -> applyFilters());
        resetBtn.addActionListener(e -> resetFilters());
        refreshBtn.addActionListener(e -> loadAssumptions());
        markCompletedBtn.addActionListener(e -> updateSelected("Completed"));
        markFailedBtn.addActionListener(e -> updateSelected("Failed"));

        loadAssumptions();
    }

    private void loadAssumptions() {
        UiUtils.runInBackground(this, () -> {
            List<AssumptionRow> list = assumptionService.getAssumptionsWithStatus();
            return list;
        }, list -> {
            model.setRowCount(0);
            for (AssumptionRow a : list) {
                model.addRow(new Object[] {
                        a.getAssumptionId(),
                        a.getAssumptionType(),
                        a.getExpectedTime(),
                        a.getRiskLevel(),
                        a.getActionId(),
                        a.getStatusValue()
                });
            }
            applyFilters();
        }, ex -> UiUtils.showError(this, ex, "Failed to load assumptions."));
    }

    private void applyFilters() {
        RowFilter<DefaultTableModel, Object> combined = new RowFilter<DefaultTableModel, Object>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                String status = entry.getStringValue(5) == null ? "" : entry.getStringValue(5).toUpperCase();
                String risk = entry.getStringValue(3) == null ? "" : entry.getStringValue(3).toUpperCase();

                String selectedStatus = ((String) statusFilter.getSelectedItem()).toUpperCase();
                String selectedRisk = ((String) riskFilter.getSelectedItem()).toUpperCase();

                boolean statusMatch = selectedStatus.equals("ALL") || status.equals(selectedStatus);
                boolean riskMatch = selectedRisk.equals("ALL") || risk.equals(selectedRisk);

                return statusMatch && riskMatch;
            }
        };
        sorter.setRowFilter(combined);
    }

    private void resetFilters() {
        statusFilter.setSelectedIndex(0);
        riskFilter.setSelectedIndex(0);
        applyFilters();
    }

    private void updateSelected(String newStatus) {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            UiUtils.showInfo(this, "Please select an assumption row first.");
            return;
        }

        int row = table.convertRowIndexToModel(viewRow);
        int assumptionId = (int) model.getValueAt(row, 0);

        UiUtils.runInBackground(this,
                () -> assumptionService.updateAssumptionStatus(assumptionId, newStatus),
                failureId -> {
                    if (failureId != null) {
                        UiUtils.showInfo(this,
                                "Status updated to Failed.\nAuto-created failure_id = " + failureId +
                                        "\nAuto-created a RISK_SCORE entry too.");
                    } else {
                        UiUtils.showInfo(this, "Status updated to " + newStatus + ".");
                    }
                    loadAssumptions();
                },
                ex -> UiUtils.showError(this, ex, "Failed to update assumption status."));
    }
}