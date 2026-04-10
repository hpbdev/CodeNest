package com.example.tfg_hija.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "feed_items")
public class FeedItem {

    public static final int TYPE_DISCUSSION = 0;
    public static final int TYPE_GUIDE = 1;

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String content;
    public String author;
    public int likes;
    public int views;
    public boolean isSaved;
    public boolean isLiked;
    public int type;
    public String tag;

    // Constructor vacío para Room (Imprescindible)
    public FeedItem() { }

    @Ignore // Room ignorará este constructor
    public FeedItem(String title, String content, String author, int type, String tag) {
        this.title = title;
        this.content = content;
        this.author = author;
        this.type = type;
        this.tag = tag;
        this.likes = 0;
        this.views = 0;
        this.isLiked = false;
        this.isSaved = false;
    }

    @Ignore // Room ignorará este constructor
    public FeedItem(int type, String title, String content, String tag, int likes, int views, String author) {
        this.type = type;
        this.title = title;
        this.content = content;
        this.tag = tag;
        this.likes = likes;
        this.views = views;
        this.author = author;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }
    public int getViews() { return views; }
    public void setViews(int views) { this.views = views; }
    public boolean isSaved() { return isSaved; }
    public void setSaved(boolean saved) { isSaved = saved; }
    public boolean isLiked() { return isLiked; }
    public void setLiked(boolean liked) { isLiked = liked; }
    public int getType() { return type; }
    public void setType(int type) { this.type = type; }
    public String getTag() { return tag; }
    public void setTag(String tag) { this.tag = tag; }
}