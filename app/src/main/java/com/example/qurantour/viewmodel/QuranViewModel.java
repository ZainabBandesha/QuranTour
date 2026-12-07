package com.example.qurantour.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.qurantour.data.Ayah;
import com.example.qurantour.data.QuranRepository;
import com.example.qurantour.data.Translation;

import java.util.List;

public class QuranViewModel extends AndroidViewModel {

    private final QuranRepository repo;

    public QuranViewModel(@NonNull Application application) {
        super(application);
        repo = new QuranRepository(application);
        repo.insertIfEmpty(application);
    }

    public LiveData<Ayah> getAyah(int id) {
        return repo.getAyah(id);
    }
    public LiveData<List<Ayah>> getAyahs(int start, int end) {
        return repo.getAyahs(start, end);
    }
    public LiveData<List<Ayah>> getAyahsBySurah(int surahNumber) {
        return repo.getAyahsBySurah(surahNumber);
    }
    public LiveData<List<Translation>> getTranslations(int start, int end, String lang){
        return repo.getTranslations(start, end, lang);
    }

    public List<Ayah> getAyahsByIds(List<Integer> ids) {
        return repo.getAyahsByIds(ids);
    }
}
