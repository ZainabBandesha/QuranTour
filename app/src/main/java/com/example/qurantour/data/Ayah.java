package com.example.qurantour.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "ayahs")
public class Ayah {

    @PrimaryKey
    public int id;

    public int surahNumber;
    public int ayahNumber;

    public String text;

    public Ayah(int id, int surahNumber, int ayahNumber, String text) {
        this.id = id;
        this.surahNumber = surahNumber;
        this.ayahNumber = ayahNumber;
        this.text = text;
    }
}
