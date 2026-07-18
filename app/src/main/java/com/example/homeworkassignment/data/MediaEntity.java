package com.example.homeworkassignment.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "media_items")
public class MediaEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;

    public String title;
    public String posterUrl;
    public float rating;
    public MediaType type;
    public String note;
    public long lastInteractionTime; // For "Recent" sorting

    public MediaEntity(String title, String posterUrl, float rating, MediaType type, String note) {
        this.title = title;
        this.posterUrl = posterUrl;
        this.rating = rating;
        this.type = type;
        this.note = note;
        this.lastInteractionTime = System.currentTimeMillis();
    }
}
