package com.example.homeworkassignment.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class AniListResponse {
    @SerializedName("data")
    public Data data;

    public static class Data {
        @SerializedName("Page")
        public Page page;
    }

    public static class Page {
        @SerializedName("media")
        public List<Media> media;
    }

    public static class Media {
        @SerializedName("id")
        public int id;
        @SerializedName("title")
        public Title title;
        @SerializedName("coverImage")
        public CoverImage coverImage;
        @SerializedName("episodes")
        public Integer episodes;
        @SerializedName("relations")
        public Relations relations;

        public String getDisplayName() {
            return title.english != null ? title.english : title.romaji;
        }
    }

    public static class Title {
        @SerializedName("romaji")
        public String romaji;
        @SerializedName("english")
        public String english;
    }

    public static class CoverImage {
        @SerializedName("large")
        public String large;
    }

    public static class Relations {
        @SerializedName("edges")
        public List<Edge> edges;
    }

    public static class Edge {
        @SerializedName("relationType")
        public String relationType; // e.g., "PREQUEL", "SEQUEL"
        @SerializedName("node")
        public Media node;
    }
}
