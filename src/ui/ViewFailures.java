package ui;

import model.Failure;
import service.FailureService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class ViewFailures extends JFrame {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] { "Failure ID", "Failure Time", "Severity" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final FailureService failureService = new FailureService();
    private final JComboBox<String> severityFilter = new JComboBox<>(new String[] { "ALL", "HIGH", "MEDIUM", "LOW" });
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    public ViewFailures(JFrame parent) {
        setTitle("View Failures");
        setSize(840, 500);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = UiUtils.createRootPanel();

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiUtils.createPageTitle("Failure Records"), BorderLayout.WEST);

        JPanel mainCard = UiUtils.createCardPanel("All Failure Entries", new BorderLayout(12, 12));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topBar.setOpaque(false);

        JLabel filterLabel = new JLabel("Severity:");
        UiUtils.styleComboBox(severityFilter);

        JButton applyBtn = UiUtils.createPrimaryButton("Apply");
        JButton resetBtn = new JButton("Reset");
        JButton refreshBtn = new JButton("Refresh");

        UiUtils.styleSecondaryButton(resetBtn);
        UiUtils.styleSecondaryButton(refreshBtn);

        topBar.add(filterLabel);
        topBar.add(severityFilter);
        topBar.add(applyBtn);
        topBar.add(resetBtn);
        topBar.add(refreshBtn);

        UiUtils.styleTable(table);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = UiUtils.wrapTable(table);

        mainCard.add(topBar, BorderLayout.NORTH);
        mainCard.add(scrollPane, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(mainCard, BorderLayout.CENTER);

        setContentPane(root);

        applyBtn.addActionListener(e -> applyFilter());
        resetBtn.addActionListener(e -> resetFilter());
        refreshBtn.addActionListener(e -> loadFailures());

        loadFailures();
    }

    private void loadFailures() {
        UiUtils.runInBackground(this, () -> {
            List<Failure> list = failureService.getAllFailures();
            return list;
        }, list -> {
            model.setRowCount(0);
            for (Failure f : list) {
                model.addRow(new Object[] {
                        f.getFailureId(),
                        f.getFailureTime(),
                        f.getSeverity()
                });
            }
            applyFilter();
        }, ex -> UiUtils.showError(this, ex, "Failed to load failures."));
    }

    private void applyFilter() {
        String selected = ((String) severityFilter.getSelectedItem()).toUpperCase();
        if ("ALL".equals(selected)) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("^" + selected + "$", 2));
        }
    }

    private void resetFilter() {
        severityFilter.setSelectedIndex(0);
        sorter.setRowFilter(null);
    }
}