package smartparking.server.model;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String BASE_URL = "jdbc:mysql://127.0.0.1:3306/";
    private static final String DB_NAME = "smart_parking";
    private static final String URL = BASE_URL + DB_NAME + "?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static void initDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(BASE_URL + "?useSSL=false&allowPublicKeyRetrieval=true", USER, PASSWORD);
                 java.sql.Statement stmt = conn.createStatement()) {
                
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                stmt.executeUpdate("USE " + DB_NAME);
                
                java.io.File sqlFile = new java.io.File("database.sql");
                if (sqlFile.exists()) {
                    java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(sqlFile));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) {
                        if (!line.trim().isEmpty() && !line.trim().startsWith("--")) {
                            sb.append(line);
                            if (line.trim().endsWith(";")) {
                                stmt.executeUpdate(sb.toString());
                                sb.setLength(0);
                            }
                        }
                    }
                    br.close();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() {
        Connection connection = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
}
