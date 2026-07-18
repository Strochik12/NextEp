package com.example.homeworkassignment.data;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "media_parts",
    foreignKeys = @ForeignKey(
        entity = MediaEntity.class,
        parentColumns = "id",
        childColumns = "mediaId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("mediaId")}
)
public class PartEntity {
    @PrimaryKey(autoGenerate = true)
    public long partId;
    public long mediaId;

    public String partTitle;
    public int totalEpisodes;
    public int watchedEpisodes;

    public PartEntity(long mediaId, String partTitle, int totalEpisodes, int watchedEpisodes, int sequenceOrder) {
        this.mediaId = mediaId;
        this.partTitle = partTitle;
        this.totalEpisodes = totalEpisodes;
        this.watchedEpisodes = watchedEpisodes;
    }
}
