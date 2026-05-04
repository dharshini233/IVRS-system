import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginPage extends JFrame {
    private JTextField rollNoField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginPage() {
        setTitle("CIT Hostel IVRS Leave Portal");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Create Gradient Background Panel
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

        // Header Label
        JLabel header = new JLabel("CIT Hostel IVRS Leave Portal", SwingConstants.CENTER);
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        header.setBounds(0, 30, 600, 40);
        background.add(header);

        // Login Card Panel
        JPanel card = new JPanel();
        card.setLayout(null);
        card.setBackground(Color.WHITE);
        card.setBounds(150, 100, 300, 220);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0, 120, 215), 2, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        background.add(card);

        JLabel rollLabel = new JLabel("Roll No:");
        rollLabel.setBounds(30, 30, 100, 25);
        rollLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(rollLabel);

        rollNoField = new JTextField();
        rollNoField.setBounds(120, 30, 150, 28);
        rollNoField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rollNoField.setBorder(BorderFactory.createLineBorder(new Color(0, 120, 215), 1, true));
        card.add(rollNoField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(30, 80, 100, 25);
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(120, 80, 150, 28);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(0, 120, 215), 1, true));
        card.add(passwordField);

        loginButton = new JButton("Login");
        loginButton.setBounds(100, 140, 100, 35);
        loginButton.setBackground(new Color(0, 120, 215));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder());
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Add hover effect
        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(0, 153, 255));
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(0, 120, 215));
            }
        });
        card.add(loginButton);

        loginButton.addActionListener(e -> checkLogin());
    }

    private void checkLogin() {
        String rollNo = rollNoField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (rollNo.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "❌ Cannot connect to database!");
                return;
            }

            String query = "SELECT * FROM student_login WHERE roll_no=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, rollNo);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "✅ Welcome " + rs.getString("student_name") + "!");
                new MainMenu(rollNo).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Invalid Roll No or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}
