package com.laundrytriplea.models;

// [MATERI: CLASS] Cetakan untuk objek Pelanggan
public class Pelanggan {
    // [MATERI: ENCAPSULATION - PRIVATE]
    // Atribut dibuat 'private' untuk menyembunyikan data (Information Hiding).
    // Akses dari luar hanya boleh lewat method Getter/Setter.
    private int idPelanggan;
    private String namaPelanggan;
    private String noTelp;

    // [MATERI: CONSTRUCTOR OVERLOADING]
    // Constructor 1: Untuk data baru (sebelum masuk DB, belum punya ID)
    public Pelanggan(String namaPelanggan, String noTelp) {
        this.namaPelanggan = namaPelanggan;
        this.noTelp = noTelp;
    }

    // Constructor 2: Untuk data dari DB (sudah punya ID)
    // Namanya sama 'Pelanggan', tapi parameternya beda -> Ini Overloading.
    public Pelanggan(int idPelanggan, String namaPelanggan, String noTelp) {
        this.idPelanggan = idPelanggan;
        this.namaPelanggan = namaPelanggan;
        this.noTelp = noTelp;
    }

    // [MATERI: GETTER & SETTER]
    // Memberikan akses terkontrol untuk membaca (get) dan mengubah (set) data.
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }

    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }
    
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
}