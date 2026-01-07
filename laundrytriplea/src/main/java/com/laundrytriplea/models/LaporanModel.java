package com.laundrytriplea.models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LaporanModel {
    private final DatabaseConnection dbConnection;

    public LaporanModel(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public int calculateTotalRevenue() throws SQLException {
        int totalRevenue = 0;
        String query = "SELECT SUM(totalBiaya) FROM `order` WHERE totalBiaya > 0";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                totalRevenue = rs.getInt(1);
            }
        }
        return totalRevenue;
    }
    
    public List<Order> getAllFinalOrders() throws SQLException {
        List<Order> orderList = new ArrayList<>();
        
        // QUERY UPDATE:
        // 1. Ambil T2.noTelp
        // 2. Ambil MAX(T4.tglSelesai)
        // 3. Ambil MAX(T6.namaLayanan) -> Join baru ke tabel Layanan (T6)
        String query = "SELECT T1.idOrder, T2.namaPelanggan, T3.username as kasirUsername, " +
                       "MAX(T4.tglMasuk) as tglMasuk, " +
                       "MAX(T4.tglSelesai) as tglSelesai, " +  // Baru
                       "T1.totalBiaya, T1.metodePembayaran, " +
                       "COUNT(T4.idSepatu) as totalItem, " +
                       "T2.noTelp, " + // Baru
                       "MAX(T6.namaLayanan) as namaLayanan, " + // Baru
                       "GROUP_CONCAT(CONCAT('[', T5.jenisSepatu, ' - ', T5.warnaSepatu, ' (Size ', T5.ukuranSepatu, ')]') SEPARATOR ', ') as rincianLengkap " +
                       "FROM `order` T1 " +
                       "JOIN pelanggan T2 ON T1.idPelanggan = T2.idPelanggan " +
                       "JOIN user T3 ON T1.idUser = T3.idUser " +
                       "JOIN detailorder T4 ON T1.idOrder = T4.idOrder " +
                       "JOIN sepatu T5 ON T4.idSepatu = T5.idSepatu " +
                       "JOIN layanan T6 ON T4.idLayanan = T6.idLayanan " + // Join ke Layanan
                       "WHERE T1.totalBiaya > 0 " + 
                       "GROUP BY T1.idOrder " + 
                       "ORDER BY tglMasuk DESC";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                orderList.add(new Order(
                    rs.getInt("idOrder"),
                    rs.getString("namaPelanggan"),
                    rs.getString("kasirUsername"),
                    rs.getDate("tglMasuk").toLocalDate(),
                    rs.getInt("totalBiaya"),
                    rs.getString("metodePembayaran"),
                    rs.getInt("totalItem"),
                    rs.getString("rincianLengkap"),
                    // Parameter Baru di Constructor:
                    rs.getDate("tglSelesai") != null ? rs.getDate("tglSelesai").toLocalDate() : null,
                    rs.getString("namaLayanan"),
                    rs.getString("noTelp")
                ));
            }
        }
        return orderList;
    }
}