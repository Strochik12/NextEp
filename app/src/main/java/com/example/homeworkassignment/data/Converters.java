package com.example.homeworkassignment.data;

import androidx.room.TypeConverter;

public class Converters {
    @TypeConverter
    public static String fromMediaType(MediaType type) {
        return type == null ? null : type.name();
    }

    @TypeConverter
    public static MediaType toMediaType(String value) {
        return value == null ? null : MediaType.valueOf(value);
    }
}
