package com.example.qurantour.data;

import android.content.Context;
import android.util.Log;

import androidx.lifecycle.LiveData;
import java.util.List;

public class QuranRepository {

    private final AyahDao dao;

    public QuranRepository(Context context) {
        QuranDatabase db = QuranDatabase.getInstance(context);
        dao = db.ayahDao();
    }

    public void insertIfEmpty(Context context) {
        new Thread(() -> {
            int count = dao.getCount();
            Log.d("QURAN_DB", "Current ayah count: " + count);

            if (count == 0) {
                List<Ayah> ayahs = QuranJsonLoader.load(context);
                if (ayahs != null) {
                    dao.insertAll(ayahs);
                    Log.d("QURAN_DB", "Inserted ayahs: " + ayahs.size());
                } else {
                    Log.e("QURAN_DB", "JSON loading failed");
                }
            }
        }).start();
    }

    public LiveData<Ayah> getAyah(int id) {
        return dao.getAyahById(id);
    }
    public LiveData<List<Translation>> getTranslations(int start, int end, String lang){
        return dao.getTranslations(start, end, lang);
    }

    public LiveData<List<Ayah>> getAyahs(int start, int end) {
        return dao.getAyahsRange(start, end);
    }

    public LiveData<List<Ayah>> getAyahsBySurah(int surahNumber) {
        return dao.getAyahsBySurah(surahNumber);
    }

    public List<Ayah> getAyahsByIds(List<Integer> ids) {
        return dao.getAyahsByIds(ids);
    }
}
