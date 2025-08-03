package filenestapp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class WelcomeUI extends JFrame {

    public WelcomeUI() {
        setTitle("Welcome to FileNest - HSTU File Sharing");
        setSize(500, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center the window

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel("📚 FileNest - HSTU File Sharing Platform", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel descriptionLabel = new JLabel("<html><center>This platform allows students and teachers to share and access academic resources by department, subject, and faculty.<br>Teachers can upload directly. Users require admin approval.</center></html>", SwingConstants.CENTER);
        descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginBtn.addActionListener(e -> {
            new LoginUI().setVisible(true);
            dispose(); // close WelcomeUI
        });

        registerBtn.addActionListener(e -> {
            new RegisterUI().setVisible(true);
            dispose();
        });

        panel.add(Box.createVerticalStrut(20));
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(10));
        panel.add(descriptionLabel);
        panel.add(Box.createVerticalStrut(30));
        panel.add(loginBtn);
        panel.add(Box.createVerticalStrut(10));
        panel.add(registerBtn);

        add(panel);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new WelcomeUI().setVisible(true));
    }
}
