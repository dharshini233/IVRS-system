import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LeaveHistoryPage extends JFrame {
    private final String rollNo;

    public LeaveHistoryPage(String rollNo) {
        this.rollNo = rollNo;

        // --- Frame Setup ---
        setTitle("📅 Leave History - " + rollNo);
        setSize(850, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- Main Panel with Gradient Background ---
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(220, 235, 255);
                Color color2 = new Color(250, 250, 255);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // --- Title Label ---
        JLabel title = new JLabel("Leave History", SwingConstants.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 22));
        title.setForeground(new Color(40, 60, 120));
        panel.add(title, BorderLayout.NORTH);

        // --- Table Setup ---
        String[] columns = {"Request ID", "Leave Type", "Reason", "From Date", "To Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setSelectionBackground(new Color(173, 216, 230));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));
        table.getTableHeader().setBackground(new Color(72, 133, 237));
        table.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(180, 200, 250), 2, true));
        panel.add(scrollPane, BorderLayout.CENTER);

        // --- Back Button ---
        JButton backButton = new JButton("⬅ Back to Menu");
        backButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        backButton.setBackground(new Color(72, 133, 237));
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel bottomPanel = new JPanel();
        bottomPanel.setOpaque(false);
        bottomPanel.add(backButton);
        panel.add(bottomPanel, BorderLayout.SOUTH);

        add(panel);

        // --- Load Data from Database ---
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT * FROM leave_request WHERE roll_no = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String status = rs.getString("status");
                Object[] row = {
                        rs.getInt("request_id"),
                        rs.getString("leave_type"),
                        rs.getString("reason"),
                        rs.getDate("leave_date"),
                        rs.getDate("return_date"),
                        status
                };
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading history: " + e.getMessage());
        }

        // --- Back Button Action ---
        backButton.addActionListener(e -> {
            dispose();
            new MainMenu(rollNo).setVisible(true);
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LeaveHistoryPage("22X029").setVisible(true));
    }
}
