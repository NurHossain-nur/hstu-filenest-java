package filenestapp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.util.HashMap;

public class FileUploadUI extends JFrame {

    private JComboBox<String> universityDropdown;
    private JComboBox<String> facultyDropdown;
    private JComboBox<String> departmentDropdown;
    private JTextField subjectNameField;
    private JTextField subjectCodeField;
    private JTextField fileUrlField;
    private JTextField uploaderNameField;
    private JTextField uploaderEmailField;
    private JTextField studentIdField;
    private JButton uploadButton;
    private JButton backButton;

    private String userRole; // ← set to "teacher" for direct upload approval
    private String userEmail;
    private final HashMap<String, String[]> departmentMap = new HashMap<>();

    public FileUploadUI(String role, String email) {
        this.userRole = role;
        this.userEmail = email;
        initializeDepartments();
        initComponents();
    }

    private void initializeDepartments() {
        departmentMap.put("Science", new String[]{"CSE", "Mathematics", "Physics"});
        departmentMap.put("Engineering", new String[]{"EEE", "CE", "ME"});
        departmentMap.put("Business Studies", new String[]{"BBA", "Accounting"});
    }

    private void initComponents() {
        setTitle("Upload File - FileNest");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(550, 650);
        setLocationRelativeTo(null);
//        JLabel label = new JLabel("Upload File for user: " + userEmail + " (" + userRole + ")");
//        add(label);
        setLayout(new GridLayout(14, 2, 10, 10));
        
        // User info label at the top
        JLabel userInfoLabel = new JLabel("Upload File for user: " + userEmail + " (" + userRole + ")");
        add(userInfoLabel);
        add(new JLabel("")); // empty cell to balance grid

        // Static university
        universityDropdown = new JComboBox<>(new String[]{"HSTU"});
        universityDropdown.setEnabled(false);

        // Dynamic dropdowns
        facultyDropdown = new JComboBox<>(new String[]{"Select Faculty", "Science", "Engineering", "Business Studies"});
        departmentDropdown = new JComboBox<>(new String[]{"Select Department"});

        // Text fields
        subjectNameField = new JTextField();
        subjectCodeField = new JTextField();
        fileUrlField = new JTextField();
        uploaderNameField = new JTextField();
        uploaderEmailField = new JTextField();
        uploaderEmailField.setText(userEmail);
        uploaderEmailField.setEditable(false);
        
        studentIdField = new JTextField();

        uploadButton = new JButton("Submit File");
        backButton = new JButton("Back to Dashboard");

        // Add UI components       
        
        add(new JLabel("University:"));
        add(universityDropdown);

        add(new JLabel("Faculty:"));
        add(facultyDropdown);

        add(new JLabel("Department:"));
        add(departmentDropdown);

        add(new JLabel("Subject Name:"));
        add(subjectNameField);

        add(new JLabel("Subject Code (e.g., CSE-255):"));
        add(subjectCodeField);

        add(new JLabel("Google Drive File Viewer Link:"));
        add(fileUrlField);

        add(new JLabel("(Make file public and paste viewer link)", JLabel.CENTER));
        add(new JLabel(""));

        add(new JLabel("Uploader Name:"));
        add(uploaderNameField);

        add(new JLabel("Uploader Email:"));
        add(uploaderEmailField);

        add(new JLabel("Student ID:"));
        add(studentIdField);

        add(backButton); 
        add(uploadButton);

        // Dynamic department loading
        facultyDropdown.addActionListener(e -> {
            String selectedFaculty = (String) facultyDropdown.getSelectedItem();
            departmentDropdown.removeAllItems();
            departmentDropdown.addItem("Select Department");
            if (departmentMap.containsKey(selectedFaculty)) {
                for (String dept : departmentMap.get(selectedFaculty)) {
                    departmentDropdown.addItem(dept);
                }
            }
        });

        // Upload action
        uploadButton.addActionListener(e -> uploadFile());
        
        // Back button action
        backButton.addActionListener(e -> {
            dispose(); // Close current window
            new DashboardUI(userRole, userEmail).setVisible(true); // Open DashboardUI
        });
    }

    private void uploadFile() {
        try {
            String university = "HSTU";
            String faculty = facultyDropdown.getSelectedItem().toString();
            String department = departmentDropdown.getSelectedItem().toString();
            String subjectName = subjectNameField.getText().trim();
            String subjectCode = subjectCodeField.getText().trim();
            String fileUrl = fileUrlField.getText().trim();
            String uploaderName = uploaderNameField.getText().trim();
            String uploaderEmail = uploaderEmailField.getText().trim();
            String studentId = studentIdField.getText().trim();

            if (faculty.equals("Select Faculty") || department.equals("Select Department") ||
                subjectName.isEmpty() || subjectCode.isEmpty() || fileUrl.isEmpty() ||
                uploaderName.isEmpty() || uploaderEmail.isEmpty() || studentId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill out all fields.");
                return;
            }

            String status = userRole.equals("teacher") ? "approved" : "pending";

            String jsonData = String.format(
                "{\"university\":\"%s\", \"faculty\":\"%s\", \"department\":\"%s\", \"subjectCode\":\"%s\", \"subjectName\":\"%s\", \"uploaderName\":\"%s\", \"uploaderEmail\":\"%s\", \"studentId\":\"%s\", \"fileUrl\":\"%s\", \"status\":\"%s\"}",
                university, faculty, department, subjectCode, subjectName, uploaderName, uploaderEmail, studentId, fileUrl, status
            );

            URL url = new URL("https://hstu-fileshare-backend.vercel.app/api/upload"); // backend API
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");

            OutputStream os = conn.getOutputStream();
            os.write(jsonData.getBytes());
            os.close();

            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 201) {
                JOptionPane.showMessageDialog(this, "File uploaded successfully!");
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Upload failed with response code: " + responseCode);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void clearFields() {
        facultyDropdown.setSelectedIndex(0);
        departmentDropdown.removeAllItems();
        departmentDropdown.addItem("Select Department");
        subjectNameField.setText("");
        subjectCodeField.setText("");
        fileUrlField.setText("");
        uploaderNameField.setText("");
        uploaderEmailField.setText("");
        studentIdField.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FileUploadUI("admin", "admin@example.com").setVisible(true));
    }
}
