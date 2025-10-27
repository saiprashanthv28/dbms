import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.*;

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
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(categoryComboBox, gbc);

        // 2. Complaint Description Label
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(new JLabel("Complaint Details:"), gbc);

        // 3. Complaint Text Area
        complaintTextArea = new JTextArea(10, 40);
        JScrollPane scrollPane = new JScrollPane(complaintTextArea);
        complaintTextArea.setLineWrap(true);
        complaintTextArea.setWrapStyleWord(true);
        
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0; // Allow text area to grow
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(scrollPane, gbc);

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

        // --- Simulation of Backend Processing ---
        
        // In a real application, you would use the JDBC Connector  to:
        // 1. Establish connection to the MySQL Database.
        // 2. Prepare an SQL INSERT statement.
        // 3. Execute the statement to store the complaint.
        // 4. A unique ID would be generated (Automated Tracking).
        
        String simulatedID = "CMP" + System.currentTimeMillis() % 10000;

        String message = String.format(
            "Complaint Submitted Successfully!\n\n" +
            "Category: %s\n" +
            "Details: \"%s...\"\n" +
            "Tracking ID: %s (for real-time status tracking) ",
            category, 
            details.substring(0, Math.min(details.length(), 30)),
            simulatedID
        );
        
        JOptionPane.showMessageDialog(this, message, "Submission Complete", JOptionPane.INFORMATION_MESSAGE);

        // Clear the form after submission
        categoryComboBox.setSelectedIndex(0);
        complaintTextArea.setText("");
    }

    public static void main(String[] args) {
        // Ensure the GUI is created on the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            new SmartComplaintFrontend().setVisible(true);
        });
    }
}