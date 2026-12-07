package com.example.qurantour.data;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.List;

public class SurahJsonLoader {

    public static List<Surah> loadSurahs(Context context) {

        try {

            InputStream is = context.getAssets().open("surah_metadata.json");

            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();

            String json = new String(buffer, "UTF-8");

            Gson gson = new Gson();

            Type type = new TypeToken<List<Surah>>() {}.getType();

            return gson.fromJson(json, type);

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
