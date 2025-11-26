package com.example.demo.controller;

import com.example.demo.DAO.HoaDonDAO;
import com.example.demo.DAO.SanPhamDAO;
import com.example.demo.models.HoaDon;
import com.example.demo.models.SanPham;
import com.example.demo.utils.StageSwitch;
import com.example.demo.utils.UserSession;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.image.Image;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SellerViewController {

    @FXML private StackPane contentPane;
    @FXML private Button btnQuanLySanPham;
    @FXML private Button btnXacNhanDonHang;
    @FXML private Button btnThongKeDoanhThu;
    @FXML private Button logoutButton;

    @FXML
    private void initialize() {
        btnQuanLySanPham.setOnAction(e -> showProductManager());
        btnXacNhanDonHang.setOnAction(e -> showOrderConfirmation());
        btnThongKeDoanhThu.setOnAction(e -> showRevenueStatistics());
        logoutButton.setOnAction(e -> handleLogout());
        contentPane.widthProperty().addListener((obs, oldVal, newVal) -> showProductManager());

        Platform.runLater(this::showProductManager);
    }

    private String extractFileName(Image img) {
        if (img == null) return null;
        String url = img.getUrl();
        return url.substring(url.lastIndexOf('/') + 1);
    }

    private void showProductManager() {

        String seller = UserSession.getCurrentUser().getUserName();
        List<SanPham> products = SanPhamDAO.getSellerProducts(seller);

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setPadding(new Insets(20));

        contentPane.widthProperty().addListener((obs, oldVal, newVal) -> showProductManager());

        int col = 0, row = 0;

        for (SanPham sp : products) {

            VBox card = new VBox(10);
            card.setPadding(new Insets(15));
            card.setAlignment(Pos.CENTER);
            card.setStyle("""
            -fx-background-color: white;
            -fx-background-radius: 15;
            -fx-border-radius: 15;
            -fx-border-color: #d0d0d0;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 3);
            -fx-cursor: hand;
        """);

            card.setOnMouseEntered(e -> {
                card.setStyle("""
                -fx-background-color: #f8faff;
                -fx-background-radius: 15;
                -fx-border-radius: 15;
                -fx-border-color: #8ecae6;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 12, 0, 0, 4);
                -fx-cursor: hand;
            """);
            });

            card.setOnMouseExited(e -> {
                card.setStyle("""
                -fx-background-color: white;
                -fx-background-radius: 15;
                -fx-border-radius: 15;
                -fx-border-color: #d0d0d0;
                -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 3);
                -fx-cursor: hand;
            """);
            });
            ImageView imageView = new ImageView(sp.getImage());
            imageView.setFitWidth(160);
            imageView.setFitHeight(160);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);

            Label name = new Label(sp.getProduct_name());
            name.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #023047;");

            Label price = new Label("💲 " + sp.getProduct_price() + " đ");
            price.setStyle("-fx-font-size: 14; -fx-text-fill: #219ebc; -fx-font-weight: bold;");

            Label qty = new Label("Kho: " + sp.getProduct_quantity());
            qty.setStyle("-fx-font-size: 13; -fx-text-fill: #555;");
            HBox btnBox = new HBox(10);
            btnBox.setAlignment(Pos.CENTER);

            Button editBtn = new Button("Sửa");
            editBtn.setStyle("""
            -fx-background-color: #8ecae6;
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-background-radius: 8;
        """);

            Button deleteBtn = new Button("Xóa");
            deleteBtn.setStyle("""
            -fx-background-color: #e63946;
            -fx-text-fill: white;
            -fx-font-weight: bold;
            -fx-background-radius: 8;
        """);

            editBtn.setOnAction(e -> editProduct(sp));
            deleteBtn.setOnAction(e -> deleteProduct(sp));

            btnBox.getChildren().addAll(editBtn, deleteBtn);
            card.getChildren().addAll(imageView, name, price, qty, btnBox);

            int columnCount = Math.max(1, (int) (contentPane.getWidth() / 250));

            grid.add(card, col++, row);

            if (col >= columnCount) {
                col = 0;
                row++;
            }
        }

        // card thêm
        VBox addCard = new VBox(10);
        addCard.setAlignment(Pos.CENTER);
        addCard.setPadding(new Insets(20));
        addCard.setStyle("""
        -fx-background-color: #e9fff1;
        -fx-background-radius: 15;
        -fx-border-radius: 15;
        -fx-border-color: #4caf50;
        -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0, 0, 3);
    """);

        Label plus = new Label("+");
        plus.setStyle("-fx-font-size: 48; -fx-text-fill: #4caf50; -fx-font-weight: bold;");

        Label addText = new Label("Thêm sản phẩm");
        addText.setStyle("-fx-font-size: 16; -fx-text-fill: #2e7d32; -fx-font-weight: bold;");

        addCard.getChildren().addAll(plus, addText);
        addCard.setOnMouseClicked(e -> addProduct());

        grid.add(addCard, col, row);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent;");

        contentPane.getChildren().setAll(scroll);
    }

    private void addProduct() {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Thêm sản phẩm mới");
        dialog.setHeaderText("Nhập thông tin sản phẩm");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField name = new TextField();
        TextField category = new TextField();
        TextField quantity = new TextField();
        TextField price = new TextField();

        Label imgLabel = new Label("Chưa chọn ảnh");

        // ======== PREVIEW ẢNH ========
        ImageView preview = new ImageView();
        preview.setFitWidth(120);
        preview.setFitHeight(120);
        preview.setPreserveRatio(true);

        final File[] chosenFile = {null};

        // ======== BUTTON CHỌN ẢNH ========
        Button chooseImg = new Button("Chọn ảnh");
        chooseImg.setOnAction(e -> {
            javafx.stage.FileChooser ch = new javafx.stage.FileChooser();
            ch.getExtensionFilters().add(
                    new javafx.stage.FileChooser.ExtensionFilter("Image Files", "*.jpg", "*.png", "*.jpeg")
            );

            File file = ch.showOpenDialog(dialog.getDialogPane().getScene().getWindow());

            if (file != null) {
                chosenFile[0] = file;
                imgLabel.setText(file.getName());

                preview.setImage(new Image(file.toURI().toString()));
            }
        });

        grid.addRow(0, new Label("Tên:"), name);
        grid.addRow(1, new Label("Loại:"), category);
        grid.addRow(2, new Label("Số lượng:"), quantity);
        grid.addRow(3, new Label("Giá:"), price);
        grid.addRow(4, chooseImg, imgLabel);
        grid.add(preview, 1, 5);  // <<< HIỂN THỊ PREVIEW ẢNH Ở DÒNG 5, CỘT 1

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {

                if (chosenFile[0] == null) {
                    showAlert("Thiếu ảnh", "Vui lòng chọn ảnh sản phẩm!");
                    return;
                }
                SanPhamDAO.DuplicateCheckResult dup = SanPhamDAO.checkProductDuplicate(
                        chosenFile[0].getName(),
                        UserSession.getCurrentUser().getUserName()
                );

                if (dup.imageExists) {
                    showAlert("Ảnh bị trùng", "Ảnh này bạn đã dùng ở sản phẩm khác.\nHãy chọn ảnh khác!");
                    return;
                }


                try {
                    int qty = Integer.parseInt(quantity.getText());
                    int pr = Integer.parseInt(price.getText());

                    String id = "SP" + System.currentTimeMillis();

                    File dest = new File("src/main/resources/com/example/demo/images/" + chosenFile[0].getName());
                    Files.copy(chosenFile[0].toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);

                    SanPham sp = new SanPham(id, name.getText(), category.getText(),
                            UserSession.getCurrentUser().getUserName(),
                            null, qty, pr, "Available");

                    boolean ok = SanPhamDAO.addProduct(sp, chosenFile[0].getName());

                    if (ok) showAlert("Thành công", "Đã thêm sản phẩm!");
                    else showAlert("Lỗi", "Không thể thêm sản phẩm.");

                    showProductManager();

                } catch (Exception ex) {
                    showAlert("Lỗi", "Số lượng hoặc giá không đúng!");
                }
            }
        });

    }


    private void editProduct(SanPham sp) {

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Sửa sản phẩm");

        TextField name = new TextField(sp.getProduct_name());
        TextField cat = new TextField(sp.getProduct_category());
        TextField qty = new TextField(String.valueOf(sp.getProduct_quantity()));
        TextField pr = new TextField(String.valueOf(sp.getProduct_price()));

        Label img = new Label("Giữ nguyên");
        final File[] newImg = {null};

        Button choose = new Button("Đổi ảnh");
        choose.setOnAction(e -> {
            javafx.stage.FileChooser ch = new javafx.stage.FileChooser();
            ch.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Image", "*.png", "*.jpg"));
            newImg[0] = ch.showOpenDialog(dialog.getDialogPane().getScene().getWindow());
            if (newImg[0] != null) img.setText(newImg[0].getName());
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.addRow(0, new Label("Tên:"), name);
        grid.addRow(1, new Label("Loại:"), cat);
        grid.addRow(2, new Label("Số lượng:"), qty);
        grid.addRow(3, new Label("Giá:"), pr);
        grid.addRow(4, choose, img);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                SanPhamDAO.DuplicateCheckResult dup = SanPhamDAO.checkProductDuplicate(
                        (newImg[0] != null ? newImg[0].getName() : extractFileName(sp.getImage())),
                        sp.getUsername()
                );

                if (newImg[0] == null || extractFileName(sp.getImage()).equals(newImg[0].getName())) {
                    dup.imageExists = false;
                }

                if (dup.imageExists) {
                    showAlert("Trùng ảnh", "Ảnh này đã được dùng ở sản phẩm khác!");
                    return;
                }


                try {
                    String imgName = extractFileName(sp.getImage());

                    if (newImg[0] != null) {
                        File dest = new File("src/main/resources/com/example/demo/images/" + newImg[0].getName());
                        Files.copy(newImg[0].toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        imgName = newImg[0].getName();
                    }

                    SanPham updated = new SanPham(
                            sp.getProduct_id(),
                            name.getText(),
                            cat.getText(),
                            sp.getUsername(),
                            sp.getImage(),
                            Integer.parseInt(qty.getText()),
                            Integer.parseInt(pr.getText()),
                            sp.getStatus()
                    );

                    boolean ok = SanPhamDAO.updateProduct(updated, imgName);

                    if (ok) showAlert("Thành công", "Sửa thành công!");
                    else showAlert("Lỗi", "Không thể sửa!");

                    showProductManager();

                } catch (Exception ex) {
                    ex.printStackTrace();
                    showAlert("Lỗi", "Sai format số!");
                }
            }
        });
    }

    private void deleteProduct(SanPham sp) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Xóa sản phẩm");
        alert.setHeaderText("Bạn chắc chắn muốn xóa?");
        alert.setContentText(sp.getProduct_name());

        alert.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {

                if (SanPhamDAO.deleteProduct(sp.getProduct_id())) {
                    showAlert("Hoàn tất", "Đã xóa sản phẩm.");
                } else {
                    showAlert("Lỗi", "Không thể xóa.");
                }

                showProductManager();
            }
        });
    }


    private void showOrderConfirmation() {

        String seller = UserSession.getCurrentUser().getUserName();
        List<HoaDon> bills = HoaDonDAO.getBillsForSeller(seller);

        VBox list = new VBox(12);
        list.setPadding(new Insets(20));

        if (bills.isEmpty()) {
            list.getChildren().add(new Label("❌ Chưa có đơn hàng nào!"));
        }

        for (HoaDon bill : bills) {

            HBox item = new HBox(20);
            item.setPadding(new Insets(12));
            item.setStyle("-fx-background-color: #f1f1f1; -fx-background-radius: 10;");

            Label info = new Label(
                    "Hóa đơn: " + bill.getBill_id() +
                            "\nKhách hàng: " + bill.getUsername() +
                            "\nSản phẩm: " + bill.getProduct_id() +
                            "\nSố lượng: " + bill.getQuantity() +
                            "\nTrạng thái: " + bill.getStatus()
            );

            VBox actions = new VBox(10);

            switch (bill.getStatus()) {
                case "Pending" -> {

                    Button approve = new Button("Duyệt");
                    approve.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");

                    Button deny = new Button("Từ chối");
                    deny.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white;");

                    approve.setOnAction(e -> {
                        boolean ok = HoaDonDAO.updateStatus(bill.getBill_id(), "Approved");
                        if (ok) showAlert("Thành công", "Đã duyệt đơn hàng!");
                        showOrderConfirmation();
                    });

                    deny.setOnAction(e -> {
                        boolean ok = HoaDonDAO.updateStatus(bill.getBill_id(), "Denied");
                        if (ok) showAlert("Đã từ chối", "Bạn đã từ chối đơn hàng!");
                        showOrderConfirmation();
                    });

                    actions.getChildren().addAll(approve, deny);
                }

                case "Approved" -> {

                    Label waiting = new Label("✔ Đã duyệt — đang chờ Customer thanh toán…");
                    waiting.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    actions.getChildren().add(waiting);
                }


                case "Denied" -> {

                    Label denied = new Label("❌ Đơn hàng đã bị từ chối");
                    denied.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    actions.getChildren().add(denied);
                }
                case "Paid" -> {
                    Label paid = new Label("Customer đã thanh toán ✔");
                    paid.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    actions.getChildren().add(paid);
                }

            }

            item.getChildren().addAll(info, actions);
            list.getChildren().add(item);
        }

        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        contentPane.getChildren().setAll(scroll);
    }



    private void showRevenueStatistics() {

        contentPane.getChildren().clear();

        String seller = UserSession.getCurrentUser().getUserName();
        List<HoaDon> paidBills = HoaDonDAO.getPaidBillsForSeller(seller);

        VBox root = new VBox(25);
        root.setPadding(new Insets(20));
        root.getChildren().add(new Label("📊 Thống kê doanh thu (Đơn hàng đã thanh toán)"));

        if (paidBills.isEmpty()) {
            root.getChildren().add(new Label("❌ Chưa có đơn hàng nào đã thanh toán."));
            contentPane.getChildren().setAll(root);
            return;
        }

        int totalRevenue = 0;
        Map<String, Integer> revenueMap = new HashMap<>();

        for (HoaDon bill : paidBills) {

            SanPham sp = SanPhamDAO.getProductById(bill.getProduct_id());
            int price = sp.getProduct_price();
            int qty = bill.getQuantity();
            int revenue = price * qty;

            totalRevenue += revenue;

            revenueMap.put(sp.getProduct_name(),
                    revenueMap.getOrDefault(sp.getProduct_name(), 0) + revenue);
        }

        Label summary = new Label("💰 Tổng doanh thu: " + totalRevenue + " VNĐ");
        summary.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #176B87;");
        root.getChildren().add(summary);

        PieChart pieChart = new PieChart();
        pieChart.setTitle("Tỷ lệ doanh thu theo sản phẩm");

        for (Map.Entry<String, Integer> entry : revenueMap.entrySet()) {
            pieChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        pieChart.setLegendVisible(true);
        pieChart.setLabelsVisible(true);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Sản phẩm");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Doanh thu (VNĐ)");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Biểu đồ doanh thu theo sản phẩm");

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Doanh thu");

        for (Map.Entry<String, Integer> entry : revenueMap.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }

        barChart.getData().add(series);

        VBox detailList = new VBox(10);
        detailList.getChildren().add(new Label("📄 Danh sách hóa đơn đã thanh toán:"));

        for (HoaDon bill : paidBills) {
            SanPham sp = SanPhamDAO.getProductById(bill.getProduct_id());
            int revenue = sp.getProduct_price() * bill.getQuantity();

            Label info = new Label(
                    "Hóa đơn: " + bill.getBill_id() +
                            " | SP: " + sp.getProduct_name() +
                            " | SL: " + bill.getQuantity() +
                            " | Doanh thu: " + revenue + " VNĐ"
            );

            detailList.getChildren().add(info);
        }

        VBox container = new VBox(25,
                summary,
                new Label("📊 Biểu đồ doanh thu"),
                pieChart,
                barChart,
                new Separator(),
                detailList
        );

        ScrollPane scroll = new ScrollPane(container);
        scroll.setFitToWidth(true);

        contentPane.getChildren().setAll(scroll);
    }



    private void handleLogout() {
        UserSession.clear();
        StageSwitch.switchSceneFromNode(logoutButton, "login_view.fxml", "Đăng nhập");
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
