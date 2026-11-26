package com.example.maenraga;

public class Comment {
    private int idKomentar;
    private int idKomentarInduk;
    private int level;
    private String konten;
    private String dibuatPada;
    private String namaPengguna;
    private String gambarPengguna;
    private String newsTitle;
    private int newsId;

    public Comment(int idKomentar, int idKomentarInduk, int level, String konten, String dibuatPada, String namaPengguna, String gambarPengguna, String newsTitle, int newsId) {
        this.idKomentar = idKomentar;
        this.idKomentarInduk = idKomentarInduk;
        this.level = level;
        this.konten = konten;
        this.dibuatPada = dibuatPada;
        this.namaPengguna = namaPengguna;
        this.gambarPengguna = gambarPengguna;
        this.newsTitle = newsTitle;
        this.newsId = newsId;
    }

    // Getters
    public int getIdKomentar() { return idKomentar; }
    public int getIdKomentarInduk() { return idKomentarInduk; }
    public int getLevel() { return level; }
    public String getKonten() { return konten; }
    public String getDibuatPada() { return dibuatPada; }
    public String getNamaPengguna() { return namaPengguna; }
    public String getGambarPengguna() { return gambarPengguna; }
    public String getNewsTitle() { return newsTitle; }
    public int getNewsId() { return newsId; }
}

