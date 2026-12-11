import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/hospital_db";
        String user = "root";
        String password = "abar_1003";

        try {
            Connection con = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connected to database successfully!");
            con.close();
        } catch (SQLException e) {
            System.out.println("❌ Connection failed!");
            e.printStackTrace();
        }
    }
}