import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainMenu extends JFrame {
    private final String rollNo;

    public MainMenu(String rollNo) {
        this.rollNo = rollNo;

        // --- Frame Settings ---
        setTitle("🏫 CIT Hostel - Student Dashboard");
        setSize(750, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // --- Gradient Background Panel ---
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(210, 230, 255);
                Color color2 = new Color(245, 250, 255);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setLayout(null);

        // --- Header Label ---
        JLabel title = new JLabel("CIT Hostel Management System", SwingConstants.CENTER);
        title.setFont(new Font("Poppins", Font.BOLD, 24));
        title.setForeground(new Color(40, 40, 90));
        title.setBounds(0, 20, 750, 40);
        panel.add(title);

        // --- Welcome Label ---
        JLabel welcome = new JLabel("Welcome, " + rollNo + " 🎓", SwingConstants.CENTER);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 18));
        welcome.setForeground(new Color(60, 60, 120));
        welcome.setBounds(0, 80, 750, 40);
        panel.add(welcome);

        // --- Button Style ---
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 16);
        Color btnColor = new Color(72, 133, 237);

        JButton profileBtn = createStyledButton("👤 Profile", buttonFont, btnColor);
        profileBtn.setBounds(150, 170, 180, 50);

        JButton leaveBtn = createStyledButton("📝 Leave Request", buttonFont, btnColor);
        leaveBtn.setBounds(400, 170, 180, 50);

        JButton historyBtn = createStyledButton("📅 Leave History", buttonFont, btnColor);
        historyBtn.setBounds(150, 260, 180, 50);

        JButton logoutBtn = createStyledButton("🚪 Logout", buttonFont, new Color(255, 87, 87));
        logoutBtn.setBounds(400, 260, 180, 50);

        panel.add(profileBtn);
        panel.add(leaveBtn);
        panel.add(historyBtn);
        panel.add(logoutBtn);

        // --- Footer Label ---
        JLabel footer = new JLabel("© 2025 IVRS Leave System | Developed by Dharshini", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(Color.GRAY);
        footer.setBounds(0, 440, 750, 30);
        panel.add(footer);

        add(panel);

        // --- Button Actions ---
        profileBtn.addActionListener(e -> new ProfilePage(rollNo).setVisible(true));
        leaveBtn.addActionListener(e -> new LeaveRequestPage(rollNo).setVisible(true));
        historyBtn.addActionListener(e -> new LeaveHistoryPage(rollNo).setVisible(true));
        logoutBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "You have been logged out!");
            dispose();
            new LoginPage().setVisible(true);
        });
    }

    // --- Styled Button Method ---
    private JButton createStyledButton(String text, Font font, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(font);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Rounded edges
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.WHITE, 2, true),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu("22X029").setVisible(true));
    }
}