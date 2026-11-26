package com.example.maenraga;

public class VideoCategory {
    private int id;
    private String nama;
    private int jumlahVideo;

    public VideoCategory(int id, String nama, int jumlahVideo) {
        this.id = id;
        this.nama = nama;
        this.jumlahVideo = jumlahVideo;
    }

    // Getters
    public int getId() { return id; }
    public String getNama() { return nama; }
    public int getJumlahVideo() { return jumlahVideo; }
}
