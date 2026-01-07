package com.laundrytriplea.models;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OrderModel {
    private final DatabaseConnection dbConnection;

    public OrderModel(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }
    
    // Helper hitung total
    public static int hitungTotal(int jumlahSepatu) {
        return jumlahSepatu * 30000; // Default Reguler
    }

    public static int hitungTotal(int jumlahSepatu, int hargaLayanan) {
        return jumlahSepatu * hargaLayanan;
    }

    /** * TAHAP 1: Membuat Order Awal 
     * Tabel 'order' kolomnya: idOrder, idPelanggan, idUser, totalBiaya, metodePembayaran.
     * TIDAK ADA TANGGAL DI SINI.
     */
    public int[] createNewOrder(Pelanggan pelanggan, String metodePembayaran, int jumlahSepatu) throws SQLException {
        int idPelangganBaru;
        int idOrderBaru;
        Connection conn = null;

        try { 
            conn = dbConnection.getConnection(); 
            conn.setAutoCommit(false); 

            // 1. INSERT Pelanggan
            String insertPelanggan = "INSERT INTO pelanggan (namaPelanggan, noTelp) VALUES (?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertPelanggan, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, pelanggan.getNamaPelanggan());
                stmt.setString(2, pelanggan.getNoTelp());
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) idPelangganBaru = rs.getInt(1);
                    else throw new SQLException("Gagal mendapatkan ID Pelanggan.");
                }
            }

            // 2. INSERT Order (Perhatikan tanda backtick `order`)
            // Total biaya di-set NULL dulu karena belum final
            String insertOrder = "INSERT INTO `order` (idPelanggan, idUser, totalBiaya, metodePembayaran) VALUES (?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, idPelangganBaru);
                stmt.setInt(2, SessionManager.getCurrentUserId());
                stmt.setNull(3, java.sql.Types.INTEGER); 
                stmt.setString(4, metodePembayaran);
                stmt.executeUpdate();

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) idOrderBaru = rs.getInt(1);
                    else throw new SQLException("Gagal mendapatkan ID Order.");
                }
            }

            // 3. INSERT Sepatu (Dummy dulu tanpa detail)
            String insertSepatu = "INSERT INTO sepatu (idPelanggan) VALUES (?)";
            try (PreparedStatement stmt = conn.prepareStatement(insertSepatu)) {
                for (int i = 0; i < jumlahSepatu; i++) {
                    stmt.setInt(1, idPelangganBaru);
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }
            
            conn.commit(); 
            return new int[]{idOrderBaru, idPelangganBaru};

        } catch (SQLException e) {
            if (conn != null) conn.rollback(); 
            throw e; 
        } finally {
            if (conn != null) conn.setAutoCommit(true);
        }
    }

    // Mengambil ID sepatu untuk proses detail
    public List<Sepatu> getSepatuIdsByOrder(int idOrder, int idPelanggan) throws SQLException {
        List<Sepatu> sepatuList = new ArrayList<>();
        // Ambil sepatu milik pelanggan ini yang datanya masih kosong (baru diinput)
        String query = "SELECT idSepatu FROM sepatu WHERE idPelanggan = ? ORDER BY idSepatu DESC"; 
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, idPelanggan);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sepatuList.add(new Sepatu(rs.getInt("idSepatu"))); 
                }
            }
        }
        return sepatuList;
    }

    /** * TAHAP 2: Finalisasi Order & Masukkan Detail
     * Tabel 'detailorder' kolomnya: idOrder, idSepatu, idLayanan, hargaSatuan, tglMasuk, tglSelesai.
     * TANGGAL MASUK DI SINI.
     */
    public void updateFinalOrder(int idOrder, List<Sepatu> detailSepatuList, int idLayanan, int hargaSatuan, int totalFinal, LocalDate tglMasuk, LocalDate tglSelesai) throws SQLException {
        Connection conn = null;
        try { 
            conn = dbConnection.getConnection(); 
            conn.setAutoCommit(false); 

            // 1. UPDATE Info Sepatu (Jenis, Warna, Ukuran)
            String updateSepatu = "UPDATE sepatu SET jenisSepatu = ?, warnaSepatu = ?, ukuranSepatu = ? WHERE idSepatu = ?";
            
            // 2. INSERT ke DetailOrder (Di sini kita masukkan TANGGAL)
            String insertDetail = "INSERT INTO detailorder (idOrder, idSepatu, idLayanan, hargaSatuan, tglMasuk, tglSelesai) VALUES (?, ?, ?, ?, ?, ?)";
            
            try (PreparedStatement stmtSepatu = conn.prepareStatement(updateSepatu);
                 PreparedStatement stmtDetail = conn.prepareStatement(insertDetail)) {

                for (Sepatu s : detailSepatuList) {
                    // Batch Update Sepatu
                    stmtSepatu.setString(1, s.getJenisSepatu());
                    stmtSepatu.setString(2, s.getWarnaSepatu());
                    stmtSepatu.setInt(3, s.getUkuranSepatu());
                    stmtSepatu.setInt(4, s.getIdSepatu());
                    stmtSepatu.addBatch();

                    // Batch Insert Detail Order
                    stmtDetail.setInt(1, idOrder);
                    stmtDetail.setInt(2, s.getIdSepatu());
                    stmtDetail.setInt(3, idLayanan);
                    stmtDetail.setInt(4, hargaSatuan);
                    stmtDetail.setDate(5, Date.valueOf(tglMasuk));
                    stmtDetail.setDate(6, Date.valueOf(tglSelesai));
                    stmtDetail.addBatch();
                }
                stmtSepatu.executeBatch();
                stmtDetail.executeBatch();
            }

            // 3. UPDATE Total Biaya di tabel Order (backtick `order`)
            String updateTotal = "UPDATE `order` SET totalBiaya = ? WHERE idOrder = ?";
            try (PreparedStatement stmt = conn.prepareStatement(updateTotal)) {
                stmt.setInt(1, totalFinal);
                stmt.setInt(2, idOrder);
                stmt.executeUpdate();
            }

            conn.commit(); 
        } catch (SQLException e) {
            if (conn != null) conn.rollback(); 
            throw e; 
        } finally {
            if (conn != null) conn.setAutoCommit(true);
        }
    }
    
    // Ambil Data Layanan
    public List<Layanan> getAllLayanan() throws SQLException {
        List<Layanan> list = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM layanan")) {
            while(rs.next()) {
                list.add(new Layanan(rs.getInt("idLayanan"), rs.getString("namaLayanan"), rs.getInt("harga")));
            }
        }
        return list;
    }
}