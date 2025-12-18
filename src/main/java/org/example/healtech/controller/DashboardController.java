package org.example.healtech.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import org.example.healtech.dao.DashboardDAO;

import java.net.URL;
import java.text.DecimalFormat;
import java.util.ResourceBundle;

public class DashboardController implements Initializable {

    // Các Label cũ
    @FXML private Label lblTotalPatients;
    @FXML private Label lblTotalDoctors;

    // Các Label mới cho Doanh thu
    @FXML private Label lblRevWeek;
    @FXML private Label lblRevMonth;
    @FXML private Label lblRevTotal;

    // Các Label mới cho Lịch hẹn theo thời gian
    @FXML private Label lblAppToday;
    @FXML private Label lblAppWeek;
    @FXML private Label lblAppMonth;

    // Các Label mới cho Trạng thái
    @FXML private Label lblStatusBooked;     // Đã đặt
    @FXML private Label lblStatusArrived;    // Đã đến
    @FXML private Label lblStatusCancelled;  // Đã hủy

    private DashboardDAO dao;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        dao = new DashboardDAO();
        loadAllStatistics();
    }

    private void loadAllStatistics() {
        DecimalFormat moneyFormat = new DecimalFormat("#,### VNĐ");

        // 1. Tải Nhân sự
        lblTotalPatients.setText(String.valueOf(dao.getTotalPatients()));
        lblTotalDoctors.setText(String.valueOf(dao.getTotalDoctors()));

        // 2. Tải Doanh Thu (Tuần, Tháng, Tổng)
        lblRevWeek.setText(moneyFormat.format(dao.getRevenueThisWeek()));
        lblRevMonth.setText(moneyFormat.format(dao.getRevenueThisMonth()));
        lblRevTotal.setText(moneyFormat.format(dao.getTotalRevenue()));

        // 3. Tải Lượng Lịch Hẹn (Hôm nay, Tuần, Tháng)
        lblAppToday.setText(String.valueOf(dao.getAppointmentsToday()));
        lblAppWeek.setText(String.valueOf(dao.getAppointmentsThisWeek()));
        lblAppMonth.setText(String.valueOf(dao.getAppointmentsThisMonth()));

        // 4. Tải Trạng Thái Lịch Hẹn
        // Lưu ý: Chuỗi truyền vào phải KHỚP CHÍNH XÁC với dữ liệu trong DB của bạn
        lblStatusBooked.setText(String.valueOf(dao.getAppointmentsByStatus("Đã đặt")));
        lblStatusArrived.setText(String.valueOf(dao.getAppointmentsByStatus("Đã khám"))); // Hoặc "Đã khám"
        lblStatusCancelled.setText(String.valueOf(dao.getAppointmentsByStatus("Đã hủy")));
    }
}