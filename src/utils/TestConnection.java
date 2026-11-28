package utils;

import java.sql.Connection;

public class TestConnection {
    public static void main(String[] args) {
        System.out.println("Đang thử kết nối đến cơ sở dữ liệu QuanLyNhanSu...");
        
        // Gọi hàm getConnection() mà chúng ta vừa viết ở class DBConnection
        Connection conn = DBConnection.getConnection();
        
        if (conn != null) {
            System.out.println("Test thành công: Luồng kết nối đã sẵn sàng!");
        } else {
            System.out.println("Test thất bại: Không thể lấy được kết nối.");
        }
    }
}