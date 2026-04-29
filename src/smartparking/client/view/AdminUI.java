package smartparking.client.view;

import smartparking.client.controller.AdminController;
import smartparking.common.ParkingSpot;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.Vector;

public class AdminUI extends JFrame {
    private JTextField txtSpotId, txtSpotNumber;
    private JComboBox<String> cbStatus;
    private JButton btnSave, btnUpdate, btnDelete, btnDisplay;
    private JTable table;
    private DefaultTableModel tableModel;
    private AdminController controller;
    private Timer refreshTimer;

    public AdminUI() {
        controller = new AdminController();

        setTitle("Smart Parking System - Admin Dashboard");
        setSize(800, 500); // Increased width for 5 columns
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Manage Parking Spots"));

        inputPanel.add(new JLabel("Spot ID (For Update/Delete):"));
        txtSpotId = new JTextField();
        txtSpotId.setEditable(false);
        inputPanel.add(txtSpotId);

        inputPanel.add(new JLabel("Spot Number:"));
        txtSpotNumber = new JTextField();
        inputPanel.add(txtSpotNumber);

        inputPanel.add(new JLabel("Status:"));
        cbStatus = new JComboBox<>(new String[]{"Available", "Occupied"});
        inputPanel.add(cbStatus);

        add(inputPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Spot Number", "Status", "Occupied By", "Entry Time"}, 0);
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                String newId = tableModel.getValueAt(row, 0).toString();
                
                // Only overwrite the input fields if the user actually clicked a different row
                if (!newId.equals(txtSpotId.getText())) {
                    txtSpotId.setText(newId);
                    txtSpotNumber.setText(tableModel.getValueAt(row, 1).toString());
                    
                    Object statusValue = tableModel.getValueAt(row, 2);
                    if (statusValue != null && (statusValue.equals("Available") || statusValue.equals("Occupied"))) {
                        cbStatus.setSelectedItem(statusValue.toString());
                    }
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnSave = new JButton("Save");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnDisplay = new JButton("Display / Refresh");

        buttonPanel.add(btnSave);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnDisplay);

        add(buttonPanel, BorderLayout.SOUTH);

        btnSave.addActionListener(e -> saveSpot());
        btnUpdate.addActionListener(e -> updateSpot());
        btnDelete.addActionListener(e -> deleteSpot());
        btnDisplay.addActionListener(e -> loadData());

        loadData();

        // Auto-refresh Timer
        refreshTimer = new Timer(3000, e -> loadData());
        refreshTimer.start();
    }

    private void saveSpot() {
        String spotNo = txtSpotNumber.getText();
        String status = cbStatus.getSelectedItem().toString();

        if (spotNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Spot Number cannot be empty!");
            return;
        }

        try {
            controller.addSpot(spotNo, status);
            JOptionPane.showMessageDialog(this, "Information Saved Successfully!");
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateSpot() {
        String idText = txtSpotId.getText();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a spot from the table to update.");
            return;
        }

        try {
            int id = Integer.parseInt(idText);
            String spotNo = txtSpotNumber.getText();
            String status = cbStatus.getSelectedItem().toString();

            controller.updateSpot(id, spotNo, status);
            JOptionPane.showMessageDialog(this, "Information Updated Successfully!");
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteSpot() {
        String idText = txtSpotId.getText();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a spot from the table to delete.");
            return;
        }

        try {
            int id = Integer.parseInt(idText);
            controller.deleteSpot(id);
            JOptionPane.showMessageDialog(this, "Entry Removed successfully!");
            txtSpotId.setText("");
            txtSpotNumber.setText("");
            loadData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadData() {
        int selectedRow = table.getSelectedRow();
        tableModel.setRowCount(0); 
        try {
            List<Map<String, Object>> spotsData = controller.getAllSpotsData();
            for (Map<String, Object> map : spotsData) {
                Vector<Object> row = new Vector<>();
                row.add(map.get("id"));
                row.add(map.get("spot_number"));
                
                String status = (String) map.get("status");
                row.add(status);
                
                if ("Available".equalsIgnoreCase(status)) {
                    row.add("-");
                    row.add("-");
                } else {
                    String licensePlate = (String) map.get("license_plate");
                    String entryTime = (String) map.get("entry_time");
                    row.add(licensePlate != null ? licensePlate : "-");
                    row.add(entryTime != null ? entryTime : "-");
                }
                tableModel.addRow(row);
            }
            if (selectedRow != -1 && selectedRow < table.getRowCount()) {
                table.setRowSelectionInterval(selectedRow, selectedRow);
            }
        } catch (Exception ex) {
            System.err.println("Error Loading Data: " + ex.getMessage());
        }
    }
}
