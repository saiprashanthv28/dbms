import javax.swing.*;
import javax.swing.table.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.*;
import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class SmartComplaintFrontend extends JFrame {

    // Define the complaint categories
    private final String[] categories = {
        "--- Select Category ---",
        "Infrastructure",
        "Hostel",
        "Mess/Canteen",
        "Academics",
        "Administration/Fees",
        "Safety/Security",
        "IT/Network",
        "Staff/Faculty"
    };

    private JComboBox<String> categoryComboBox;
    private JTextArea complaintTextArea;
    private JButton submitButton;
    private JLabel trackingIDLabel;
    private JLabel[] statusLabels;
    private String currentStatus = "Pending"; // Default status

    // Database connection details
    private static final String DB_URL = "jdbc:mysql://localhost:3306/smart_complaints";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    public SmartComplaintFrontend() {
        // Set up the main window (JFrame)
        setTitle("Smart Complaint Submission - Student GUI ");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 450);
        setLayout(new BorderLayout(10, 10)); // Use BorderLayout for main frame
        setLocationRelativeTo(null); // Center the window

        // --- Complaint Form Panel (Center) ---
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8); // Padding

        // 1. Category Selector
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("Complaint Category:"), gbc);

        categoryComboBox = new JComboBox<>(categories);
        categoryComboBox.setPreferredSize(new Dimension(300, 30));
        categoryComboBox.addActionListener(e -> updateStatusTracker());
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(categoryComboBox, gbc);

        // 2. Status Tracker Panel (appears below category selection)
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("Complaint Status:"), gbc);

        JPanel statusPanel = createStatusPanel();
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(statusPanel, gbc);

        // 3. Complaint Description Label
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Complaint Details:"), gbc);

        // 4. Complaint Text Area
        complaintTextArea = new JTextArea(10, 40);
        JScrollPane scrollPane = new JScrollPane(complaintTextArea);
        complaintTextArea.setLineWrap(true);
        complaintTextArea.setWrapStyleWord(true);

        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0; // Allow text area to grow
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(scrollPane, gbc);

        // 5. Tracking ID Label (initially empty)
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.0;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        formPanel.add(new JLabel("Tracking ID:"), gbc);

        trackingIDLabel = new JLabel("Not submitted yet");
        gbc.gridx = 1;
        gbc.gridy = 4;
        formPanel.add(trackingIDLabel, gbc);

        // --- Button Panel (South) ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        submitButton = new JButton("Submit Complaint");
        submitButton.setFont(new Font("Arial", Font.BOLD, 14));
        buttonPanel.add(submitButton);

        // Add action listener to the submit button
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleSubmit();
            }
        });

        // Add panels to the frame
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Handles the logic when the submit button is pressed.
     * In a real system, this would send data to the backend via JDBC Connector.
     */
    private void handleSubmit() {
        String category = (String) categoryComboBox.getSelectedItem();
        String details = complaintTextArea.getText().trim();

        if (category.equals("--- Select Category ---")) {
            JOptionPane.showMessageDialog(this, "Please select a complaint category.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (details.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complaint details cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // --- Database Processing ---

        String simulatedID = "CMP" + System.currentTimeMillis() % 10000;

        // Save complaint to database
        if (saveComplaintToDB(category, details, simulatedID, "Pending")) {
            // Update Tracking ID
            trackingIDLabel.setText(simulatedID);

            // Update status to Pending (default)
            updateStatus("Pending");
        } else {
            JOptionPane.showMessageDialog(this, "Failed to save complaint to database. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Step 1: Show success message with Tracking ID (custom dialog to allow copying)
        showSuccessDialog(category, details, simulatedID);

        // Step 2: Show tracking ID entry dialog
        showTrackingIDDialog();

        // Clear the form after submission
        categoryComboBox.setSelectedIndex(0);
        complaintTextArea.setText("");
    }

    /**
     * Shows a custom success dialog with copyable Tracking ID.
     * @param category The complaint category.
     * @param details The complaint details.
     * @param simulatedID The generated Tracking ID.
     */
    private void showSuccessDialog(String category, String details, String simulatedID) {
        JDialog dialog = new JDialog(this, "Submission Complete", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(new JLabel("Complaint Submitted Successfully!"), gbc);

        gbc.gridy = 1;
        panel.add(new JLabel("Category: " + category), gbc);

        gbc.gridy = 2;
        panel.add(new JLabel("Details: " + details.substring(0, Math.min(details.length(), 30)) + "..."), gbc);

        gbc.gridy = 3;
        panel.add(new JLabel("Tracking ID:"), gbc);

        JTextField idField = new JTextField(simulatedID);
        idField.setEditable(false);
        idField.setBackground(Color.WHITE);
        gbc.gridy = 4;
        panel.add(idField, gbc);

        JButton copyBtn = new JButton("Copy ID");
        copyBtn.addActionListener(e -> {
            idField.selectAll();
            idField.copy();
            JOptionPane.showMessageDialog(dialog, "Tracking ID copied to clipboard!", "Copied", JOptionPane.INFORMATION_MESSAGE);
        });
        gbc.gridy = 5;
        panel.add(copyBtn, gbc);

        JButton okBtn = new JButton("OK");
        okBtn.addActionListener(e -> dialog.dispose());
        gbc.gridy = 6;
        panel.add(okBtn, gbc);

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    /**
     * Shows a dialog to enter the tracking ID.
     */
    private void showTrackingIDDialog() {
        JDialog dialog = new JDialog(this, "Enter Tracking ID", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(350, 150);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Enter your Tracking ID:"), gbc);

        JTextField trackingField = new JTextField(25);
        trackingField.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(trackingField, gbc);

        JButton submitBtn = new JButton("Submit");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> {
            String enteredID = trackingField.getText().trim();
            if (enteredID.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a Tracking ID.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Fetch status from database
            String status = getComplaintStatusFromDB(enteredID);
            if (status != null) {
                dialog.dispose();
                // Show status tracker with fetched status
                showStatusTrackerDialog(status);
            } else {
                JOptionPane.showMessageDialog(dialog, "Invalid Tracking ID. Please check and try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    /**
     * Shows a dialog with the complaint status tracker.
     * @param status The current status of the complaint.
     */
    private void showStatusTrackerDialog(String status) {
        // Temporarily set the status for display
        String originalStatus = currentStatus;
        updateStatus(status);

        JDialog dialog = new JDialog(this, "Complaint Status Tracker", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);

        JPanel statusPanel = createStatusPanel();
        dialog.add(statusPanel, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> {
            dialog.dispose();
            // Restore original status
            updateStatus(originalStatus);
        });
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    /**
     * Creates the status tracker panel with four stages.
     * @return JPanel containing the status indicators.
     */
    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        String[] statuses = {"Pending", "On Progress", "Accepted", "Rejected"};
        Color[] colors = {Color.YELLOW, Color.BLUE, Color.GREEN, Color.RED};
        statusLabels = new JLabel[statuses.length];

        for (int i = 0; i < statuses.length; i++) {
            final int index = i;
            final String status = statuses[i];
            final Color color = colors[i];
            // Create a small circle indicator
            JPanel circle = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (status.equals(currentStatus)) {
                        g2d.setColor(color);
                        g2d.fillOval(0, 0, 20, 20);
                    } else {
                        g2d.setColor(Color.GRAY);
                        g2d.drawOval(0, 0, 19, 19);
                    }
                }
            };
            circle.setPreferredSize(new Dimension(25, 25));
            circle.setOpaque(false);

            statusLabels[i] = new JLabel(status);
            statusLabels[i].setForeground(status.equals(currentStatus) ? Color.BLACK : Color.GRAY);
            statusLabels[i].setFont(statusLabels[i].getFont().deriveFont(status.equals(currentStatus) ? Font.BOLD : Font.PLAIN));

            JPanel statusItem = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            statusItem.add(circle);
            statusItem.add(statusLabels[i]);
            statusPanel.add(statusItem);
        }
        return statusPanel;
    }

    /**
     * Updates the status tracker when category changes (resets to Pending).
     * To change status programmatically (e.g., from backend), call updateStatus("NewStatus").
     */
    private void updateStatusTracker() {
        // Reset to Pending when category changes
        updateStatus("Pending");
    }

    /**
     * Updates the complaint status display.
     * @param newStatus The new status: "Pending", "On Progress", "Accepted", or "Rejected".
     */
    private void updateStatus(String newStatus) {
        currentStatus = newStatus;
        // Repaint the status panel to reflect changes
        revalidate();
        repaint();
    }

    /**
     * Saves the complaint to the MySQL database.
     * @param category The complaint category.
     * @param details The complaint details.
     * @param trackingID The tracking ID.
     * @param status The status (default "Pending").
     * @return true if saved successfully, false otherwise.
     */
    private boolean saveComplaintToDB(String category, String details, String trackingID, String status) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO complaints (tracking_id, category, details, status) VALUES (?, ?, ?, ?)")) {
            stmt.setString(1, trackingID);
            stmt.setString(2, category);
            stmt.setString(3, details);
            stmt.setString(4, status);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves the complaint status from the MySQL database.
     * @param trackingID The tracking ID.
     * @return The status if found, null otherwise.
     */
    private String getComplaintStatusFromDB(String trackingID) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement stmt = conn.prepareStatement("SELECT status FROM complaints WHERE tracking_id = ?")) {
            stmt.setString(1, trackingID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("status");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
}

// User Dashboard class
static class UserDashboard extends JFrame {
    public UserDashboard() {
        setTitle("User Dashboard - Smart Complaint System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLayout(new GridLayout(3, 1, 10, 10));
        setLocationRelativeTo(null);

        JButton registerBtn = new JButton("Register Complaint");
        registerBtn.addActionListener(e -> {
            new SmartComplaintFrontend().setVisible(true);
            dispose(); // Close dashboard
        });

        JButton checkStatusBtn = new JButton("Check Complaint Status");
        checkStatusBtn.addActionListener(e -> {
            showTrackingIDDialogForUser();
        });

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            SmartComplaintFrontend.main(new String[0]); // Restart login
        });

        add(registerBtn);
        add(checkStatusBtn);
        add(logoutBtn);
    }

    private void showTrackingIDDialogForUser() {
        JDialog dialog = new JDialog(this, "Enter Tracking ID", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(350, 150);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Enter your Tracking ID:"), gbc);

        JTextField trackingField = new JTextField(25);
        trackingField.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1;
        gbc.gridy = 0;
        panel.add(trackingField, gbc);

        JButton submitBtn = new JButton("Submit");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(submitBtn, gbc);

        submitBtn.addActionListener(e -> {
            String enteredID = trackingField.getText().trim();
            if (enteredID.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter a Tracking ID.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Fetch status from database
            String status = getComplaintStatusFromDB(enteredID);
            if (status != null) {
                dialog.dispose();
                // Show status tracker with fetched status
                showStatusTrackerDialogForUser(status);
            } else {
                JOptionPane.showMessageDialog(dialog, "Invalid Tracking ID. Please check and try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(panel, BorderLayout.CENTER);
        dialog.setVisible(true);
    }

    private void showStatusTrackerDialogForUser(String status) {
        JDialog dialog = new JDialog(this, "Complaint Status Tracker", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(400, 200);
        dialog.setLocationRelativeTo(this);

        JPanel statusPanel = createStatusPanelForUser(status);
        dialog.add(statusPanel, BorderLayout.CENTER);

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(closeBtn);
        dialog.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private JPanel createStatusPanelForUser(String currentStatus) {
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        String[] statuses = {"Pending", "On Progress", "Accepted", "Rejected"};
        Color[] colors = {Color.YELLOW, Color.BLUE, Color.GREEN, Color.RED};

        for (int i = 0; i < statuses.length; i++) {
            final String status = statuses[i];
            final Color color = colors[i];
            // Create a small circle indicator
            JPanel circle = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (status.equals(currentStatus)) {
                        g2d.setColor(color);
                        g2d.fillOval(0, 0, 20, 20);
                    } else {
                        g2d.setColor(Color.GRAY);
                        g2d.drawOval(0, 0, 19, 19);
                    }
                }
            };
            circle.setPreferredSize(new Dimension(25, 25));
            circle.setOpaque(false);

            JLabel statusLabel = new JLabel(status);
            statusLabel.setForeground(status.equals(currentStatus) ? Color.BLACK : Color.GRAY);
            statusLabel.setFont(statusLabel.getFont().deriveFont(status.equals(currentStatus) ? Font.BOLD : Font.PLAIN));

            JPanel statusItem = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
            statusItem.add(circle);
            statusItem.add(statusLabel);
            statusPanel.add(statusItem);
        }
        return statusPanel;
    }

    private String getComplaintStatusFromDB(String trackingID) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_complaints", "root", "");
             PreparedStatement stmt = conn.prepareStatement("SELECT status FROM complaints WHERE tracking_id = ?")) {
            stmt.setString(1, trackingID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("status");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

// Admin Dashboard class
static class AdminDashboard extends JFrame {
    private JTable complaintsTable;
    private DefaultTableModel tableModel;

    public AdminDashboard() {
        setTitle("Admin Dashboard - Smart Complaint System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout());
        setLocationRelativeTo(null);

        // Table setup
        String[] columnNames = {"ID", "Tracking ID", "Category", "Details", "Status", "Actions"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // Only actions column editable
            }
        };
        complaintsTable = new JTable(tableModel);
        complaintsTable.getColumn("Actions").setCellRenderer(new ButtonRenderer());
        complaintsTable.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox()));

        JScrollPane scrollPane = new JScrollPane(complaintsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Refresh button
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadComplaints());
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(refreshBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            SmartComplaintFrontend.main(new String[0]); // Restart login
        });
        buttonPanel.add(logoutBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        loadComplaints();
    }

    private void loadComplaints() {
        tableModel.setRowCount(0); // Clear table
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_complaints", "root", "");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM complaints")) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String trackingID = rs.getString("tracking_id");
                String category = rs.getString("category");
                String details = rs.getString("details");
                String status = rs.getString("status");
                tableModel.addRow(new Object[]{id, trackingID, category, details, status, "Actions"});
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to load complaints.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateComplaintStatus(int id, String newStatus) {
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/smart_complaints", "root", "");
             PreparedStatement stmt = conn.prepareStatement("UPDATE complaints SET status = ? WHERE id = ?")) {
            stmt.setString(1, newStatus);
            stmt.setInt(2, id);
            stmt.executeUpdate();
            loadComplaints(); // Refresh table
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Failed to update status.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Custom renderer for buttons in table
    class ButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton acceptBtn = new JButton("Accept");
        private JButton rejectBtn = new JButton("Reject");

        public ButtonRenderer() {
            setLayout(new FlowLayout());
            add(acceptBtn);
            add(rejectBtn);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    // Custom editor for buttons in table
    class ButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton acceptBtn;
        private JButton rejectBtn;
        private int currentRow;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            panel = new JPanel(new FlowLayout());
            acceptBtn = new JButton("Accept");
            rejectBtn = new JButton("Reject");

            acceptBtn.addActionListener(e -> {
                fireEditingStopped();
                updateComplaintStatus((Integer) tableModel.getValueAt(currentRow, 0), "Accepted");
            });

            rejectBtn.addActionListener(e -> {
                fireEditingStopped();
                updateComplaintStatus((Integer) tableModel.getValueAt(currentRow, 0), "Rejected");
            });

            panel.add(acceptBtn);
            panel.add(rejectBtn);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            currentRow = row;
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "Actions";
        }
    }
}

    public static void main(String[] args) {
        // Role-based login
        String role = null;
        boolean loggedIn = false;
        while (!loggedIn) {
            // Select role
            String[] options = {"Admin", "User"};
            int choice = JOptionPane.showOptionDialog(null, "Select your role:", "Login", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
            if (choice == JOptionPane.CLOSED_OPTION) {
                System.exit(0);
            }
            role = options[choice];

            // Enter credentials based on role
            String username = JOptionPane.showInputDialog(null, "Enter Username:", "Login - " + role, JOptionPane.QUESTION_MESSAGE);
            if (username == null) {
                System.exit(0);
            }
            String password = JOptionPane.showInputDialog(null, "Enter Password:", "Login - " + role, JOptionPane.QUESTION_MESSAGE);
            if (password == null) {
                System.exit(0);
            }

            // Validate credentials
            if ("Admin".equals(role) && "admin".equals(username) && "admin123".equals(password)) {
                loggedIn = true;
            } else if ("User".equals(role) && "user".equals(username) && "user123".equals(password)) {
                loggedIn = true;
            } else {
                JOptionPane.showMessageDialog(null, "Invalid username or password. Please try again.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }

        // Launch appropriate dashboard
        final String finalRole = role;
        SwingUtilities.invokeLater(() -> {
            if ("Admin".equals(finalRole)) {
                AdminDashboard adminDash = new AdminDashboard();
                adminDash.setVisible(true);
            } else {
                UserDashboard userDash = new UserDashboard();
                userDash.setVisible(true);
            }
        });
    }
}
