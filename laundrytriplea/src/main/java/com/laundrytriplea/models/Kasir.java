package com.laundrytriplea.models;

// [MATERI: INHERITANCE]
// Kasir juga merupakan turunan dari Karyawan (Hierarki Class).
public class Kasir extends Karyawan {

    public Kasir(int idUser, String username) {
        super(idUser, username, "Kasir");
    }

    // [MATERI: POLYMORPHISM - OVERRIDING]
    // Implementasi spesifik untuk Kasir.
    @Override
    public String getRoleTitle() {
        return "KASIR (Petugas Transaksi)";
    }
}