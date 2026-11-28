package utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Chuỗi kết nối đến SQL Server
            String url = "jdbc:sqlserver://localhost:1433;databaseName=QUANLYNHANSU;encrypt=true;trustServerCertificate=true;";
            
            // Nạp Driver JDBC vừa add vào libraries
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            
            // Kết nối bằng tài khoản sa (với "sa" là tên tài khoản và mật khẩu bạn vừa đặt)
            conn = DriverManager.getConnection(url, "sa", "123456");
            
            System.out.println("Kết nối CSDL thành công!");
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            System.out.println("Kết nối CSDL thất bại: " + e.getMessage());
        }
        return conn;
    }
}