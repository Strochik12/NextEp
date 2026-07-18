package com.example.homeworkassignment.api;

import io.reactivex.rxjava3.core.Single;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AniListApi {
    @POST(".")
    Single<AniListResponse> searchAnime(@Body AniListRequest request);
}
