package com.example.maenraga;

public class VideoOlahraga {
    private int id;
    private String judul;
    private String kategori;
    private String link;

    public VideoOlahraga(int id, String judul, String kategori, String link) {
        this.id = id;
        this.judul = judul;
        this.kategori = kategori;
        this.link = link;
    }

    // Getters
    public int getId() { return id; }
    public String getJudul() { return judul; }
    public String getKategori() { return kategori; }
    public String getLink() { return link; }
}
