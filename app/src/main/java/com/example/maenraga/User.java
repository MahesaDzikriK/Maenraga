package com.example.maenraga;

public class User {
    private int id;
    private String namaPengguna;
    private String peran;
    private String fotoProfil;

    public User(int id, String namaPengguna, String peran, String fotoProfil) {
        this.id = id;
        this.namaPengguna = namaPengguna;
        this.peran = peran;
        this.fotoProfil = fotoProfil;
    }

    public int getId() {
        return id;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public String getPeran() {
        return peran;
    }

    public String getFotoProfil() {
        return fotoProfil;
    }
}

