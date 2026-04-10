package com.example.tfg_hija.models;

public class Comment {
    private int id;
    private int postId;
    private String userId;
    private String userName;
    private String userImage;
    private String text;
    private int likes;
    private String createdAt;
    private boolean isLiked;

    public Comment(String userName, String userImage, String text, int likes, String createdAt) {
        this.userName = userName;
        this.userImage = userImage;
        this.text = text;
        this.likes = likes;
        this.createdAt = createdAt;
        this.isLiked = false;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getPostId() { return postId; }
    public void setPostId(int postId) { this.postId = postId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserImage() { return userImage; }
    public void setUserImage(String userImage) { this.userImage = userImage; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public boolean isLiked() { return isLiked; }
    public void setLiked(boolean liked) { isLiked = liked; }
}