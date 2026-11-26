package com.example.maenraga;

public class News {
    private int id;
    private String judul;
    private String gambar;
    private String dibuatPada;
    private String namaPenulis;
    private String status;

    public News(int id, String judul, String gambar, String dibuatPada, String namaPenulis, String status) {
        this.id = id;
        this.judul = judul;
        this.gambar = gambar;
        this.dibuatPada = dibuatPada;
        this.namaPenulis = namaPenulis;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getJudul() {
        return judul;
    }

    public String getGambar() {
        return gambar;
    }

    public String getDibuatPada() {
        return dibuatPada;
    }

    public String getNamaPenulis() {
        return namaPenulis;
    }

    public String getStatus() {
        return status;
    }
}

