package ui;

import model.RiskScore;
import service.RiskScoreService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class RiskScoreView extends JFrame {

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[] { "Risk ID", "Score Value", "Calculated Date", "Failure ID" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final RiskScoreService riskScoreService = new RiskScoreService();
    private final JComboBox<String> scoreFilter = new JComboBox<>(new String[] {
            "ALL", ">= 80", "50 - 79", "< 50"
    });
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);

    public RiskScoreView(JFrame parent) {
        setTitle("View Risk Scores");
        setSize(920, 520);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = UiUtils.createRootPanel();

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiUtils.createPageTitle("Risk Score Records"), BorderLayout.WEST);

        JPanel mainCard = UiUtils.createCardPanel("All Calculated Risk Scores", new BorderLayout(12, 12));

        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        topBar.setOpaque(false);

        JLabel filterLabel = new JLabel("Score Range:");
        UiUtils.styleComboBox(scoreFilter);

        JButton applyBtn = UiUtils.createPrimaryButton("Apply");
        JButton resetBtn = new JButton("Reset");
        JButton refreshBtn = new JButton("Refresh");

        UiUtils.styleSecondaryButton(resetBtn);
        UiUtils.styleSecondaryButton(refreshBtn);

        topBar.add(filterLabel);
        topBar.add(scoreFilter);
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
        refreshBtn.addActionListener(e -> loadRiskScores());

        loadRiskScores();
    }

    private void loadRiskScores() {
        UiUtils.runInBackground(this, () -> {
            List<RiskScore> list = riskScoreService.getAllRiskScores();
            return list;
        }, list -> {
            model.setRowCount(0);
            for (RiskScore r : list) {
                model.addRow(new Object[] {
                        r.getRiskId(),
                        r.getScoreValue(),
                        r.getCalculatedDate(),
                        r.getFailureId()
                });
            }
            applyFilter();
        }, ex -> UiUtils.showError(this, ex, "Failed to load risk scores."));
    }

    private void applyFilter() {
        String selected = (String) scoreFilter.getSelectedItem();

        sorter.setRowFilter(new RowFilter<DefaultTableModel, Object>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                Object scoreObj = entry.getValue(1);
                if (scoreObj == null)
                    return "ALL".equals(selected);

                double score;
                try {
                    score = Double.parseDouble(scoreObj.toString());
                } catch (NumberFormatException e) {
                    return false;
                }

                if ("ALL".equals(selected))
                    return true;
                if (">= 80".equals(selected))
                    return score >= 80;
                if ("50 - 79".equals(selected))
                    return score >= 50 && score <= 79;
                if ("< 50".equals(selected))
                    return score < 50;

                return true;
            }
        });
    }

    private void resetFilter() {
        scoreFilter.setSelectedIndex(0);
        sorter.setRowFilter(null);
    }
}