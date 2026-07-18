package com.example.homeworkassignment.api;

import com.google.gson.annotations.SerializedName;

public class TvMazeSearchResponse {
    @SerializedName("show")
    public Show show;

    public static class Show {
        @SerializedName("id")
        public int id;
        @SerializedName("name")
        public String name;
        @SerializedName("type")
        public String type;
        @SerializedName("image")
        public Image image;

        public static class Image {
            @SerializedName("original")
            public String original;
            @SerializedName("medium")
            public String medium;
        }
    }
}
