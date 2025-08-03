package filenestapp;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import javax.swing.*;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class RegisterUI extends javax.swing.JFrame {

    public RegisterUI() {
        initComponents();
    }

    @SuppressWarnings("unchecked")
    private void initComponents() {

        setTitle("Register - FileNest");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1 = new JLabel("Register");
        jLabel2 = new JLabel("Name:");
        jLabel3 = new JLabel("Email:");
        jLabel4 = new JLabel("Password:");
        jLabel5 = new JLabel("Role:");
        jLabel6 = new JLabel("Already have an account? Go to login.");

        nameField = new JTextField();
        emailField = new JTextField();
        passwordField = new JPasswordField();
        roleComboBox = new JComboBox<>(new String[]{"user"});

        registerButton = new JButton("Register");
        loginButton = new JButton("Login");

        registerButton.addActionListener(e -> performRegister());
        loginButton.addActionListener(e -> {
            this.dispose();
            new LoginUI().setVisible(true);
        });

        // Layout
        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        layout.setHorizontalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(30)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(nameField)
                    .addComponent(jLabel3)
                    .addComponent(emailField)
                    .addComponent(jLabel4)
                    .addComponent(passwordField)
                    .addComponent(jLabel5)
                    .addComponent(roleComboBox, 0, 250, Short.MAX_VALUE)
                    .addComponent(registerButton, GroupLayout.Alignment.CENTER)
                    .addComponent(jLabel6)
                    .addComponent(loginButton, GroupLayout.Alignment.CENTER))
                .addContainerGap(30, Short.MAX_VALUE))
        );

        layout.setVerticalGroup(layout.createSequentialGroup()
            .addGap(30)
            .addComponent(jLabel1)
            .addGap(10)
            .addComponent(jLabel2)
            .addComponent(nameField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
            .addGap(10)
            .addComponent(jLabel3)
            .addComponent(emailField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
            .addGap(10)
            .addComponent(jLabel4)
            .addComponent(passwordField, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
            .addGap(10)
            .addComponent(jLabel5)
            .addComponent(roleComboBox, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE)
            .addGap(20)
            .addComponent(registerButton)
            .addGap(15)
            .addComponent(jLabel6)
            .addComponent(loginButton)
            .addGap(30)
        );

        pack();
        setLocationRelativeTo(null);
    }

    private void performRegister() {
        try {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String password = new String(passwordField.getPassword());
            String role = roleComboBox.getSelectedItem().toString();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            URL url = new URL("https://hstu-fileshare-backend.vercel.app/register");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String jsonInput = String.format(
                "{\"name\":\"%s\", \"email\":\"%s\", \"password\":\"%s\", \"role\":\"%s\"}",
                name, email, password, role
            );

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.getBytes();
                os.write(input, 0, input.length);
            }

            int status = conn.getResponseCode();

            InputStream responseStream = (status >= 200 && status < 300)
                    ? conn.getInputStream()
                    : conn.getErrorStream();

            StringBuilder responseMessage = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(responseStream, "utf-8"))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    responseMessage.append(line.trim());
                }
            }

            if (status == 201 || status == 200) {
                JOptionPane.showMessageDialog(this, responseMessage.toString(), "Success", JOptionPane.INFORMATION_MESSAGE);
                this.dispose();
                new LoginUI().setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, responseMessage.toString(), "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Exception", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> new RegisterUI().setVisible(true));
    }

    // Swing components
    private JTextField nameField;
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleComboBox;
    private JButton registerButton;
    private JButton loginButton;

    private JLabel jLabel1;
    private JLabel jLabel2;
    private JLabel jLabel3;
    private JLabel jLabel4;
    private JLabel jLabel5;
    private JLabel jLabel6;
}
