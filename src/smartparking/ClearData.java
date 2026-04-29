package smartparking;

import java.sql.Connection;
import java.sql.Statement;
import smartparking.server.model.DatabaseConnection;

public class ClearData {
    public static void main(String[] args) {
        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {
            
            // Disable foreign key checks temporarily
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 0;");
            
            // Delete transactions and reset ID
            stmt.executeUpdate("DELETE FROM parking_transactions;");
            stmt.executeUpdate("ALTER TABLE parking_transactions AUTO_INCREMENT = 1;");
            
            // Delete vehicles and reset ID
            stmt.executeUpdate("DELETE FROM vehicles;");
            stmt.executeUpdate("ALTER TABLE vehicles AUTO_INCREMENT = 1;");
            
            // Reset all spots to Available
            stmt.executeUpdate("UPDATE parking_spots SET status='Available';");
            
            // Re-enable checks
            stmt.executeUpdate("SET FOREIGN_KEY_CHECKS = 1;");
            
            System.out.println("SUCCESS_CLEARED_DATA");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
