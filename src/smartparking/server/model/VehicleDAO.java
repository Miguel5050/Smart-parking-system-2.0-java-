package smartparking.server.model;

import smartparking.common.Vehicle;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class VehicleDAO {
    
    public void addVehicle(String licensePlate, int ownerId) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO vehicles (license_plate, owner_id) VALUES (?, ?)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, licensePlate);
            pst.setInt(2, ownerId);
            pst.executeUpdate();
        }
    }

    public void updateVehicle(int id, String licensePlate, int ownerId) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "UPDATE vehicles SET license_plate=? WHERE id=? AND owner_id=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, licensePlate);
            pst.setInt(2, id);
            pst.setInt(3, ownerId);
            pst.executeUpdate();
        }
    }

    public void deleteVehicle(int id, int ownerId) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "DELETE FROM vehicles WHERE id=? AND owner_id=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, id);
            pst.setInt(2, ownerId);
            pst.executeUpdate();
        }
    }

    public List<Vehicle> getVehiclesByOwner(int ownerId) throws Exception {
        List<Vehicle> vehicles = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "SELECT id, license_plate, owner_id FROM vehicles WHERE owner_id=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, ownerId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                vehicles.add(new Vehicle(rs.getInt("id"), rs.getString("license_plate"), rs.getInt("owner_id")));
            }
        }
        return vehicles;
    }
}
