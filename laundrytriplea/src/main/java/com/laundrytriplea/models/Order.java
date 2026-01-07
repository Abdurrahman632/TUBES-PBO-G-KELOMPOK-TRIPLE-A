package com.laundrytriplea.models;

import java.time.LocalDate;

public class Order {
    private int idOrder;
    // [MATERI: ASSOCIATION] Menyimpan nama pelanggan langsung
    private String namaPelanggan; 
    private String kasirUsername; 
    private LocalDate tglMasuk;
    private int totalBiaya;
    private String metodePembayaran;
    private int jumlahSepatu;       
    private String rincianSepatu;   
    
    // Atribut Tambahan untuk Laporan
    private LocalDate tglSelesai;
    private String namaLayanan;
    private String noTelp;

    // Constructor Lengkap
    public Order(int idOrder, String namaPelanggan, String kasirUsername, LocalDate tglMasuk, 
                 int totalBiaya, String metodePembayaran, int jumlahSepatu, String rincianSepatu,
                 LocalDate tglSelesai, String namaLayanan, String noTelp) {
        this.idOrder = idOrder;
        this.namaPelanggan = namaPelanggan;
        this.kasirUsername = kasirUsername;
        this.tglMasuk = tglMasuk;
        this.totalBiaya = totalBiaya;
        this.metodePembayaran = metodePembayaran;
        this.jumlahSepatu = jumlahSepatu;
        this.rincianSepatu = rincianSepatu;
        this.tglSelesai = tglSelesai;
        this.namaLayanan = namaLayanan;
        this.noTelp = noTelp;
    }

    // --- Semua Getter ---
    public int getIdOrder() { return idOrder; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public String getKasirUsername() { return kasirUsername; }
    public LocalDate getTglMasuk() { return tglMasuk; }
    public int getTotalBiaya() { return totalBiaya; }
    public String getMetodePembayaran() { return metodePembayaran; }
    public int getJumlahSepatu() { return jumlahSepatu; }
    public String getRincianSepatu() { return rincianSepatu; }
    
    public LocalDate getTglSelesai() { return tglSelesai; }
    public String getNamaLayanan() { return namaLayanan; }
    public String getNoTelp() { return noTelp; }
}