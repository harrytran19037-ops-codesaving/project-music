package com.example.project_music;

public class Music {
    private int resourceID;
    private String Title;
    private String Artist;

    public Music(int resourceID, String title, String artist) {
        this.resourceID = resourceID;
        Title = title;
        Artist = artist;
    }

    public String getTitle() {
        return Title;
    }

    public void setTitle(String title) {
        Title = title;
    }

    public String getArtist() {
        return Artist;
    }

    public void setArtist(String artist) {
        Artist = artist;
    }

    public int getResourceID() {
        return resourceID;
    }

    public void setResourceID(int resourceID) {
        this.resourceID = resourceID;
    }
}
