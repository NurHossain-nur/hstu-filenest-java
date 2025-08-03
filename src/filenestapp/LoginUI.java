package filenestapp;

import javax.swing.*;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class LoginUI extends javax.swing.JFrame {

    public LoginUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        jLabel1 = new JLabel("Login");
        jLabel2 = new JLabel("Email or User ID:");
        jLabel3 = new JLabel("Password:");
        jLabel4 = new JLabel("Don’t have an account? Please register first.");

        emailField = new JTextField();
        passwordField = new JPasswordField();
        loginButton = new JButton("Login");
        registerButton = new JButton("Register");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FileNest - Login");

        loginButton.addActionListener(e -> performLogin());
        registerButton.addActionListener(e -> openRegisterPage());

        // Layout Setup
        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                .addGroup(layout.createSequentialGroup()
                    .addGap(30)
                    .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                        .addComponent(jLabel1)
                        .addComponent(jLabel2)
                        .addComponent(emailField)
                        .addComponent(jLabel3)
                        .addComponent(passwordField)
                        .addComponent(loginButton, GroupLayout.PREFERRED_SIZE, 250, GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel4)
                        .addComponent(registerButton, GroupLayout.PREFERRED_SIZE, 250, GroupLayout.PREFERRED_SIZE))
                    .addContainerGap(30, Short.MAX_VALUE))
        );

        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGap(30)
                .addComponent(jLabel1)
                .addGap(20)
                .addComponent(jLabel2)
                .addComponent(emailField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(15)
                .addComponent(jLabel3)
                .addComponent(passwordField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
                .addGap(25)
                .addComponent(loginButton)
                .addGap(10)
                .addComponent(jLabel4)
                .addGap(5)
                .addComponent(registerButton)
                .addGap(30)
        );

        pack();
        setLocationRelativeTo(null);
    }

    private void performLogin() {
        try {
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter email and password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            URL url = new URL("https://hstu-fileshare-backend.vercel.app/login");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String jsonInput = String.format("{\"email\":\"%s\", \"password\":\"%s\"}", email, password);

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.getBytes();
                os.write(input, 0, input.length);
            }

            int status = conn.getResponseCode();

            if (status == 200) {
                Scanner scanner = new Scanner(conn.getInputStream());
                String response = scanner.useDelimiter("\\A").next();
                scanner.close();

                org.json.JSONObject json = new org.json.JSONObject(response);
                String role = json.getString("role");
                String name = json.optString("name", "");

                JOptionPane.showMessageDialog(this, "Login Successful! Role: " + role);

                this.dispose();
                new DashboardUI(role, email).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Login failed. Invalid credentials.", "Login Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Exception", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRegisterPage() {
        this.dispose(); // Close login window
        new RegisterUI().setVisible(true); // Open register window
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new LoginUI().setVisible(true));
    }

    // UI Components
    private JTextField emailField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel jLabel1, jLabel2, jLabel3, jLabel4;
}
