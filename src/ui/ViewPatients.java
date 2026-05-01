package ui;

import model.Patient;
import service.PatientService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewPatients extends JFrame {
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Patient ID", "Name", "Age", "Gender"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final PatientService patientService = new PatientService();

    public ViewPatients(JFrame parent) {
        setTitle("View Patients");
        setSize(700, 420);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel root = UiUtils.createRootPanel();

        JButton refreshBtn = UiUtils.createPrimaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadPatients());

        root.add(refreshBtn, BorderLayout.NORTH);
        UiUtils.styleTable(table);
        root.add(new JScrollPane(table), BorderLayout.CENTER);
        setContentPane(root);

        loadPatients();
    }

    private void loadPatients() {
        UiUtils.runInBackground(this, () -> {
            List<Patient> patients = patientService.getAllPatients();
            return patients;
        }, patients -> {
            model.setRowCount(0);
            for (Patient p : patients) {
                model.addRow(new Object[]{p.getPatientId(), p.getName(), p.getAge(), p.getGender()});
            }
        }, ex -> UiUtils.showError(this, ex, "Failed to load patients."));
    }
}
