package ui;

import db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Small startup dialog to collect DB credentials and validate once.
 */
public class DBLoginDialog extends JDialog {
    private final JTextField urlField = new JTextField("jdbc:oracle:thin:@localhost:1521:XE", 30);
    private final JTextField usernameField = new JTextField("asfa", 20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private boolean connected = false;

    public DBLoginDialog(Frame owner) {
        super(owner, "Database Login", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(540, 260);
        setLocationRelativeTo(owner);

        JPanel root = UiUtils.createRootPanel();
        JPanel form = UiUtils.createCardPanel("Enter Oracle Credentials", new GridLayout(3, 2, 10, 10));

        form.add(new JLabel("DB URL:"));
        form.add(urlField);
        form.add(new JLabel("Username:"));
        form.add(usernameField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton cancelBtn = new JButton("Exit");
        JButton connectBtn = UiUtils.createPrimaryButton("Connect");
        actions.add(cancelBtn);
        actions.add(connectBtn);

        cancelBtn.addActionListener(e -> {
            connected = false;
            dispose();
        });
        connectBtn.addActionListener(e -> connectNow());

        root.add(form, BorderLayout.CENTER);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void connectNow() {
        String url = urlField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (url.isEmpty() || username.isEmpty() || password.trim().isEmpty()) {
            UiUtils.showInfo(this, "Please fill URL, username, and password.");
            return;
        }

        // Helper: if user pastes ":thin:@//host:port/service", normalize it.
        if (url.startsWith(":thin:@")) {
            url = "jdbc:oracle" + url;
        }
        if (!url.startsWith("jdbc:oracle:")) {
            UiUtils.showInfo(this,
                    "DB URL must start with jdbc:oracle:. Example:\njdbc:oracle:thin:@//192.168.31.24:1521/xepdb1");
            return;
        }

        List<String> candidates = buildCandidateUrls(url);
        Exception lastError = null;

        for (String candidate : candidates) {
            DBConnection.setRuntimeCredentials(candidate, username, password);
            try (Connection ignored = DBConnection.getInstance().getConnection()) {
                connected = true;
                urlField.setText(candidate); // keep the working URL visible
                UiUtils.showInfo(this, "Database connection successful.");
                dispose();
                return;
            } catch (Exception ex) {
                lastError = ex;
            }
        }

        connected = false;
        if (lastError == null) {
            UiUtils.showInfo(this, "Database connection failed for unknown reason.");
        } else {
            UiUtils.showError(this, lastError, "Database connection failed.");
        }
    }

    private List<String> buildCandidateUrls(String baseUrl) {
        Set<String> urls = new LinkedHashSet<>();
        urls.add(baseUrl);

        // Service name switches (xepdb1 <-> XE)
        if (baseUrl.toLowerCase().endsWith("/xepdb1")) {
            urls.add(baseUrl.substring(0, baseUrl.length() - "/xepdb1".length()) + "/XE");
        } else if (baseUrl.endsWith("/XE") || baseUrl.endsWith("/xe")) {
            urls.add(baseUrl.substring(0, baseUrl.lastIndexOf('/') + 1) + "xepdb1");
        } else if (baseUrl.endsWith(":XE") || baseUrl.endsWith(":xe")) {
            urls.add(baseUrl.substring(0, baseUrl.lastIndexOf(':') + 1) + "xepdb1");
        } else {
            urls.add("jdbc:oracle:thin:@localhost:1521/xepdb1");
            urls.add("jdbc:oracle:thin:@localhost:1521/XE");
        }

        return new ArrayList<>(urls);
    }

    public boolean isConnected() {
        return connected;
    }
}
