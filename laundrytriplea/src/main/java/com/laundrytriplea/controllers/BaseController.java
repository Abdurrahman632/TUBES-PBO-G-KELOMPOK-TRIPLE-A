package com.laundrytriplea.controllers;

import java.io.IOException;

import com.laundrytriplea.models.SessionManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// [MATERI: ABSTRACT CLASS]
// Class ini bersifat 'abstract', artinya TIDAK BISA dibuat objeknya (new BaseController() = Error).
// Class ini hanya berfungsi sebagai kerangka dasar/template untuk controller lain.
public abstract class BaseController {

    @FXML protected VBox sidebar;
    @FXML protected Button dashboardButton;
    @FXML protected Button orderButton;
    @FXML protected Button manajemenButton;
    @FXML protected Button logoutButton;

    @FXML
    public void initialize() {
        // Inisialisasi umum jika diperlukan
    }

    // Method untuk logika tombol dashboard (Pindah sesuai Role)
    @FXML
    public void showDashboard(ActionEvent event) {
        String role = SessionManager.getCurrentUserRole();
        // Ternary operator: Jika Admin ke AdminDashboard, jika bukan ke KasirDashboard
        String fxmlFile = "Admin".equals(role) ? "/fxml/admin/AdminDashboard.fxml" : "/fxml/kasir/KasirDashboard.fxml";
        loadScene(fxmlFile, event);
    }

    // Method navigasi ke Order Entry (Khusus Kasir)
    @FXML
    public void showOrderEntry() {
        if ("Kasir".equals(SessionManager.getCurrentUserRole())) {
            loadScene("/fxml/kasir/OrderEntry.fxml");
        }
    }
    
    // Method navigasi ke Manajemen (Khusus Admin)
    @FXML
    public void showManajemen() {
        if ("Admin".equals(SessionManager.getCurrentUserRole())) {
            loadScene("/fxml/admin/ManagementDashboard.fxml");
        }
    }

    // [MATERI: INHERITANCE]
    // Method Logout ini ditulis satu kali di sini (Parent), 
    // tapi bisa dipakai oleh AdminDashboardController & KasirDashboardController (Child).
    @FXML
    public void handleLogout(ActionEvent event) {
        SessionManager.logout();
        loadScene("/fxml/auth/Login.fxml", event);
    }

    // Method Handle Back (WAJIB ADA untuk tombol Kembali)
    @FXML
    public void handleBack(ActionEvent event) {
        showDashboard(event);
    }

    // --- Helper Methods (Protected agar hanya bisa diakses class turunan) ---

    protected void loadScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            // Mengambil stage dari sidebar (karena method ini dipanggil tanpa event ActionEvent)
            Stage stage = (Stage) sidebar.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.setMaximized(true); 
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    protected void loadScene(String fxmlFile, ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
            stage.setMaximized(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}