import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ProfilePage extends JFrame {
    private final String rollNo;

    public ProfilePage(String rollNo) {
        this.rollNo = rollNo;

        setTitle("Student Profile - " + rollNo);
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Header
        JLabel header = new JLabel("Student Profile", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
        header.setBackground(new Color(30, 144, 255));
        header.setPreferredSize(new Dimension(600, 60));
        add(header, BorderLayout.NORTH);

        // Panel
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBackground(new Color(240, 248, 255));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 149, 237), 2, true),
                BorderFactory.createEmptyBorder(20, 40, 20, 40)
        ));

        // Labels
        Font labelFont = new Font("Segoe UI", Font.BOLD, 16);
        Font valueFont = new Font("Segoe UI", Font.PLAIN, 16);

        JLabel lblRollNo = new JLabel("Roll No:");
        JLabel lblName = new JLabel("Student Name:");
        JLabel lblParentName = new JLabel("Parent Name:");
        JLabel lblParentPhone = new JLabel("Parent Phone:");
        JLabel lblParentCode = new JLabel("IVRS Code:");

        JLabel valRollNo = new JLabel(rollNo);
        JLabel valName = new JLabel();
        JLabel valParentName = new JLabel();
        JLabel valParentPhone = new JLabel();
        JLabel valParentCode = new JLabel();

        JLabel[] labels = {lblRollNo, lblName, lblParentName, lblParentPhone, lblParentCode};
        JLabel[] values = {valRollNo, valName, valParentName, valParentPhone, valParentCode};

        for (JLabel l : labels) l.setFont(labelFont);
        for (JLabel v : values) v.setFont(valueFont);

        // Fetch DB data
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT * FROM student_login WHERE roll_no = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, rollNo);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                valName.setText(rs.getString("student_name"));
                valParentName.setText(rs.getString("parent_name"));
                valParentPhone.setText(rs.getString("parent_phone"));
                valParentCode.setText(String.valueOf(rs.getInt("parent_code")));
            } else {
                JOptionPane.showMessageDialog(this, "No record found for Roll No: " + rollNo);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }

        // Add to panel
        panel.add(lblRollNo); panel.add(valRollNo);
        panel.add(lblName); panel.add(valName);
        panel.add(lblParentName); panel.add(valParentName);
        panel.add(lblParentPhone); panel.add(valParentPhone);
        panel.add(lblParentCode); panel.add(valParentCode);

        add(panel, BorderLayout.CENTER);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProfilePage("22X029").setVisible(true));
    }
}
