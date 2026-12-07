package com.example.qurantour.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface AyahDao {

    @Insert
    void insertAll(List<Ayah> ayahs);

    @Query("SELECT * FROM ayahs WHERE id = :id")
    LiveData<Ayah> getAyahById(int id);

    @Query("SELECT COUNT(*) FROM ayahs")
    int getCount();

    @Query("SELECT * FROM ayahs WHERE id BETWEEN :start AND :end")
    LiveData<List<Ayah>> getAyahsRange(int start, int end);

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surah ORDER BY ayahNumber ASC")
    LiveData<List<Ayah>> getAyahsBySurah(int surah);

    @Query("SELECT * FROM ayahs WHERE id IN (:ids)")
    List<Ayah> getAyahsByIds(List<Integer> ids);

    @Query("SELECT * FROM translations WHERE ayahNumber BETWEEN :start AND :end AND language = :lang")
    LiveData<List<Translation>> getTranslations(int start, int end, String lang);
}
