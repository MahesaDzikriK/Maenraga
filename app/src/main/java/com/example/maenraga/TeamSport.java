package com.example.maenraga;

public class TeamSport {
    private int id;
    private String nama;
    private String logo;
    private String cabangOlahraga;
    private String negara;

    public TeamSport(int id, String nama, String logo, String cabangOlahraga, String negara) {
        this.id = id;
        this.nama = nama;
        this.logo = logo;
        this.cabangOlahraga = cabangOlahraga;
        this.negara = negara;
    }

    // Getters
    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getLogo() { return logo; }
    public String getCabangOlahraga() { return cabangOlahraga; }
    public String getNegara() { return negara; }
}
