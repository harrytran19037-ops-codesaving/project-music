package com.example.project_music;

public class Song {
    private String title;
    private String artist;
    private int imageResId; // Để lưu ID hình ảnh từ thư mục drawable

    public Song(String title, String artist, int imageResId) {
        this.title = title;
        this.artist = artist;
        this.imageResId = imageResId;
    }

    // Getters
    public String getTitle() { return title; }
    public String getArtist() { return artist; }
    public int getImageResId() { return imageResId; }
}