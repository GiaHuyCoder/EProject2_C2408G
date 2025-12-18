package org.example.healtech.dao;

import org.example.healtech.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardDAO {

    // --- CÁC HÀM CŨ (GIỮ NGUYÊN HOẶC SỬA NHẸ) ---

    public int getTotalPatients() {
        return getCount("SELECT COUNT(*) FROM BenhNhan");
    }

    public int getTotalDoctors() {
        return getCount("SELECT COUNT(*) FROM NhanVien WHERE ChucVu = 'Bác sĩ'");
    }

    // --- 1. NHÓM THỐNG KÊ LỊCH HẸN THEO THỜI GIAN ---

    public int getAppointmentsToday() {
        return getCount("SELECT COUNT(*) FROM LichHen WHERE DATE(ThoiGianHen) = CURRENT_DATE()");
    }

    public int getAppointmentsThisWeek() {
        // Mode 1: Tuần bắt đầu từ Thứ 2
        return getCount("SELECT COUNT(*) FROM LichHen WHERE YEARWEEK(ThoiGianHen, 1) = YEARWEEK(CURRENT_DATE(), 1)");
    }

    public int getAppointmentsThisMonth() {
        return getCount("SELECT COUNT(*) FROM LichHen WHERE YEAR(ThoiGianHen) = YEAR(CURRENT_DATE()) AND MONTH(ThoiGianHen) = MONTH(CURRENT_DATE())");
    }

    // --- 2. NHÓM THỐNG KÊ DOANH THU ---

    public double getTotalRevenue() {
        return getSum("SELECT SUM(TongTien) FROM HoaDon WHERE TrangThai = 'Đã thanh toán'");
    }

    public double getRevenueThisWeek() {
        return getSum("SELECT SUM(TongTien) FROM HoaDon WHERE TrangThai = 'Đã thanh toán' AND YEARWEEK(NgayThanhToan, 1) = YEARWEEK(CURRENT_DATE(), 1)");
    }

    public double getRevenueThisMonth() {
        return getSum("SELECT SUM(TongTien) FROM HoaDon WHERE TrangThai = 'Đã thanh toán' AND YEAR(NgayThanhToan) = YEAR(CURRENT_DATE()) AND MONTH(NgayThanhToan) = MONTH(CURRENT_DATE())");
    }

    // --- 3. NHÓM THỐNG KÊ TRẠNG THÁI LỊCH HẸN ---

    public int getAppointmentsByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM LichHen WHERE TrangThai = ?";
        int count = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status); // Truyền tham số: 'Đã đặt', 'Đã hủy', 'Đã đến'
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                count = rs.getInt(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    // --- HÀM PHỤ TRỢ ---
    private int getCount(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }

    private double getSum(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (Exception e) { e.printStackTrace(); }
        return 0;
    }
}