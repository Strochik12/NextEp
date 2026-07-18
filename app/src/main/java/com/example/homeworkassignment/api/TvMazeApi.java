package com.example.homeworkassignment.api;

import java.util.List;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TvMazeApi {
    @GET("search/shows")
    Single<List<TvMazeSearchResponse>> searchShows(@Query("q") String query);

    @GET("shows/{id}/seasons")
    Single<List<TvMazeSeason>> getSeasons(@Path("id") int showId);
}
