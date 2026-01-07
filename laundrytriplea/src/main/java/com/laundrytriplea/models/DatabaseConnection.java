package com.laundrytriplea.models;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;

public class DatabaseConnection {
    private static final String DB_NAME = "laundry_triple_a";
    private final HikariDataSource dataSource;

    public DatabaseConnection() throws SQLException {
        createDatabaseIfNotExists(DB_NAME);
        
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/" + DB_NAME);
        config.setUsername("root");
        config.setPassword(""); 
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.setMaximumPoolSize(20);

        this.dataSource = new HikariDataSource(config);

        try (Connection conn = getConnection()) {
            setupTablesAndData(conn); 
        }
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null) dataSource.close();
    }

    private void createDatabaseIfNotExists(String dbName) throws SQLException {
        String sql = "CREATE DATABASE IF NOT EXISTS " + dbName;
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", "root", "");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
        }
    }

    private void setupTablesAndData(Connection connection) throws SQLException {
        Statement stmt = connection.createStatement();

        // 1. Tabel User
        stmt.execute("CREATE TABLE IF NOT EXISTS user (" +
                "idUser INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(100) NOT NULL UNIQUE, " +
                "password VARCHAR(255) NOT NULL, " +
                "role ENUM('Admin','Kasir') NOT NULL)");

        // 2. Tabel Layanan
        stmt.execute("CREATE TABLE IF NOT EXISTS layanan (" +
                "idLayanan INT AUTO_INCREMENT PRIMARY KEY, " +
                "namaLayanan ENUM('Reguler','Express') NOT NULL UNIQUE, " +
                "harga INT NOT NULL)");

        // 3. Tabel Pelanggan
        stmt.execute("CREATE TABLE IF NOT EXISTS pelanggan (" +
                "idPelanggan INT AUTO_INCREMENT PRIMARY KEY, " +
                "namaPelanggan VARCHAR(150) NOT NULL, " +
                "noTelp VARCHAR(20) DEFAULT NULL)");

        // 4. Tabel Order (Backtick digunakan karena 'order' adalah keyword SQL)
        // PERBAIKAN: Tanggal dihapus dari sini sesuai permintaan Anda
        stmt.execute("CREATE TABLE IF NOT EXISTS `order` (" +
                "idOrder INT AUTO_INCREMENT PRIMARY KEY, " +
                "idPelanggan INT NOT NULL, " +
                "idUser INT NOT NULL, " +
                "totalBiaya INT DEFAULT NULL, " +
                "metodePembayaran ENUM('Cash','Transfer') DEFAULT NULL, " +
                "FOREIGN KEY (idPelanggan) REFERENCES pelanggan(idPelanggan), " +
                "FOREIGN KEY (idUser) REFERENCES user(idUser))");

        // 5. Tabel Sepatu
        stmt.execute("CREATE TABLE IF NOT EXISTS sepatu (" +
                "idSepatu INT AUTO_INCREMENT PRIMARY KEY, " +
                "idPelanggan INT NOT NULL, " +
                "jenisSepatu VARCHAR(100) DEFAULT NULL, " +
                "warnaSepatu VARCHAR(50) DEFAULT NULL, " +
                "ukuranSepatu INT DEFAULT NULL, " +
                "FOREIGN KEY (idPelanggan) REFERENCES pelanggan(idPelanggan))");

        // 6. Tabel DetailOrder
        // PERBAIKAN: Tanggal masuk dan selesai dipindah ke sini
        stmt.execute("CREATE TABLE IF NOT EXISTS detailorder (" +
                "idOrder INT NOT NULL, " +
                "idSepatu INT NOT NULL, " +
                "idLayanan INT NOT NULL, " +
                "hargaSatuan INT NOT NULL, " +
                "tglMasuk DATE NOT NULL, " +
                "tglSelesai DATE DEFAULT NULL, " +
                "PRIMARY KEY (idOrder, idSepatu), " +
                "FOREIGN KEY (idOrder) REFERENCES `order`(idOrder), " +
                "FOREIGN KEY (idSepatu) REFERENCES sepatu(idSepatu), " +
                "FOREIGN KEY (idLayanan) REFERENCES layanan(idLayanan))");

        // Isi Data Dummy
        insertDummyData(connection);
        
        System.out.println("Struktur Database LaundryTripleA sinkron.");
    }

    private void insertDummyData(Connection connection) throws SQLException {
        // Dummy Layanan
        String layananSql = "INSERT IGNORE INTO layanan (idLayanan, namaLayanan, harga) VALUES " +
                            "(1, 'Reguler', 30000), (2, 'Express', 60000)";
        connection.createStatement().execute(layananSql);

        // Dummy User (Pass: rahasia123)
        insertUserIfNotExists(connection, "Achmad", "rahasia123", "Kasir");
        insertUserIfNotExists(connection, "Abay", "rahasia123", "Admin");
        insertUserIfNotExists(connection, "Aman", "rahasia123", "Kasir");
    }

    private void insertUserIfNotExists(Connection conn, String user, String pass, String role) throws SQLException {
        String check = "SELECT COUNT(*) FROM user WHERE username = ?";
        try (PreparedStatement pst = conn.prepareStatement(check)) {
            pst.setString(1, user);
            ResultSet rs = pst.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                String hash = BCrypt.hashpw(pass, BCrypt.gensalt());
                String ins = "INSERT INTO user (username, password, role) VALUES (?, ?, ?)";
                try (PreparedStatement instmt = conn.prepareStatement(ins)) {
                    instmt.setString(1, user);
                    instmt.setString(2, hash);
                    instmt.setString(3, role);
                    instmt.executeUpdate();
                }
            }
        }
    }
}