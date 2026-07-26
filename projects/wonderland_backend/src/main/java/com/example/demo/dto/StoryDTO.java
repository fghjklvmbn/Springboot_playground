package com.example.demo.dto;

public class StoryDTO {
    private Long storyId;
    private String title;
    private String thumbnail;
    private String author;
    private String genre;
    private int likes;
    private Boolean isShared;  // ① 필드 선언

    // 생성자
    public StoryDTO(Long storyId, String title, String thumbnail, String author, String genre, int likes, Boolean isShared) {
        this.storyId = storyId;
        this.title = title;
        this.thumbnail = thumbnail;
        this.author = author;
        this.genre = genre;
        this.likes = likes;
        this.isShared = isShared;  // ② 생성자에서 할당
    }

    // Getter/Setter
    public Long getStoryId() {
        return storyId;
    }

    public void setStoryId(Long storyId) {
        this.storyId = storyId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getThumbnail() {
        return thumbnail;
    }

    public void setThumbnail(String thumbnail) {
        this.thumbnail = thumbnail;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    // 좋아요 수 반영(getter/setter, setter시 DB 저장)
    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        this.likes = likes;
    }

    public Boolean getIsShared() {
        return isShared;
    }

    public void setIsShared(Boolean isShared) {
        this.isShared = isShared;
    }
}
