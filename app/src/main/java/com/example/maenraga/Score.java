package com.example.maenraga;

public class Score {
    private int id;
    private String judul;
    private String timA;
    private int skorA;
    private String timB;
    private int skorB;
    private String tanggal;
    private String status;

    public Score(int id, String judul, String timA, int skorA, String timB, int skorB, String tanggal, String status) {
        this.id = id;
        this.judul = judul;
        this.timA = timA;
        this.skorA = skorA;
        this.timB = timB;
        this.skorB = skorB;
        this.tanggal = tanggal;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public String getJudul() {
        return judul;
    }

    public String getTimA() {
        return timA;
    }

    public int getSkorA() {
        return skorA;
    }

    public String getTimB() {
        return timB;
    }

    public int getSkorB() {
        return skorB;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getStatus() {
        return status;
    }
}

