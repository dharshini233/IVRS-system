import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import com.sun.speech.freetts.Voice;
import com.sun.speech.freetts.VoiceManager;

public class LeaveRequestPage extends JFrame {
    private String rollNo;
    private JComboBox<String> leaveTypeBox, categoryBox;
    private JTextField leaveDateField, returnDateField;
    private JTextArea reasonArea;

    public LeaveRequestPage(String rollNo) {
        this.rollNo = rollNo;

        setTitle("CIT Hostel IVRS - Leave Request");
        setSize(600, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel background = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(0, 102, 204),
                        0, getHeight(), new Color(0, 204, 255)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        background.setLayout(null);
        add(background);

        JLabel title = new JLabel("Leave Request Form", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);
        title.setBounds(0, 30, 600, 40);
        background.add(title);

        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(Color.WHITE);
        card.setBounds(100, 90, 400, 330);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 120, 215), 2, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        background.add(card);

        JLabel lblType = new JLabel("Leave Type:");
        lblType.setBounds(40, 30, 100, 25);
        lblType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(lblType);

        leaveTypeBox = new JComboBox<>(new String[]{"Home", "Outing", "Internship"});
        leaveTypeBox.setBounds(160, 30, 180, 25);
        card.add(leaveTypeBox);

        JLabel lblCategory = new JLabel("Category:");
        lblCategory.setBounds(40, 70, 100, 25);
        lblCategory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(lblCategory);

        categoryBox = new JComboBox<>(new String[]{"Special Leave", "Normal Leave", "Emergency"});
        categoryBox.setBounds(160, 70, 180, 25);
        card.add(categoryBox);

        JLabel lblLeaveDate = new JLabel("Leave Date:");
        lblLeaveDate.setBounds(40, 110, 100, 25);
        lblLeaveDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(lblLeaveDate);

        leaveDateField = new JTextField(LocalDate.now().toString());
        leaveDateField.setBounds(160, 110, 180, 25);
        card.add(leaveDateField);

        JLabel lblReturnDate = new JLabel("Return Date:");
        lblReturnDate.setBounds(40, 150, 100, 25);
        lblReturnDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(lblReturnDate);

        returnDateField = new JTextField();
        returnDateField.setBounds(160, 150, 180, 25);
        card.add(returnDateField);

        JLabel lblReason = new JLabel("Reason:");
        lblReason.setBounds(40, 190, 100, 25);
        lblReason.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(lblReason);

        reasonArea = new JTextArea();
        reasonArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(reasonArea);
        scroll.setBounds(160, 190, 180, 60);
        card.add(scroll);

        JButton submitBtn = new JButton("Submit");
        submitBtn.setBounds(140, 270, 120, 35);
        submitBtn.setBackground(new Color(0, 120, 215));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setFocusPainted(false);
        submitBtn.setBorder(BorderFactory.createEmptyBorder());
        submitBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        card.add(submitBtn);

        submitBtn.addActionListener(e -> submitLeave());
    }

    private void submitLeave() {

        String leaveType = (String) leaveTypeBox.getSelectedItem();
        String category = (String) categoryBox.getSelectedItem();
        String leaveDate = leaveDateField.getText().trim();
        String returnDate = returnDateField.getText().trim();
        String reason = reasonArea.getText().trim();

        if (reason.isEmpty() || leaveDate.isEmpty() || returnDate.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String query = "INSERT INTO leave_request (roll_no, leave_type, reason, leave_date, return_date, status) VALUES (?, ?, ?, ?, ?, 'Pending')";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, rollNo);
            ps.setString(2, leaveType + " - " + category);
            ps.setString(3, reason);
            ps.setString(4, leaveDate);
            ps.setString(5, returnDate);
            ps.executeUpdate();

            // ---- TTS Thread + IVRS -----
            new Thread(() -> {
                try {
                    System.setProperty("freetts.voices",
                            "com.sun.speech.freetts.en.us.cmu_us_kal.KevinVoiceDirectory");
                    VoiceManager vm = VoiceManager.getInstance();
                    Voice voice = vm.getVoice("kevin16");

                    if (voice != null) {
                        voice.allocate();
                        voice.speak("Leave request submitted successfully for " + leaveType +
                                " from " + leaveDate + " to " + returnDate);

                        // Asking for approval
                        voice.speak("Press 1 to approve or press 0 to reject the leave request.");

                        System.out.println("\nIVRS: Waiting for your input (1 = Approve, 0 = Reject)...");

                        java.io.BufferedReader reader = new java.io.BufferedReader(
                                new java.io.InputStreamReader(System.in));
                        String input = reader.readLine();

                        String newStatus = "Pending";

                        if ("1".equals(input)) {
                            newStatus = "Approved";
                            voice.speak("The leave request has been approved.");
                        } else if ("0".equals(input)) {
                            newStatus = "Rejected";
                            voice.speak("The leave request has been rejected.");
                        } else {
                            voice.speak("Invalid input. Keeping status pending.");
                        }

                        // Update DB
                        try (Connection conn2 = DBConnection.getConnection()) {
                            String updateQuery = "UPDATE leave_request SET status=? WHERE roll_no=? ORDER BY request_id DESC LIMIT 1";
                            PreparedStatement ps2 = conn2.prepareStatement(updateQuery);
                            ps2.setString(1, newStatus);
                            ps2.setString(2, rollNo);
                            ps2.executeUpdate();
                        }

                        System.out.println("Updated status to: " + newStatus);

                        voice.deallocate();
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }).start();

            JOptionPane.showMessageDialog(this, "✅ Leave request submitted successfully!");
            dispose();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LeaveRequestPage("22x029").setVisible(true));
    }
}
