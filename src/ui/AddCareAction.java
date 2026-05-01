package ui;

import service.AssumptionService;
import service.CareActionService;

import javax.swing.*;
import java.awt.*;

public class AddCareAction extends JFrame {

    private final JTextField actionIdField = new JTextField(15);
    private final JTextField actionTypeField = new JTextField(15);
    private final JTextField patientIdField = new JTextField(15);
    private final JTextField doctorIdField = new JTextField(15);
    private final JTextField departmentIdField = new JTextField(15);
    private final JTextField workflowIdField = new JTextField(15);

    private final JCheckBox createAssumptionBox = new JCheckBox(
            "Also create an Assumption (Pending) for this care action", true);
    private final JTextField assumptionTypeField = new JTextField("Follow-up Verification", 15);
    private final JTextField expectedTimeField = new JTextField("48", 15);
    private final JComboBox<String> riskLevelBox = new JComboBox<>(new String[] { "HIGH", "MEDIUM", "LOW" });

    private final CareActionService careActionService = new CareActionService();
    private final AssumptionService assumptionService = new AssumptionService();

    private final JButton saveBtn = UiUtils.createPrimaryButton("Save Care Action");
    private final JButton clearBtn = new JButton("Clear");

    public AddCareAction(JFrame parent) {
        setTitle("Add Care Action");
        setSize(760, 620);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        workflowIdField.setText("1");

        UiUtils.styleTextField(actionIdField);
        UiUtils.styleTextField(actionTypeField);
        UiUtils.styleTextField(patientIdField);
        UiUtils.styleTextField(doctorIdField);
        UiUtils.styleTextField(departmentIdField);
        UiUtils.styleTextField(workflowIdField);
        UiUtils.styleTextField(assumptionTypeField);
        UiUtils.styleTextField(expectedTimeField);
        UiUtils.styleComboBox(riskLevelBox);
        UiUtils.styleCheckBox(createAssumptionBox);
        UiUtils.styleSecondaryButton(clearBtn);

        JPanel root = UiUtils.createRootPanel();

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UiUtils.createPageTitle("Add Care Action"), BorderLayout.WEST);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JPanel form = UiUtils.createCardPanel("Care Action Details", new GridLayout(6, 2, 12, 12));
        form.add(new JLabel("Action ID:"));
        form.add(actionIdField);
        form.add(new JLabel("Action Type:"));
        form.add(actionTypeField);
        form.add(new JLabel("Patient ID:"));
        form.add(patientIdField);
        form.add(new JLabel("Doctor ID:"));
        form.add(doctorIdField);
        form.add(new JLabel("Department ID:"));
        form.add(departmentIdField);
        form.add(new JLabel("Workflow ID (default 1):"));
        form.add(workflowIdField);

        JPanel assumptionPanel = UiUtils.createCardPanel("Optional Assumption", new GridLayout(4, 2, 12, 12));
        assumptionPanel.add(new JLabel("Create assumption?"));
        assumptionPanel.add(createAssumptionBox);
        assumptionPanel.add(new JLabel("Assumption Type:"));
        assumptionPanel.add(assumptionTypeField);
        assumptionPanel.add(new JLabel("Expected Time (hours):"));
        assumptionPanel.add(expectedTimeField);
        assumptionPanel.add(new JLabel("Risk Level:"));
        assumptionPanel.add(riskLevelBox);

        JPanel infoCard = UiUtils.createCardPanel("Notes", new BorderLayout());
        JTextArea noteArea = new JTextArea(
                "Use this screen to add a care action.\n" +
                        "If the checkbox is enabled, the system will also create a linked assumption in Pending state.");
        noteArea.setEditable(false);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);
        noteArea.setOpaque(false);
        noteArea.setForeground(UiUtils.TEXT_MUTED);
        infoCard.add(noteArea, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(clearBtn);
        actions.add(saveBtn);

        clearBtn.addActionListener(e -> clearForm());
        saveBtn.addActionListener(e -> onSave());

        content.add(form);
        content.add(Box.createVerticalStrut(12));
        content.add(assumptionPanel);
        content.add(Box.createVerticalStrut(12));
        content.add(infoCard);

        root.add(top, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void clearForm() {
        actionIdField.setText("");
        actionTypeField.setText("");
        patientIdField.setText("");
        doctorIdField.setText("");
        departmentIdField.setText("");
        workflowIdField.setText("1");
        createAssumptionBox.setSelected(true);
        assumptionTypeField.setText("Follow-up Verification");
        expectedTimeField.setText("48");
        riskLevelBox.setSelectedIndex(0);
    }

    private void onSave() {
        try {
            int actionId = UiUtils.parseIntField(actionIdField, "action_id");
            String actionType = UiUtils.requireText(actionTypeField, "action_type");
            int patientId = UiUtils.parseIntField(patientIdField, "patient_id");
            int doctorId = UiUtils.parseIntField(doctorIdField, "doctor_id");
            int departmentId = UiUtils.parseIntField(departmentIdField, "department_id");
            int workflowId = UiUtils.parseIntField(workflowIdField, "workflow_id");

            String assumptionType = null;
            int expectedHours = 0;
            String riskLevel = null;

            if (createAssumptionBox.isSelected()) {
                assumptionType = UiUtils.requireText(assumptionTypeField, "assumption_type");
                expectedHours = UiUtils.parseIntField(expectedTimeField, "expected_time");
                riskLevel = (String) riskLevelBox.getSelectedItem();
            }

            final boolean shouldCreateAssumption = createAssumptionBox.isSelected();
            final String finalAssumptionType = assumptionType;
            final int finalExpectedHours = expectedHours;
            final String finalRiskLevel = riskLevel;

            saveBtn.setEnabled(false);

            UiUtils.runInBackground(this, () -> {
                careActionService.addCareAction(actionId, actionType, patientId, doctorId, departmentId, workflowId);
                if (shouldCreateAssumption) {
                    return assumptionService.createAssumption(actionId, finalAssumptionType, finalExpectedHours,
                            finalRiskLevel);
                }
                return null;
            }, createdAssumptionId -> {
                saveBtn.setEnabled(true);
                if (createdAssumptionId == null) {
                    UiUtils.showInfo(this, "Care action inserted successfully.");
                } else {
                    UiUtils.showInfo(this,
                            "Care action inserted successfully.\nCreated assumption_id = " +
                                    createdAssumptionId + " (Pending).");
                }
                clearForm();
            }, ex -> {
                saveBtn.setEnabled(true);
                UiUtils.showError(this, ex, "Failed to insert care action / assumption.");
            });

        } catch (IllegalArgumentException ex) {
            UiUtils.showError(this, ex, "Validation error.");
        }
    }
}