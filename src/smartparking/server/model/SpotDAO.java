package smartparking.server.model;

import smartparking.common.ParkingSpot;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SpotDAO {
    
    public void addSpot(String spotNumber, String status) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "INSERT INTO parking_spots (spot_number, status) VALUES (?, ?)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, spotNumber);
            pst.setString(2, status);
            pst.executeUpdate();
        }
    }

    public void updateSpot(int id, String spotNumber, String status) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "UPDATE parking_spots SET spot_number=?, status=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, spotNumber);
            pst.setString(2, status);
            pst.setInt(3, id);
            pst.executeUpdate();
        }
    }

    public void deleteSpot(int id) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "DELETE FROM parking_spots WHERE id=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }

    public List<ParkingSpot> getAllSpots() throws Exception {
        List<ParkingSpot> spots = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "SELECT id, spot_number, status FROM parking_spots";
            PreparedStatement pst = con.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                spots.add(new ParkingSpot(rs.getInt("id"), rs.getString("spot_number"), rs.getString("status")));
            }
        }
        return spots;
    }
    
    public List<ParkingSpot> getAvailableSpots() throws Exception {
        List<ParkingSpot> spots = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "SELECT id, spot_number, status FROM parking_spots WHERE status='Available'";
            PreparedStatement pst = con.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                spots.add(new ParkingSpot(rs.getInt("id"), rs.getString("spot_number"), rs.getString("status")));
            }
        }
        return spots;
    }

    public void bookSpot(int spotId, int vehicleId) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            // Validate: One vehicle can only have one active booking
            try (PreparedStatement check = con.prepareStatement("SELECT id FROM parking_transactions WHERE vehicle_id=? AND exit_time IS NULL")) {
                check.setInt(1, vehicleId);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        throw new Exception("This vehicle already has an active booking. Please release it or update it.");
                    }
                }
            }

            con.setAutoCommit(false);
            try {
                try (PreparedStatement updateSpot = con.prepareStatement("UPDATE parking_spots SET status='Occupied' WHERE id=?")) {
                    updateSpot.setInt(1, spotId);
                    updateSpot.executeUpdate();
                }
                try (PreparedStatement insertTx = con.prepareStatement("INSERT INTO parking_transactions (vehicle_id, spot_id, entry_time) VALUES (?, ?, NOW())")) {
                    insertTx.setInt(1, vehicleId);
                    insertTx.setInt(2, spotId);
                    insertTx.executeUpdate();
                }
                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void updateBooking(int txId, int newSpotId) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int oldSpotId = -1;
                try (PreparedStatement getSpot = con.prepareStatement("SELECT spot_id FROM parking_transactions WHERE id=?")) {
                    getSpot.setInt(1, txId);
                    try (ResultSet rs = getSpot.executeQuery()) {
                        if (rs.next()) oldSpotId = rs.getInt("spot_id");
                    }
                }
                
                if (oldSpotId != -1) {
                    // Release old spot
                    try (PreparedStatement updateOldSpot = con.prepareStatement("UPDATE parking_spots SET status='Available' WHERE id=?")) {
                        updateOldSpot.setInt(1, oldSpotId);
                        updateOldSpot.executeUpdate();
                    }
                    // Occupy new spot
                    try (PreparedStatement updateNewSpot = con.prepareStatement("UPDATE parking_spots SET status='Occupied' WHERE id=?")) {
                        updateNewSpot.setInt(1, newSpotId);
                        updateNewSpot.executeUpdate();
                    }
                    // Update transaction
                    try (PreparedStatement updateTx = con.prepareStatement("UPDATE parking_transactions SET spot_id=? WHERE id=?")) {
                        updateTx.setInt(1, newSpotId);
                        updateTx.setInt(2, txId);
                        updateTx.executeUpdate();
                    }
                    con.commit();
                } else {
                    con.rollback();
                    throw new Exception("Transaction not found.");
                }
            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<java.util.Map<String, Object>> getActiveBookings(int customerId) throws Exception {
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "SELECT pt.id, ps.spot_number, pt.entry_time " +
                           "FROM parking_transactions pt " +
                           "JOIN parking_spots ps ON pt.spot_id=ps.id " +
                           "WHERE pt.vehicle_id IN (SELECT id FROM vehicles WHERE owner_id=?) AND pt.exit_time IS NULL";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, customerId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                java.util.Map<String, Object> map = new java.util.HashMap<>();
                map.put("id", rs.getInt("id"));
                map.put("spot_number", rs.getString("spot_number"));
                map.put("entry_time", rs.getString("entry_time"));
                list.add(map);
            }
        }
        return list;
    }

    public void releaseBooking(int txId) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int spotId = -1;
                try (PreparedStatement getSpot = con.prepareStatement("SELECT spot_id FROM parking_transactions WHERE id=?")) {
                    getSpot.setInt(1, txId);
                    try (ResultSet rs = getSpot.executeQuery()) {
                        if (rs.next()) spotId = rs.getInt("spot_id");
                    }
                }
                if (spotId != -1) {
                    try (PreparedStatement updateTx = con.prepareStatement("UPDATE parking_transactions SET exit_time=NOW() WHERE id=?")) {
                        updateTx.setInt(1, txId);
                        updateTx.executeUpdate();
                    }
                    try (PreparedStatement updateSpot = con.prepareStatement("UPDATE parking_spots SET status='Available' WHERE id=?")) {
                        updateSpot.setInt(1, spotId);
                        updateSpot.executeUpdate();
                    }
                    con.commit();
                } else {
                    con.rollback();
                    throw new Exception("Spot not found for transaction.");
                }
            } catch (Exception e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public List<java.util.Map<String, Object>> getAllSpotsData() throws Exception {
        List<java.util.Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DatabaseConnection.getConnection()) {
            String query = "SELECT ps.id, ps.spot_number, ps.status, v.license_plate, pt.entry_time " +
                           "FROM parking_spots ps " +
                           "LEFT JOIN parking_transactions pt ON ps.id = pt.spot_id AND pt.exit_time IS NULL " +
                           "LEFT JOIN vehicles v ON pt.vehicle_id = v.id " +
                           "ORDER BY ps.id";
            PreparedStatement pst = con.prepareStatement(query);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                java.util.Map<String, Object> map = new java.util.HashMap<>();
                map.put("id", rs.getInt("id"));
                map.put("spot_number", rs.getString("spot_number"));
                map.put("status", rs.getString("status"));
                map.put("license_plate", rs.getString("license_plate"));
                map.put("entry_time", rs.getString("entry_time"));
                list.add(map);
            }
        }
        return list;
    }
}
