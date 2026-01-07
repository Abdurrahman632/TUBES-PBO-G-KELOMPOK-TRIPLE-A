package com.laundrytriplea.models;

// [MATERI: INHERITANCE]
// Keyword 'extends' menunjukkan Admin adalah turunan (Subclass) dari Karyawan.
// Admin otomatis memiliki idUser, username, dan role tanpa perlu diketik ulang.
public class Admin extends Karyawan {

    public Admin(int idUser, String username) {
        // [MATERI: SUPER]
        // Menggunakan 'super()' untuk memanggil constructor dari Parent Class (Karyawan)
        super(idUser, username, "Admin");
    }

    // [MATERI: POLYMORPHISM - OVERRIDING]
    // Kita menimpa (override) method getRoleTitle() milik Karyawan.
    // Walaupun nama methodnya sama, perilakunya beda khusus untuk Admin.
    @Override
    public String getRoleTitle() {
        return "ADMIN (Administrator)";
    }
}