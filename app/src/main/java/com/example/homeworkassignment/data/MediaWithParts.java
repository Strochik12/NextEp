package com.example.homeworkassignment.data;

import androidx.room.Embedded;
import androidx.room.Relation;
import java.util.List;

public class MediaWithParts {
    @Embedded
    public MediaEntity media;

    @Relation(
        parentColumn = "id",
        entityColumn = "mediaId"
    )
    public List<PartEntity> parts;
}
