package smartparking.client.view;

import smartparking.client.controller.CustomerController;
import smartparking.common.ParkingSpot;
import smartparking.common.Vehicle;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.Vector;

public class CustomerUI extends JFrame {
    private int customerId;
    private JTextField txtVehicleId, txtLicensePlate;
    private JButton btnSave, btnUpdate, btnDelete, btnClear, btnDisplaySpots;
    private JTable vehicleTable, spotsTable, bookingsTable;
    private DefaultTableModel vehicleModel, spotsModel, bookingsModel;
    private CustomerController controller;
    private JComboBox<String> cbVehicles;
    private JButton btnBookSpot, btnUpdateBooking, btnRelease;
    private Timer refreshTimer;

    public CustomerUI(int customerId) {
        this.customerId = customerId;
        this.controller = new CustomerController();

        setTitle("Smart Parking System - Customer Dashboard");
        setSize(1000, 500); 
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. Manage Vehicles Panel (WEST)
        JPanel vehiclePanel = new JPanel(new BorderLayout());
        vehiclePanel.setBorder(BorderFactory.createTitledBorder("Manage Your Vehicles"));
        vehiclePanel.setPreferredSize(new Dimension(300, 0));

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        inputPanel.add(new JLabel("Vehicle ID:"));
        txtVehicleId = new JTextField();
        txtVehicleId.setEditable(false);
        inputPanel.add(txtVehicleId);

        inputPanel.add(new JLabel("License Plate:"));
        txtLicensePlate = new JTextField();
        inputPanel.add(txtLicensePlate);

        vehiclePanel.add(inputPanel, BorderLayout.NORTH);

        vehicleModel = new DefaultTableModel(new String[]{"ID", "License Plate"}, 0);
        vehicleTable = new JTable(vehicleModel);
        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && vehicleTable.getSelectedRow() != -1) {
                String selectedId = vehicleModel.getValueAt(vehicleTable.getSelectedRow(), 0).toString();
                String selectedLicense = vehicleModel.getValueAt(vehicleTable.getSelectedRow(), 1).toString();
                txtVehicleId.setText(selectedId);
                txtLicensePlate.setText(selectedLicense);
                
                // Automatically select this vehicle in the booking dropdown
                String comboString = selectedId + " - " + selectedLicense;
                cbVehicles.setSelectedItem(comboString);
            }
        });
        vehiclePanel.add(new JScrollPane(vehicleTable), BorderLayout.CENTER);

        JPanel vehicleButtons = new JPanel(new FlowLayout());
        btnSave = new JButton("Save");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Delete");
        btnClear = new JButton("Clear");
        vehicleButtons.add(btnSave);
        vehicleButtons.add(btnUpdate);
        vehicleButtons.add(btnDelete);
        vehicleButtons.add(btnClear);
        vehiclePanel.add(vehicleButtons, BorderLayout.SOUTH);

        add(vehiclePanel, BorderLayout.WEST);

        // 2. Available Spots Panel (CENTER)
        JPanel spotsPanel = new JPanel(new BorderLayout());
        spotsPanel.setBorder(BorderFactory.createTitledBorder("Available Parking Spots"));

        spotsModel = new DefaultTableModel(new String[]{"Spot ID", "Spot Number"}, 0);
        spotsTable = new JTable(spotsModel);
        spotsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        spotsPanel.add(new JScrollPane(spotsTable), BorderLayout.CENTER);

        JPanel spotsControlPanel = new JPanel();
        spotsControlPanel.setLayout(new BoxLayout(spotsControlPanel, BoxLayout.Y_AXIS));
        
        JPanel refreshPanel = new JPanel(new FlowLayout());
        btnDisplaySpots = new JButton("Refresh Spots");
        refreshPanel.add(btnDisplaySpots);
        refreshPanel.add(new JLabel("Vehicle:"));
        cbVehicles = new JComboBox<>();
        refreshPanel.add(cbVehicles);
        
        JPanel bookPanel = new JPanel(new FlowLayout());
        btnBookSpot = new JButton("Save Booking");
        bookPanel.add(btnBookSpot);
        
        spotsControlPanel.add(refreshPanel);
        spotsControlPanel.add(bookPanel);
        spotsPanel.add(spotsControlPanel, BorderLayout.SOUTH);
        add(spotsPanel, BorderLayout.CENTER);

        // 3. My Active Bookings Panel (EAST)
        JPanel bookingsPanel = new JPanel(new BorderLayout());
        bookingsPanel.setBorder(BorderFactory.createTitledBorder("My Active Bookings"));
        bookingsPanel.setPreferredSize(new Dimension(350, 0));

        bookingsModel = new DefaultTableModel(new String[]{"Transaction ID", "Spot Number", "Entry Time"}, 0);
        bookingsTable = new JTable(bookingsModel);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingsPanel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);

        JPanel bookingsControlPanel = new JPanel(new FlowLayout());
        btnUpdateBooking = new JButton("Update Booking");
        btnRelease = new JButton("Delete Booking");
        bookingsControlPanel.add(btnUpdateBooking);
        bookingsControlPanel.add(btnRelease);
        bookingsPanel.add(bookingsControlPanel, BorderLayout.SOUTH);
        
        add(bookingsPanel, BorderLayout.EAST);

        // Action Listeners
        btnSave.addActionListener(e -> saveVehicle());
        btnUpdate.addActionListener(e -> updateVehicle());
        btnDelete.addActionListener(e -> deleteVehicle());
        btnClear.addActionListener(e -> {
            txtVehicleId.setText("");
            txtLicensePlate.setText("");
            vehicleTable.clearSelection();
        });
        btnDisplaySpots.addActionListener(e -> loadSpots());
        btnBookSpot.addActionListener(e -> bookSpot());
        btnUpdateBooking.addActionListener(e -> updateBookingAction());
        btnRelease.addActionListener(e -> releaseBooking());

        // Initial Data Load
        loadVehicles();
        loadSpots();
        loadActiveBookings();

        // Auto-refresh Timer
        refreshTimer = new Timer(3000, e -> {
            loadSpots();
            loadActiveBookings();
        });
        refreshTimer.start();
    }

    private void saveVehicle() {
        String license = txtLicensePlate.getText();
        if (license.isEmpty()) {
            JOptionPane.showMessageDialog(this, "License Plate cannot be empty!");
            return;
        }

        try {
            controller.addVehicle(license, customerId);
            JOptionPane.showMessageDialog(this, "Vehicle Saved Successfully!");
            txtLicensePlate.setText("");
            txtVehicleId.setText("");
            vehicleTable.clearSelection();
            loadVehicles();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateVehicle() {
        if (txtVehicleId.getText().isEmpty()) return;
        try {
            int id = Integer.parseInt(txtVehicleId.getText());
            controller.updateVehicle(id, txtLicensePlate.getText(), customerId);
            JOptionPane.showMessageDialog(this, "Vehicle Updated!");
            txtLicensePlate.setText("");
            txtVehicleId.setText("");
            vehicleTable.clearSelection();
            loadVehicles();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteVehicle() {
        if (txtVehicleId.getText().isEmpty()) return;
        try {
            int id = Integer.parseInt(txtVehicleId.getText());
            controller.deleteVehicle(id, customerId);
            JOptionPane.showMessageDialog(this, "Vehicle Deleted!");
            txtVehicleId.setText("");
            txtLicensePlate.setText("");
            loadVehicles();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadVehicles() {
        vehicleModel.setRowCount(0);
        cbVehicles.removeAllItems();
        try {
            List<Vehicle> vehicles = controller.getVehicles(customerId);
            for (Vehicle v : vehicles) {
                Vector<Object> row = new Vector<>();
                row.add(v.getId());
                row.add(v.getLicensePlate());
                vehicleModel.addRow(row);
                cbVehicles.addItem(v.getId() + " - " + v.getLicensePlate());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void loadSpots() {
        int selectedRow = spotsTable.getSelectedRow();
        spotsModel.setRowCount(0);
        try {
            List<ParkingSpot> spots = controller.getAvailableSpots();
            for (ParkingSpot spot : spots) {
                Vector<Object> row = new Vector<>();
                row.add(spot.getId());
                row.add(spot.getSpotNumber());
                spotsModel.addRow(row);
            }
            if (selectedRow != -1 && selectedRow < spotsTable.getRowCount()) {
                spotsTable.setRowSelectionInterval(selectedRow, selectedRow);
            }
        } catch (Exception ex) {
            System.err.println("Error Fetching Spots: " + ex.getMessage());
        }
    }

    private void bookSpot() {
        int selectedRow = spotsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an available parking spot from the table.");
            return;
        }

        String selectedVehicle = (String) cbVehicles.getSelectedItem();
        if (selectedVehicle == null || selectedVehicle.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle.");
            return;
        }

        int spotId = (int) spotsModel.getValueAt(selectedRow, 0);
        int vehicleId = Integer.parseInt(selectedVehicle.split(" - ")[0]);

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Book Spot ID: " + spotId + " for Vehicle ID: " + vehicleId + "?", 
                "Confirm Booking", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            controller.bookSpot(spotId, vehicleId);
            JOptionPane.showMessageDialog(this, "Booking Successful!");
            loadSpots();
            loadActiveBookings();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error Booking Spot: " + ex.getMessage());
        }
    }

    private void loadActiveBookings() {
        int selectedRow = bookingsTable.getSelectedRow();
        bookingsModel.setRowCount(0);
        try {
            List<Map<String, Object>> bookings = controller.getActiveBookings(customerId);
            for (Map<String, Object> map : bookings) {
                Vector<Object> row = new Vector<>();
                row.add(map.get("id"));
                row.add(map.get("spot_number"));
                row.add(map.get("entry_time"));
                bookingsModel.addRow(row);
            }
            if (selectedRow != -1 && selectedRow < bookingsTable.getRowCount()) {
                bookingsTable.setRowSelectionInterval(selectedRow, selectedRow);
            }
        } catch (Exception ex) {
            System.err.println("Error Loading Bookings: " + ex.getMessage());
        }
    }

    private void updateBookingAction() {
        int selectedBookingRow = bookingsTable.getSelectedRow();
        int selectedSpotRow = spotsTable.getSelectedRow();

        if (selectedBookingRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an Active Booking to update.");
            return;
        }
        if (selectedSpotRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an Available Parking Spot to move to.");
            return;
        }

        int txId = (int) bookingsModel.getValueAt(selectedBookingRow, 0);
        int newSpotId = (int) spotsModel.getValueAt(selectedSpotRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Move Booking ID: " + txId + " to Spot ID: " + newSpotId + "?", 
                "Confirm Update", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            controller.updateBooking(txId, newSpotId);
            JOptionPane.showMessageDialog(this, "Booking Updated Successfully!");
            loadSpots();
            loadActiveBookings();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error Updating Booking: " + ex.getMessage());
        }
    }

    private void releaseBooking() {
        int selectedRow = bookingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to release.");
            return;
        }

        int txId = (int) bookingsModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Release Booking ID: " + txId + "?", 
                "Confirm Release", JOptionPane.YES_NO_OPTION);
        
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            controller.releaseBooking(txId);
            JOptionPane.showMessageDialog(this, "Booking Released!");
            loadSpots();
            loadActiveBookings();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error Releasing Booking: " + ex.getMessage());
        }
    }
}
