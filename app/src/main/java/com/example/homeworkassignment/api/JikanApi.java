package com.example.homeworkassignment.api;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface JikanApi {
    @GET("anime")
    Single<JikanResponse> searchAnime(@Query("q") String query);
}
