package com.laundrytriplea.controllers.kasir;

import java.sql.SQLException;

import com.laundrytriplea.controllers.BaseController;
import com.laundrytriplea.models.DatabaseConnection;
import com.laundrytriplea.models.OrderModel;
import com.laundrytriplea.models.Pelanggan;
import com.laundrytriplea.models.SessionManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class OrderController extends BaseController {

    @FXML private TextField namaPelangganField;
    @FXML private TextField noTelpField;
    @FXML private TextField kasirField;
    // DatePicker DIHAPUS dari sini
    @FXML private TextField qtyField;
    @FXML private ComboBox<String> metodePembayaranBox;
    @FXML private Label perkiraanTotalLabel;
    @FXML private Label errorLabel;
    
    private OrderModel orderModel;
    private int jumlahSepatu = 1;

    @FXML
    public void initialize() {
        super.initialize(); // Init sidebar

        
        try {
            this.orderModel = new OrderModel(new DatabaseConnection());
        } catch (SQLException e) {
            e.printStackTrace();
        }

        kasirField.setText(SessionManager.getCurrentUsername() + " (Anda)");
        metodePembayaranBox.setItems(FXCollections.observableArrayList("Cash", "Transfer"));
        metodePembayaranBox.setValue("Cash");
        
        qtyField.setText(String.valueOf(jumlahSepatu));
        updatePerkiraanTotal();
    }

    @FXML
    private void increaseQty() {
        jumlahSepatu++;
        qtyField.setText(String.valueOf(jumlahSepatu));
        updatePerkiraanTotal();
    }

    @FXML
    private void decreaseQty() {
        if (jumlahSepatu > 1) {
            jumlahSepatu--;
            qtyField.setText(String.valueOf(jumlahSepatu));
            updatePerkiraanTotal();
        }
    }

    private void updatePerkiraanTotal() {
        // Estimasi pakai harga reguler (30k)
        int perkiraan = OrderModel.hitungTotal(jumlahSepatu);
        perkiraanTotalLabel.setText(String.format("PERKIRAAN TOTAL BIAYA : Rp %d", perkiraan));
    }

    @FXML
    private void handleOrderEntry() {
        String nama = namaPelangganField.getText();
        String telp = noTelpField.getText();
        String metodePembayaran = metodePembayaranBox.getValue();
        
        if (nama.isEmpty() || telp.isEmpty()) {
            errorLabel.setText("Nama dan Nomor Telepon wajib diisi.");
            return;
        }

        try {
            Pelanggan pelangganBaru = new Pelanggan(nama, telp);
            
            // Panggil Model (Tanpa Tanggal)
            int[] newIds = orderModel.createNewOrder(pelangganBaru, metodePembayaran, jumlahSepatu);
            
            int idOrderBaru = newIds[0];
            int idPelangganBaru = newIds[1];
            
            SessionManager.setTempOrderData(idOrderBaru, idPelangganBaru, jumlahSepatu);
            loadScene("/fxml/kasir/DetailOrder.fxml"); // Pindah ke halaman detail
            
        } catch (SQLException e) {
            e.printStackTrace();
            errorLabel.setText("Database Error: " + e.getMessage());
        }
    }
}