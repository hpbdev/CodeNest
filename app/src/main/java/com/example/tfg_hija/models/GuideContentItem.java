package com.example.tfg_hija.models;

import android.view.View;

public class GuideContentItem {
    private String type; // "STEP" o "PARAGRAPH"
    private int stepNumber;
    private View view;
    private String imagePath; // Para cuando implementes imágenes

    public GuideContentItem() {}

    // Getters y setters
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getStepNumber() { return stepNumber; }
    public void setStepNumber(int stepNumber) { this.stepNumber = stepNumber; }

    public View getView() { return view; }
    public void setView(View view) { this.view = view; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
}