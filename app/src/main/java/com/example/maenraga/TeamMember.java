package com.example.maenraga;

public class TeamMember {
    private int id;
    private String namaLengkap;
    private String jabatan;
    private String foto;
    private String departemen;
    private String status;
    private String email;
    private String linkedinUrl;
    private String bioSingkat;

    public TeamMember(int id, String namaLengkap, String jabatan, String foto, String departemen, String status, String email, String linkedinUrl, String bioSingkat) {
        this.id = id;
        this.namaLengkap = namaLengkap;
        this.jabatan = jabatan;
        this.foto = foto;
        this.departemen = departemen;
        this.status = status;
        this.email = email;
        this.linkedinUrl = linkedinUrl;
        this.bioSingkat = bioSingkat;
    }

    // Getters
    public int getId() { return id; }
    public String getNamaLengkap() { return namaLengkap; }
    public String getJabatan() { return jabatan; }
    public String getFoto() { return foto; }
    public String getDepartemen() { return departemen; }
    public String getStatus() { return status; }
    public String getEmail() { return email; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public String getBioSingkat() { return bioSingkat; }
}

