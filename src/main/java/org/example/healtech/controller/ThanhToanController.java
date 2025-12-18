package org.example.healtech.controller;

import org.example.healtech.model.DataHolder;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.example.healtech.dao.HoaDonDAO;
import org.example.healtech.model.ChiTietDichVu;
import org.example.healtech.model.ChiTietThuoc;
import org.example.healtech.model.HoaDon;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class ThanhToanController {

    // --- Các thành phần FXML ---
    @FXML private TextField txtMaPhieuKham;
    @FXML private Label lblTenBenhNhan;
    @FXML private Label lblTongTienThuoc;
    @FXML private Label lblTongCong;
    @FXML private Button btnXacNhanThanhToan;

    // --- Bảng Thuốc ---
    @FXML private TableView<ChiTietThuoc> chiTietThuocTable;
    @FXML private TableColumn<ChiTietThuoc, String> colTenThuoc;
    @FXML private TableColumn<ChiTietThuoc, String> colDonVi;
    @FXML private TableColumn<ChiTietThuoc, Integer> colSoLuong;
    @FXML private TableColumn<ChiTietThuoc, Double> colGiaBan;
    @FXML private TableColumn<ChiTietThuoc, Double> colThanhTien;

    // --- Bảng Dịch Vụ ---
    @FXML private TableView<ChiTietDichVu> chiTietDichVuTable;
    @FXML private TableColumn<ChiTietDichVu, String> colTenDichVu;
    @FXML private TableColumn<ChiTietDichVu, Double> colPhiDichVu;
    @FXML private Label lblTongTienDichVu;

    // --- Hình thức Thanh toán ---
    @FXML private ToggleGroup paymentMethodGroup;
    @FXML private RadioButton radioTienMat;
    @FXML private RadioButton radioThe;
    @FXML private RadioButton radioChuyenKhoan;
    @FXML private HBox tienMatBox;
    @FXML private TextField txtTienKhachDua;
    @FXML private Label lblTienThoiLai;

    // --- Biến nội bộ ---
    private final HoaDonDAO hoaDonDAO = new HoaDonDAO();
    private final NumberFormat currencyFormatter;

    // --- Biến tạm ---
    private int currentMaPhieuKham = -1;
    private int currentMaBenhNhan = -1;
    private double currentTongTien = 0;

    public ThanhToanController() {
        this.currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
    }

    @FXML
    public void initialize() {
        // 1. Cấu hình bảng thuốc
        colTenThuoc.setCellValueFactory(new PropertyValueFactory<>("tenThuoc"));
        colDonVi.setCellValueFactory(new PropertyValueFactory<>("donViTinh"));
        colSoLuong.setCellValueFactory(new PropertyValueFactory<>("soLuong"));
        colGiaBan.setCellValueFactory(new PropertyValueFactory<>("giaBan"));
        colThanhTien.setCellValueFactory(new PropertyValueFactory<>("thanhTien"));
        formatColumnCurrency(colGiaBan);
        formatColumnCurrency(colThanhTien);

        // 2. Cấu hình bảng dịch vụ
        colTenDichVu.setCellValueFactory(new PropertyValueFactory<>("tenDichVu"));
        colPhiDichVu.setCellValueFactory(new PropertyValueFactory<>("phiDichVu"));
        formatColumnCurrency(colPhiDichVu);

        // 3. Đặt lại giao diện
        resetView();

        // 4. Cài đặt logic thanh toán
        setupPaymentLogic();

        // 5. Kiểm tra dữ liệu từ trang khác
        checkDataTuTrangKhac();
    }

    /**
     * Tự động kiểm tra data từ trang Khám Bệnh gửi sang
     */
    private void checkDataTuTrangKhac() {
        if (DataHolder.maPhieuKhamThanhToan != -1) {
            System.out.println("Nhận được mã phiếu từ trang khám: " + DataHolder.maPhieuKhamThanhToan);
            txtMaPhieuKham.setText(String.valueOf(DataHolder.maPhieuKhamThanhToan));
            handleTinhTien(null);
            DataHolder.maPhieuKhamThanhToan = -1;
        }
    }

    /**
     * [QUAN TRỌNG] Hàm tính tiền và hiển thị thông tin
     * ĐÃ CẬP NHẬT: Logic kiểm tra trạng thái thanh toán
     */
    @FXML
    void handleTinhTien(ActionEvent event) {
        String maPhieuKhamStr = txtMaPhieuKham.getText();
        if (maPhieuKhamStr == null || maPhieuKhamStr.trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng nhập Mã Phiếu Khám.");
            return;
        }

        try {
            int maPhieuKham = Integer.parseInt(maPhieuKhamStr);

            // --- [MỚI] 1. KIỂM TRA TRẠNG THÁI THANH TOÁN ---
            // Gọi hàm mới trong DAO để xem phiếu này trả tiền chưa
            boolean daThanhToan = hoaDonDAO.kiemTraDaThanhToan(maPhieuKham);

            // 2. Lấy tên bệnh nhân
            String tenBenhNhan = hoaDonDAO.getTenBenhNhan(maPhieuKham);
            if (tenBenhNhan == null) {
                showAlert(Alert.AlertType.ERROR, "Không tìm thấy", "Không tìm thấy bệnh nhân cho Mã Phiếu Khám này.");
                resetView();
                return;
            }
            lblTenBenhNhan.setText(tenBenhNhan);

            // 3. Lấy chi tiết thuốc và dịch vụ
            List<ChiTietThuoc> danhSachThuoc = hoaDonDAO.getChiTietThuoc(maPhieuKham);
            chiTietThuocTable.setItems(FXCollections.observableArrayList(danhSachThuoc));

            List<ChiTietDichVu> danhSachDichVu = hoaDonDAO.getChiTietDichVu(maPhieuKham);
            chiTietDichVuTable.setItems(FXCollections.observableArrayList(danhSachDichVu));

            // 4. Tính toán tổng tiền
            double tongThuoc = danhSachThuoc.stream().mapToDouble(ChiTietThuoc::getThanhTien).sum();
            double tongDichVu = danhSachDichVu.stream().mapToDouble(ChiTietDichVu::getPhiDichVu).sum();
            double tongCong = tongThuoc + tongDichVu;

            lblTongTienThuoc.setText(formatCurrency(tongThuoc));
            lblTongTienDichVu.setText(formatCurrency(tongDichVu));
            lblTongCong.setText(formatCurrency(tongCong));

            // 5. Lưu thông tin tạm
            this.currentMaPhieuKham = maPhieuKham;
            this.currentMaBenhNhan = hoaDonDAO.getMaBenhNhan(maPhieuKham);
            this.currentTongTien = tongCong;

            // --- [MỚI] 6. XỬ LÝ GIAO DIỆN DỰA TRÊN TRẠNG THÁI ---
            if (daThanhToan) {
                // A. Nếu ĐÃ thanh toán:
                showAlert(Alert.AlertType.INFORMATION, "Trạng thái", "Phiếu khám này ĐÃ ĐƯỢC THANH TOÁN.");

                btnXacNhanThanhToan.setDisable(true); // Khóa nút
                btnXacNhanThanhToan.setText("ĐÃ THANH TOÁN"); // Đổi tên nút

                // Khóa các ô nhập liệu để tránh thao tác thừa
                setInputsDisable(true);

            } else {
                // B. Nếu CHƯA thanh toán:
                btnXacNhanThanhToan.setDisable(false); // Mở nút
                btnXacNhanThanhToan.setText("XÁC NHẬN THANH TOÁN"); // Đổi tên nút về bình thường

                // Mở khóa ô nhập liệu
                setInputsDisable(false);

                // Tính lại tiền thối (nếu đang chọn tiền mặt)
                if (radioTienMat.isSelected()) {
                    calculateChange();
                }
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi định dạng", "Mã Phiếu Khám phải là một con số.");
            resetView();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi CSDL", "Không thể tải dữ liệu: " + e.getMessage());
            resetView();
        }
    }

    /**
     * [MỚI] Hàm hỗ trợ: Bật/Tắt các ô nhập liệu
     */
    private void setInputsDisable(boolean disable) {
        txtTienKhachDua.setDisable(disable);
        radioTienMat.setDisable(disable);
        radioThe.setDisable(disable);
        radioChuyenKhoan.setDisable(disable);
    }

    @FXML
    void handleXacNhanThanhToan(ActionEvent event) {
        if (currentMaPhieuKham == -1 || currentMaBenhNhan == -1) {
            showAlert(Alert.AlertType.WARNING, "Chưa có dữ liệu", "Vui lòng nhấn 'Tính Tiền' trước khi thanh toán.");
            return;
        }

        String hinhThucTT = getSelectedPaymentMethod();
        if (hinhThucTT == null) {
            showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng chọn hình thức thanh toán.");
            return;
        }

        // Kiểm tra tiền khách đưa (nếu là tiền mặt)
        if (hinhThucTT.equals("Tiền mặt")) {
            try {
                String tienKhachDuaText = txtTienKhachDua.getText().replace(".", "").replace(",", "");
                if (tienKhachDuaText.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng nhập số tiền khách đưa.");
                    return;
                }
                double tienKhachDua = Double.parseDouble(tienKhachDuaText);
                if (tienKhachDua < this.currentTongTien) {
                    showAlert(Alert.AlertType.WARNING, "Chưa đủ tiền", "Số tiền khách đưa nhỏ hơn tổng cộng.");
                    return;
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi định dạng", "Số tiền khách đưa không hợp lệ.");
                return;
            }
        }

        btnXacNhanThanhToan.setDisable(true);
        btnXacNhanThanhToan.setText("Đang xử lý...");

        try {
            HoaDon hoaDon = new HoaDon(
                    currentMaPhieuKham,
                    currentMaBenhNhan,
                    LocalDate.now(),
                    currentTongTien,
                    "Đã thanh toán"
            );
            // Quan trọng: Set thời gian đầy đủ
            hoaDon.setNgayThanhToan(java.time.LocalDateTime.now());

            boolean luuThanhCong = hoaDonDAO.luuHoaDon(hoaDon);

            if (luuThanhCong) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Thanh toán thành công và đã lưu hóa đơn.");

                // [MỚI] Sau khi thanh toán xong thì tải lại trạng thái để khóa nút ngay lập tức
                handleTinhTien(null);
            } else {
                showAlert(Alert.AlertType.ERROR, "Thất bại", "Lỗi khi lưu hóa đơn (có thể đã tồn tại).");
                btnXacNhanThanhToan.setDisable(false);
                btnXacNhanThanhToan.setText("XÁC NHẬN THANH TOÁN");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Lỗi CSDL", "Không thể lưu hóa đơn: " + e.getMessage());
            btnXacNhanThanhToan.setDisable(false);
            btnXacNhanThanhToan.setText("XÁC NHẬN THANH TOÁN");
        }
    }

    private void resetView() {
        txtMaPhieuKham.clear();
        lblTenBenhNhan.setText("[Tên Bệnh Nhân]");
        chiTietThuocTable.setItems(FXCollections.observableArrayList());
        lblTongTienThuoc.setText(formatCurrency(0));

        chiTietDichVuTable.setItems(FXCollections.observableArrayList());
        lblTongTienDichVu.setText(formatCurrency(0));
        lblTongCong.setText(formatCurrency(0));

        currentMaPhieuKham = -1;
        currentMaBenhNhan = -1;
        currentTongTien = 0;

        if (btnXacNhanThanhToan != null) {
            btnXacNhanThanhToan.setDisable(true);
            btnXacNhanThanhToan.setText("XÁC NHẬN THANH TOÁN");
        }

        // [MỚI] Đảm bảo mở lại input khi reset
        setInputsDisable(false);

        if (paymentMethodGroup != null) {
            radioTienMat.setSelected(true);
        }
        if (txtTienKhachDua != null) {
            txtTienKhachDua.clear();
        }
        if (lblTienThoiLai != null) {
            lblTienThoiLai.setText(formatCurrency(0));
        }
    }

    @FXML
    public void handleMouseEnter(javafx.scene.input.MouseEvent event) {
        checkDataTuTrangKhac();
    }

    // --- Các hàm tiện ích giữ nguyên ---

    private String formatCurrency(double amount) {
        return currencyFormatter.format(amount).replace("₫", "VND").replaceAll("\\s+", " ").trim();
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private <T> void formatColumnCurrency(TableColumn<T, Double> column) {
        column.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(formatCurrency(price));
                }
            }
        });
    }

    private void setupPaymentLogic() {
        tienMatBox.managedProperty().bind(radioTienMat.selectedProperty());
        tienMatBox.visibleProperty().bind(radioTienMat.selectedProperty());

        txtTienKhachDua.textProperty().addListener((observable, oldValue, newValue) -> {
            calculateChange();
        });

        paymentMethodGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle != radioTienMat) {
                txtTienKhachDua.clear();
                lblTienThoiLai.setText(formatCurrency(0));
            }
        });
    }

    private void calculateChange() {
        try {
            String tienKhachDuaText = txtTienKhachDua.getText().replace(".", "").replace(",", "");
            if (tienKhachDuaText.isEmpty()) {
                lblTienThoiLai.setText(formatCurrency(0));
                return;
            }

            double tienKhachDua = Double.parseDouble(tienKhachDuaText);
            double tienThoiLai = tienKhachDua - this.currentTongTien;

            if (tienThoiLai < 0) {
                lblTienThoiLai.setText("Chưa đủ");
                lblTienThoiLai.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            } else {
                lblTienThoiLai.setText(formatCurrency(tienThoiLai));
                lblTienThoiLai.setStyle("-fx-text-fill: blue; -fx-font-weight: bold;");
            }
        } catch (NumberFormatException e) {
            lblTienThoiLai.setText("Không hợp lệ");
            lblTienThoiLai.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
        }
    }

    private String getSelectedPaymentMethod() {
        RadioButton selectedRadio = (RadioButton) paymentMethodGroup.getSelectedToggle();
        if (selectedRadio != null) {
            return selectedRadio.getText();
        }
        return null;
    }
}