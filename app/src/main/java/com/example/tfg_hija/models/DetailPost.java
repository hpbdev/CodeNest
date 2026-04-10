package com.example.tfg_hija.models;

import java.util.List;

public class DetailPost extends FeedItem {
    private List<PostContentItem> contentItems;
    private List<String> tags;
    private List<Comment> comments;
    private String createdAt;

    public DetailPost(FeedItem feedItem) {
        // CORRECCIÓN: Usamos .getTag() en lugar de .getMainTag()
        super(feedItem.getType(), feedItem.getTitle(), feedItem.getContent(),
                feedItem.getTag(), feedItem.getLikes(), feedItem.getViews(),
                feedItem.getAuthor());
    }

    // Getters y Setters
    public List<PostContentItem> getContentItems() { return contentItems; }
    public void setContentItems(List<PostContentItem> contentItems) { this.contentItems = contentItems; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public List<Comment> getComments() { return comments; }
    public void setComments(List<Comment> comments) { this.comments = comments; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}