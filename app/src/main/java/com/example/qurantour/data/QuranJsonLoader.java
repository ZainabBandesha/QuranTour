package com.example.qurantour.data;

import android.content.Context;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Scanner;

public class QuranJsonLoader {

    public static List<Ayah> load(Context context) {
        try {
            InputStream is = context.getAssets().open("quran.json");
            String json = new Scanner(is).useDelimiter("\\A").next();
            is.close();

            Type listType = new TypeToken<List<Ayah>>(){}.getType();
            return new Gson().fromJson(json, listType);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
