package ui;

import service.PatientService;

import javax.swing.*;
import java.awt.*;

public class AddPatient extends JFrame {
    private final JTextField patientIdField = new JTextField(15);
    private final JTextField nameField = new JTextField(15);
    private final JTextField ageField = new JTextField(15);
    private final JComboBox<String> genderBox = new JComboBox<>(new String[]{"Male", "Female", "Other"});

    private final PatientService patientService = new PatientService();
    private final JButton saveBtn = UiUtils.createPrimaryButton("Save");
    private final JButton clearBtn = new JButton("Clear");

    public AddPatient(JFrame parent) {
        setTitle("Add Patient");
        setSize(460, 340);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = UiUtils.createRootPanel();

        JPanel form = UiUtils.createCardPanel("Patient Details", new GridLayout(4, 2, 10, 10));
        form.add(new JLabel("Patient ID:"));
        form.add(patientIdField);
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Age:"));
        form.add(ageField);
        form.add(new JLabel("Gender:"));
        form.add(genderBox);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        UiUtils.styleSecondaryButton(clearBtn);
        actions.add(clearBtn);
        actions.add(saveBtn);

        clearBtn.addActionListener(e -> {
            patientIdField.setText("");
            nameField.setText("");
            ageField.setText("");
            genderBox.setSelectedIndex(0);
        });

        saveBtn.addActionListener(e -> onSave());

        panel.add(form, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        setContentPane(panel);
    }

    private void onSave() {
        try {
            int patientId = UiUtils.parseIntField(patientIdField, "patient_id");
            String name = UiUtils.requireText(nameField, "name");
            int age = UiUtils.parseIntField(ageField, "age");
            String gender = (String) genderBox.getSelectedItem();

            if (age < 0 || age > 120) {
                throw new IllegalArgumentException("age must be between 0 and 120.");
            }

            saveBtn.setEnabled(false);
            UiUtils.runInBackground(this, () -> {
                patientService.addPatient(patientId, name, age, gender);
                return null;
            }, ignored -> {
                saveBtn.setEnabled(true);
                UiUtils.showInfo(this, "Patient inserted successfully.");
            }, ex -> {
                saveBtn.setEnabled(true);
                UiUtils.showError(this, ex, "Failed to insert patient.");
            });
        } catch (IllegalArgumentException ex) {
            UiUtils.showError(this, ex, "Validation error.");
        }
    }
}
