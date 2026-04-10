package com.example.tfg_hija.models;

public class PostContentItem {
    public static final int TYPE_STEP = 1;
    public static final int TYPE_PARAGRAPH = 2;
    public static final int TYPE_IMAGE = 3;

    private int type;
    private int stepNumber; // Solo para TYPE_STEP
    private String text;
    private String imageUrl;

    // Constructores
    public PostContentItem(int type, String text) {
        this.type = type;
        this.text = text;
    }

    public PostContentItem(int type, int stepNumber, String text) {
        this.type = type;
        this.stepNumber = stepNumber;
        this.text = text;
    }

    public PostContentItem(String imageUrl) {
        this.type = TYPE_IMAGE;
        this.imageUrl = imageUrl;
    }

    // Getters y Setters
    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public int getStepNumber() { return stepNumber; }
    public void setStepNumber(int stepNumber) { this.stepNumber = stepNumber; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}