package com.example.maenraga;

public class CabangOlahraga {
    private int id;
    private String nama;
    private String deskripsi;

    public CabangOlahraga(int id, String nama, String deskripsi) {
        this.id = id;
        this.nama = nama;
        this.deskripsi = deskripsi;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getDeskripsi() {
        return deskripsi;
    }
}
