package smartparking.server.model;

import smartparking.common.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {
    public User authenticate(String username, String password) throws Exception {
        try (Connection con = DatabaseConnection.getConnection()) {
            if (con == null) throw new Exception("Database connection failed");
            
            String query = "SELECT id, role FROM users WHERE username=? AND password=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), username, rs.getString("role"));
            }
        }
        return null;
    }
}
