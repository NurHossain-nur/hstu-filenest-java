package filenestapp;

import org.json.JSONArray;
import org.json.JSONObject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class MyUploadsUI extends JFrame {

    private final String userEmail;
    private JTable myFilesTable;
    private JButton deleteButton;

    public MyUploadsUI(String email) {
        this.userEmail = email;
        setTitle("My Uploaded Files");
        initComponents();
        loadMyFiles();
    }

    private void initComponents() {
        JLabel titleLabel = new JLabel("Your Uploaded Files:");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));

        myFilesTable = new JTable(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Subject", "Faculty", "Department", "Upload Date", "Status", "File Link", "ID"}
        ));
        myFilesTable.setRowHeight(25);

        // Hide file link and ID columns
        TableColumnModel columnModel = myFilesTable.getColumnModel();
        columnModel.getColumn(5).setMinWidth(0);
        columnModel.getColumn(5).setMaxWidth(0);
        columnModel.getColumn(5).setWidth(0);
        columnModel.getColumn(6).setMinWidth(0);
        columnModel.getColumn(6).setMaxWidth(0);
        columnModel.getColumn(6).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(myFilesTable);

        deleteButton = new JButton("Delete Selected File");
        deleteButton.addActionListener(e -> handleDelete());

        GroupLayout layout = new GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(20)
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addComponent(titleLabel)
                                        .addComponent(scrollPane, GroupLayout.PREFERRED_SIZE, 700, GroupLayout.PREFERRED_SIZE)
                                        .addComponent(deleteButton))
                                .addContainerGap(20, Short.MAX_VALUE))
        );

        layout.setVerticalGroup(
                layout.createSequentialGroup()
                        .addGap(20)
                        .addComponent(titleLabel)
                        .addGap(10)
                        .addComponent(scrollPane, GroupLayout.PREFERRED_SIZE, 300, GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(deleteButton)
                        .addContainerGap(20, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    private void loadMyFiles() {
        try {
            URL url = new URL("https://hstu-fileshare-backend.vercel.app/files-by-user?email=" + userEmail);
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
            DefaultTableModel model = (DefaultTableModel) myFilesTable.getModel();
            model.setRowCount(0);

            for (int i = 0; i < data.length(); i++) {
                JSONObject obj = data.getJSONObject(i);
                model.addRow(new Object[]{
                        obj.optString("subjectName"),
                        obj.optString("faculty"),
                        obj.optString("department"),
                        obj.optString("uploadDate").split("T")[0],
                        obj.optString("status"),
                        obj.optString("fileUrl"),
                        obj.optString("_id")  // assuming you have _id from MongoDB
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load your files: " + e.getMessage());
        }
    }

    private void handleDelete() {
        int selectedRow = myFilesTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a file to delete.");
            return;
        }

        String fileId = myFilesTable.getValueAt(selectedRow, 6).toString(); // "_id"

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this file?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            URL url = new URL("https://hstu-fileshare-backend.vercel.app/delete-file/" + fileId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("DELETE");

            if (conn.getResponseCode() == 200) {
                JOptionPane.showMessageDialog(this, "File deleted successfully.");
                loadMyFiles(); // Refresh table
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete file.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error deleting file: " + e.getMessage());
        }
    }
}
