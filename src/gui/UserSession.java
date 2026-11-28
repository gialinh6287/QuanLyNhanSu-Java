package gui;

public class UserSession {
    private static String tenDangNhap;
    private static String quyenHan;
    private static String maNV;

    public static void setSession(String user, String role, String employeeId) {
        tenDangNhap = user;
        quyenHan = role;
        maNV = employeeId;
    }

    public static String getTenDangNhap() {
        return tenDangNhap;
    }

    public static String getQuyenHan() {
        return quyenHan;
    }

    public static String getMaNV() {
        return maNV;
    }

    public static boolean isAdmin() {
        return quyenHan != null && quyenHan.trim().equalsIgnoreCase("Admin");
    }

    public static void clear() {
        tenDangNhap = null;
        quyenHan = null;
        maNV = null;
    }    
}
