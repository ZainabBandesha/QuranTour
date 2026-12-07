package com.example.qurantour.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "translations")
public class Translation {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int ayahNumber;

    public String language; // "en" or "ur"

    public String text;

}
