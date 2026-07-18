package com.example.homeworkassignment.api;

public class AniListRequest {
    private String query;
    private Variables variables;

    public AniListRequest(String query, String search) {
        this.query = query;
        this.variables = new Variables(search);
    }

    public static class Variables {
        private String search;
        public Variables(String search) { this.search = search; }
    }
}
