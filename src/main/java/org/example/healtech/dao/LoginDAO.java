package org.example.healtech.dao;

import org.example.healtech.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginDAO {

    public static boolean checkLogin(String email, String password) {
        String sql = "SELECT * FROM NhanVien WHERE Email = ? AND MatKhau = ?";
        // placeholder
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {





//            Tại sao dùng PreparedStatement thay vì Statement?
//            Chống SQL Injection

            stmt.setString(1, email);
            stmt.setString(2, password);
//            "cho  giá trị  biến email vào  (?) thứ nhất trong   SQL."

            ResultSet rs = stmt.executeQuery();
            return rs.next(); // Nếu có dòng trả về -> đúng tài khoản
//            rs.next() làm gì?
//            Di chuyển con trỏ đến dòng đầu tiên
//            Trả về true nếu có dữ liệu, false nếu không

        } catch (SQLException e) {
            System.err.println(" Lỗi khi kiểm tra đăng nhập: " + e.getMessage());
            return false;
        }
        /*tự động đóng (close)*/


//      static   gọi trực tiếp LoginDAO.checkLogin(...) mà không cần khởi tạo đối tượng new LoginDAO()
    }
}
