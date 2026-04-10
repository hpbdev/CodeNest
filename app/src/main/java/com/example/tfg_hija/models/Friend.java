package com.example.tfg_hija.models;

public class Friend {
    public static final int TYPE_FRIEND = 1;
    public static final int TYPE_REQUEST = 2;

    private int id;
    private int type; // TYPE_FRIEND o TYPE_REQUEST
    private String name;
    private String title;
    private String bio;
    private String avatarUrl;

    // Constructor SIMPLIFICADO
    public Friend(int type, String name, String title) {
        this.type = type;
        this.name = name;
        this.title = title;
    }

    // Constructor para perfil
    public Friend(int id, String name, String title, String bio, int type) {
        this.id = id;
        this.name = name;
        this.title = title;
        this.bio = bio;
        this.type = type;
    }

    // Getters y Setters (SOLO LOS NECESARIOS)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
}