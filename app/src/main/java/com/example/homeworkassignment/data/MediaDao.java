package com.example.homeworkassignment.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;

@Dao
public interface MediaDao {
    @Transaction
    @Query("SELECT * FROM media_items")
    Flowable<List<MediaWithParts>> getAllMedia();

    @Transaction
    @Query("SELECT * FROM media_items WHERE id = :id")
    Flowable<MediaWithParts> getMediaById(long id);

    @Insert
    Single<Long> insertMedia(MediaEntity media);

    @Update
    Completable updateMedia(MediaEntity media);

    @Delete
    Completable deleteMedia(MediaEntity media);

    @Insert
    Completable insertPart(PartEntity part);

    @Update
    Completable updatePart(PartEntity part);

    @Delete
    Completable deletePart(PartEntity part);

    @Query("DELETE FROM media_parts WHERE mediaId = :mediaId")
    Completable deletePartsForMedia(long mediaId);
}
