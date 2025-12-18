package org.example.healtech.dao;

import org.example.healtech.model.ChiTietDichVu;
import org.example.healtech.model.ChiTietThuoc;
import org.example.healtech.model.HoaDon;
import org.example.healtech.util.DBConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HoaDonDAO {

    /**
     * 1. Lấy thông tin chi tiết thuốc
     */
    public List<ChiTietThuoc> getChiTietThuoc(int maPhieuKham) throws SQLException {
        List<ChiTietThuoc> danhSach = new ArrayList<>();

        String sql = "SELECT t.TenThuoc, t.DonViTinh, ctdt.SoLuong, t.GiaBan " +
                "FROM PhieuKhamBenh pkb " +
                "JOIN DonThuoc dt ON pkb.MaPhieuKham = dt.MaPhieuKham " +
                "JOIN ChiTietDonThuoc ctdt ON dt.MaDonThuoc = ctdt.MaDonThuoc " +
                "JOIN Thuoc t ON ctdt.MaThuoc = t.MaThuoc " +
                "WHERE pkb.MaPhieuKham = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, maPhieuKham);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    danhSach.add(new ChiTietThuoc(
                            rs.getString("TenThuoc"),
                            rs.getString("DonViTinh"),
                            rs.getInt("SoLuong"),
                            rs.getDouble("GiaBan")
                    ));
                }
            }
        }
        return danhSach;
    }

    /**
     * 2. Lấy danh sách Chi Tiết Dịch Vụ
     */
    public List<ChiTietDichVu> getChiTietDichVu(int maPhieuKham) throws SQLException {
        List<ChiTietDichVu> danhSach = new ArrayList<>();

        String sql = "SELECT dv.TenDichVu, ctdv.ThanhTien " +
                "FROM ChiTietDichVu ctdv " +
                "JOIN DichVu dv ON ctdv.MaDichVu = dv.MaDichVu " +
                "WHERE ctdv.MaPhieuKham = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, maPhieuKham);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String tenDV = rs.getString("TenDichVu");
                    double giaTien = rs.getDouble("ThanhTien");
                    danhSach.add(new ChiTietDichVu(tenDV, giaTien));
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi truy vấn bảng ChiTietDichVu: " + e.getMessage());
        }

        return danhSach;
    }

    /**
     * 3. Lấy Tên Bệnh Nhân
     */
    public String getTenBenhNhan(int maPhieuKham) throws SQLException {
        String sql = "SELECT bn.HoTen " +
                "FROM PhieuKhamBenh pkb " +
                "JOIN BenhNhan bn ON pkb.MaBenhNhan = bn.MaBenhNhan " +
                "WHERE pkb.MaPhieuKham = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maPhieuKham);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getString("HoTen");
            }
        }
        return null;
    }

    /**
     * 4. Lấy Mã Bệnh Nhân
     */
    public int getMaBenhNhan(int maPhieuKham) throws SQLException {
        String sql = "SELECT MaBenhNhan FROM PhieuKhamBenh WHERE MaPhieuKham = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, maPhieuKham);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt("MaBenhNhan");
            }
        }
        return -1;
    }

    // ==========================================================
    // PHẦN THÊM MỚI VÀ CẬP NHẬT
    // ==========================================================

    /**
     * [MỚI] 5. Kiểm tra xem phiếu khám này đã được thanh toán chưa
     * @return true nếu đã có trong bảng HoaDon, false nếu chưa.
     */
    public boolean kiemTraDaThanhToan(int maPhieuKham) throws SQLException {
        boolean daThanhToan = false;
        String sql = "SELECT COUNT(*) FROM HoaDon WHERE MaPhieuKham = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, maPhieuKham);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Nếu kết quả đếm > 0 nghĩa là đã tồn tại hóa đơn
                    daThanhToan = rs.getInt(1) > 0;
                }
            }
        }
        return daThanhToan;
    }

    /**
     * [CẬP NHẬT] 6. Lưu Hóa Đơn
     * (Đã thêm bước kiểm tra trùng lặp)
     */
    public boolean luuHoaDon(HoaDon hoaDon) throws SQLException {
        // --- BƯỚC KIỂM TRA MỚI ---
        // Nếu đã thanh toán rồi thì trả về false ngay, không lưu nữa
        if (kiemTraDaThanhToan(hoaDon.getMaPhieuKham())) {
            System.out.println("Hóa đơn cho phiếu khám " + hoaDon.getMaPhieuKham() + " đã tồn tại.");
            return false;
        }

        // --- Logic lưu cũ của bạn ---
        String sql = "INSERT INTO HoaDon (MaPhieuKham, MaBenhNhan, NgayThanhToan, TongTien, TrangThai) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, hoaDon.getMaPhieuKham());
            pstmt.setInt(2, hoaDon.getMaBenhNhan());

            if (hoaDon.getNgayThanhToan() != null) {
                pstmt.setTimestamp(3, Timestamp.valueOf(hoaDon.getNgayThanhToan()));
            } else {
                pstmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            }

            pstmt.setDouble(4, hoaDon.getTongTien());
            pstmt.setString(5, hoaDon.getTrangThai());

            return pstmt.executeUpdate() > 0;
        }
    }
}