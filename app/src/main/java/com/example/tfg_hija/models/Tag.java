package com.example.tfg_hija.models;

public class Tag {
    private String name;
    private boolean selected;

    public Tag(String name, boolean selected) {
        this.name = name;
        this.selected = selected;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean isSelected() { return selected; }
    public void setSelected(boolean selected) { this.selected = selected; }
}