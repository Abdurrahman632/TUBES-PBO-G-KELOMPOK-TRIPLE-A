package com.laundrytriplea.models;

// [MATERI: CLASS] Blueprint/Cetakan utama untuk Karyawan
public class Karyawan {
    
    // [MATERI: VISIBILITY / ENCAPSULATION]
    // Menggunakan 'protected' agar variabel ini HANYA bisa diakses oleh class ini
    // dan class turunannya (Admin & Kasir), tapi aman dari luar.
    protected int idUser;
    protected String username;
    protected String role;

    // [MATERI: CONSTRUCTOR]
    // Method khusus untuk inisialisasi objek saat pertama kali dibuat.
    public Karyawan(int idUser, String username, String role) {
        // [MATERI: KEYWORD THIS]
        // 'this' merujuk pada atribut class saat ini, membedakannya dengan parameter.
        this.idUser = idUser;
        this.username = username;
        this.role = role;
    }

    // [MATERI: POLYMORPHISM - PREPARATION]
    // Method ini disiapkan untuk di-Override (ditimpa) oleh subclass.
    // Ini adalah bentuk perilaku umum yang nanti akan dispesifikkan.
    public String getRoleTitle() {
        return "Karyawan Umum";
    }
    
    // [MATERI: ENCAPSULATION] Getter methods (Akses data)
    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getRole() { return role; }

    public void getInfo() {
        System.out.println("ID Karyawan: " + this.idUser + ", Role: " + this.role);
    }
}