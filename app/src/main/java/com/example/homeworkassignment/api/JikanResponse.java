package com.example.homeworkassignment.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class JikanResponse {
    @SerializedName("data")
    public List<AnimeData> data;

    public static class AnimeData {
        @SerializedName("title")
        public String title;
        @SerializedName("images")
        public Images images;
        @SerializedName("episodes")
        public Integer episodes;

        public static class Images {
            @SerializedName("jpg")
            public Jpg jpg;

            public static class Jpg {
                @SerializedName("image_url")
                public String imageUrl;
            }
        }
    }
}
