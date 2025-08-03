package filenestapp;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.json.JSONArray;
import org.json.JSONObject;

public class DashboardUI extends javax.swing.JFrame {

    private final String userRole;
    private String userEmail;
    private List<JSONObject> allSubjects = new ArrayList<>();
    
    private javax.swing.JTable pendingTable;
private javax.swing.JScrollPane pendingScroll;
private javax.swing.JButton approveButton;
private javax.swing.JButton rejectButton;
private javax.swing.JButton viewPendingButton;

private javax.swing.JButton viewMyUploadsButton;

    public DashboardUI(String role, String email) {
        this.userRole = role;
        this.userEmail = email;
        initComponents();
//        loadDropdownData();
        loadAllSubjects();
        
        if (userRole.equals("admin")) {
    loadPendingFiles();
}
        
        
        setRoleView();
        setupComboListeners();
    }

    private void setRoleView() {
        roleLabel.setText("Welcome, " + userRole.toUpperCase() + " (" + userEmail + ")");
        approvalPanel.setVisible(userRole.equals("admin"));
        uploadButton.setVisible(!userRole.equals("admin"));
    }

    private void setupComboListeners() {
        facultyCombo.addActionListener(e -> applyFilters());
        deptCombo.addActionListener(e -> applyFilters());
        subjectCombo.addActionListener(e -> applyFilters());
    }

    private void applyFilters() {
        String selectedFaculty = Objects.toString(facultyCombo.getSelectedItem(), "");
        String selectedDept = Objects.toString(deptCombo.getSelectedItem(), "");
        String selectedSubject = Objects.toString(subjectCombo.getSelectedItem(), "");

        List<JSONObject> filtered = new ArrayList<>();
        for (JSONObject obj : allSubjects) {
            boolean match = true;

            if (!selectedFaculty.equals("Select Faculty")) {
                match = match && selectedFaculty.equals(obj.optString("faculty"));
            }
            if (!selectedDept.equals("Select Department")) {
                match = match && selectedDept.equals(obj.optString("department"));
            }
            if (!selectedSubject.equals("Select Subject")) {
                String codeName = obj.optString("subjectCode") + " - " + obj.optString("subjectName");
                match = match && selectedSubject.equals(codeName);
            }

            if (match) {
                filtered.add(obj);
            }
        }

        updateTable(filtered);
    }

    private void updateTable(List<JSONObject> subjects) {
        DefaultTableModel model = (DefaultTableModel) fileTable.getModel();
        model.setRowCount(0); // Clear table

        for (JSONObject obj : subjects) {
            model.addRow(new Object[]{
                obj.optString("subjectName"),
                obj.optString("uploaderEmail"),
                obj.optString("faculty") + " - " + obj.optString("department"),
                obj.optString("uploadDate").split("T")[0],
                obj.optString("fileUrl") // hidden
            });
        }
    }

    private void loadAllSubjects() {
        try {
            URL url = new URL("https://hstu-fileshare-backend.vercel.app/files");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();

            JSONArray data = new JSONArray(response.toString());
            allSubjects.clear();
            for (int i = 0; i < data.length(); i++) {
                allSubjects.add(data.getJSONObject(i));
            }

            updateTable(allSubjects); // Show all initially

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load subjects: " + e.getMessage());
        }
    }
    
    
    private void loadPendingFiles() {
    try {
        URL url = new URL("https://hstu-fileshare-backend.vercel.app/pending-files");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            response.append(line);
        }
        in.close();

        JSONArray data = new JSONArray(response.toString());
        DefaultTableModel model = (DefaultTableModel) pendingTable.getModel();
        model.setRowCount(0); // clear previous rows

        for (int i = 0; i < data.length(); i++) {
            JSONObject obj = data.getJSONObject(i);
            model.addRow(new Object[]{
                obj.optString("subjectName"),
                obj.optString("uploaderName"),
                obj.optString("uploaderEmail"),
                obj.optString("faculty") + " - " + obj.optString("department"),
                obj.optString("fileUrl"),
                obj.optString("_id") // store id for action
            });
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Failed to load pending files: " + e.getMessage());
    }
}
    
    
    private void handleApproveOrReject(String action) {
    int selectedRow = pendingTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a file.");
        return;
    }

    String fileId = pendingTable.getValueAt(selectedRow, 5).toString(); // _id

    try {
        URL url = new URL("https://hstu-fileshare-backend.vercel.app/update-status");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        String jsonInputString = String.format("{\"id\": \"%s\", \"status\": \"%s\"}", fileId, action);
        try (java.io.OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInputString.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        if (conn.getResponseCode() == 200) {
            JOptionPane.showMessageDialog(this, "File " + action + " successfully.");
            loadPendingFiles();
            loadAllSubjects();
        } else {
            JOptionPane.showMessageDialog(this, "Action failed.");
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
    }
}
    
    

//    private void loadDropdownData() {
//        try {
//            URL url = new URL("https://hstu-fileshare-backend.vercel.app/dropdowns");
//            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//            conn.setRequestMethod("GET");
//
//            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
//            StringBuilder response = new StringBuilder();
//            String line;
//            while ((line = in.readLine()) != null) {
//                response.append(line);
//            }
//            in.close();
//
//            JSONObject data = new JSONObject(response.toString());
//
//            // Faculties
//            JSONArray faculties = data.getJSONArray("faculties");
//            facultyCombo.removeAllItems();
//            facultyCombo.addItem("Select Faculty");
//            for (int i = 0; i < faculties.length(); i++) {
//                facultyCombo.addItem(faculties.getString(i));
//            }
//
//            // Departments
//            JSONArray departments = data.getJSONArray("departments");
//            deptCombo.removeAllItems();
//            deptCombo.addItem("Select Department");
//            for (int i = 0; i < departments.length(); i++) {
//                deptCombo.addItem(departments.getString(i));
//            }
//
//            // Subjects
//            JSONArray subjects = data.getJSONArray("subjects");
//            subjectCombo.removeAllItems();
//            subjectCombo.addItem("Select Subject");
//            for (int i = 0; i < subjects.length(); i++) {
//                JSONObject sub = subjects.getJSONObject(i);
//                subjectCombo.addItem(sub.getString("code") + " - " + sub.getString("name"));
//            }
//
//        } catch (Exception e) {
//            JOptionPane.showMessageDialog(this, "Failed to load dropdowns: " + e.getMessage());
//        }
//    }

    @SuppressWarnings("unchecked")
    private void initComponents() {
        roleLabel = new javax.swing.JLabel();
        facultyCombo = new javax.swing.JComboBox<>();
        deptCombo = new javax.swing.JComboBox<>();
        subjectCombo = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        fileTable = new javax.swing.JTable();
        uploadButton = new javax.swing.JButton();
        viewButton = new javax.swing.JButton();
        downloadButton = new javax.swing.JButton();
        approvalPanel = new javax.swing.JPanel();
        approveLabel = new javax.swing.JLabel();
        
       viewMyUploadsButton = new javax.swing.JButton();
        
//        JButton viewMyUploadsButton = new JButton("View My Uploads");
//viewMyUploadsButton.addActionListener(e -> openMyUploadsWindow());

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("FileNest Dashboard");

        roleLabel.setFont(new java.awt.Font("Segoe UI", 1, 18));
        roleLabel.setText("Welcome, ");

        facultyCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Faculty","Science", "Engineering", "Business" }));
        deptCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Department","CSE","EEE", "Physics","Soil Science" }));
        subjectCombo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Select Subject","Algorithm Analysis", "Circuit Theory","Classical Mechanics","Structured Programming","Soil Fertility" }));

//        fileTable.setModel(new javax.swing.table.DefaultTableModel(
//            new Object [][] {},
//            new String [] { "Subject", "Uploader", "Department", "Date" }
//        ));

        fileTable.setModel(new javax.swing.table.DefaultTableModel(
    new Object [][] {},
    new String [] { "Subject", "Uploader", "Department", "Date", "fileUrl" } // hidden last column
) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
});
        
        
        jScrollPane1.setViewportView(fileTable);
        
        fileTable.getColumnModel().getColumn(4).setMinWidth(0);
        fileTable.getColumnModel().getColumn(4).setMaxWidth(0);
        fileTable.getColumnModel().getColumn(4).setWidth(0);

        uploadButton.setText("Upload File");
        uploadButton.addActionListener(e -> openUploadWindow());
        
        viewButton.setText("View");
        viewButton.addActionListener(e -> viewSelectedFile());
        
        downloadButton.setText("Download");
        downloadButton.addActionListener(e -> downloadSelectedFile());
        
        viewMyUploadsButton.setText("View My Uploads");
        viewMyUploadsButton.addActionListener(e -> openMyUploadsWindow());

//        Admin approval section
        approvalPanel.setBorder(javax.swing.BorderFactory.createTitledBorder("Admin Approval Section"));
//        approveLabel.setText("Pending files will show here...");
        approveLabel.setText("Pending Files for Approval:");
        pendingTable = new javax.swing.JTable();
pendingTable.setModel(new javax.swing.table.DefaultTableModel(
    new Object[][]{},
    new String[]{"Subject", "Uploader", "Email", "Department", "File Link", "Action"}
));
pendingTable.setRowHeight(25);

        pendingTable.getColumnModel().getColumn(4).setMinWidth(0);
        pendingTable.getColumnModel().getColumn(4).setMaxWidth(0);
        pendingTable.getColumnModel().getColumn(4).setWidth(0);
        
        pendingTable.getColumnModel().getColumn(5).setMinWidth(0);
        pendingTable.getColumnModel().getColumn(5).setMaxWidth(0);
        pendingTable.getColumnModel().getColumn(5).setWidth(0);

approveButton = new javax.swing.JButton("Approve");
rejectButton = new javax.swing.JButton("Reject");
viewPendingButton = new javax.swing.JButton("View File");

approveButton.addActionListener(e -> handleApproveOrReject("approved"));
rejectButton.addActionListener(e -> handleApproveOrReject("rejected"));
viewPendingButton.addActionListener(e -> viewPendingSelectedFile());

pendingScroll = new javax.swing.JScrollPane(pendingTable);





        

//        javax.swing.GroupLayout approvalPanelLayout = new javax.swing.GroupLayout(approvalPanel);
//        approvalPanel.setLayout(approvalPanelLayout);
//        approvalPanelLayout.setHorizontalGroup(
//            approvalPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
//            .addGroup(approvalPanelLayout.createSequentialGroup()
//                .addContainerGap()
//                .addComponent(approveLabel)
//                .addContainerGap(150, Short.MAX_VALUE))
//        );
//        approvalPanelLayout.setVerticalGroup(
//            approvalPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
//            .addGroup(approvalPanelLayout.createSequentialGroup()
//                .addComponent(approveLabel)
//                .addGap(0, 50, Short.MAX_VALUE))
//        );

        javax.swing.GroupLayout approvalPanelLayout = new javax.swing.GroupLayout(approvalPanel);
approvalPanel.setLayout(approvalPanelLayout);
approvalPanelLayout.setHorizontalGroup(
    approvalPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
        .addComponent(approveLabel)
        .addComponent(pendingScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
        .addGroup(approvalPanelLayout.createSequentialGroup()
            .addComponent(viewPendingButton)
            .addGap(18)
            .addComponent(approveButton)
            .addGap(18)
            .addComponent(rejectButton))
);
        
approvalPanelLayout.setVerticalGroup(
    approvalPanelLayout.createSequentialGroup()
        .addComponent(approveLabel)
        .addGap(10)
        .addComponent(pendingScroll, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
        .addGap(10)
        .addGroup(approvalPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
            .addComponent(viewPendingButton)
            .addComponent(approveButton)
            .addComponent(rejectButton))
);

        // Layout setup
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);

        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(roleLabel)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(facultyCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12)
                        .addComponent(deptCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12)
                        .addComponent(subjectCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 540, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(uploadButton)
                        .addGap(12)
                        .addComponent(viewButton)
                        .addGap(12)
                        .addComponent(downloadButton)
                        .addGap(12)
                        .addComponent(viewMyUploadsButton))
                    .addComponent(approvalPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(50, Short.MAX_VALUE))
        );

        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(24)
                .addComponent(roleLabel)
                .addGap(18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(facultyCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(deptCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(subjectCombo, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(uploadButton)
                    .addComponent(viewButton)
                    .addComponent(downloadButton)
                    .addComponent(viewMyUploadsButton))
                .addGap(18)
                .addComponent(approvalPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(24, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }
    
    private void openUploadWindow() {
    FileUploadUI uploadUI = new FileUploadUI(userRole, userEmail);
    uploadUI.setVisible(true);
    this.dispose(); // 🔴 This closes the DashboardUI window
}
    
    private void viewSelectedFile() {
    int selectedRow = fileTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a file to view.");
        return;
    }

    String fileUrl = fileTable.getValueAt(selectedRow, 4).toString(); // column index 4 is fileUrl

    try {
        java.awt.Desktop.getDesktop().browse(new java.net.URI(fileUrl));
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Unable to open file: " + e.getMessage());
    }
}
    
  private void downloadSelectedFile() {
    int selectedRow = fileTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a file to download.");
        return;
    }

    String fileUrl = fileTable.getValueAt(selectedRow, 4).toString();

    try {
        // Extract FILE ID from Google Drive link
        String fileId = extractGoogleDriveFileId(fileUrl);
        if (fileId == null) {
            JOptionPane.showMessageDialog(this, "Invalid Google Drive link.");
            return;
        }

        String downloadUrl = "https://drive.google.com/uc?export=download&id=" + fileId;
        String fileName = "DownloadedFile_" + System.currentTimeMillis() + ".pdf"; // fallback name

        java.io.InputStream in = new URL(downloadUrl).openStream();
        java.nio.file.Path target = java.nio.file.Paths.get(System.getProperty("user.home"), "Downloads", fileName);
        java.nio.file.Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        JOptionPane.showMessageDialog(this, "Successfully File downloaded to: " + target.toString());
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Download failed: " + e.getMessage());
    }
}

private String extractGoogleDriveFileId(String url) {
    try {
        // Supports both formats
        if (url.contains("/file/d/")) {
            int start = url.indexOf("/file/d/") + 8;
            int end = url.indexOf("/", start + 1);
            return url.substring(start, end);
        }
    } catch (Exception e) {
        return null;
    }
    return null;
}


private void viewPendingSelectedFile() {
    int selectedRow = pendingTable.getSelectedRow();
    if (selectedRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a file to view.");
        return;
    }

    String fileUrl = pendingTable.getValueAt(selectedRow, 4).toString(); // column 3 is fileUrl

    try {
        java.awt.Desktop.getDesktop().browse(new java.net.URI(fileUrl));
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Unable to open file: " + e.getMessage());
    }
}

private void openMyUploadsWindow() {
    new MyUploadsUI(userEmail).setVisible(true);
}

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new DashboardUI("user", "nur@gmail.com").setVisible(true));
    }

    // Variables declaration
    private javax.swing.JPanel approvalPanel;
    private javax.swing.JComboBox<String> facultyCombo;
    private javax.swing.JComboBox<String> deptCombo;
    private javax.swing.JComboBox<String> subjectCombo;
    private javax.swing.JTable fileTable;
    private javax.swing.JLabel roleLabel;
    private javax.swing.JButton uploadButton;
    private javax.swing.JButton downloadButton;
    private javax.swing.JButton viewButton;
    private javax.swing.JLabel approveLabel;
    private javax.swing.JScrollPane jScrollPane1;
}
