package com.example.qurantour.data;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Scanner;

public class TranslationLoader {

    public static List<Translation> load(Context context, String fileName) {
        try {
            InputStream is = context.getAssets().open(fileName);
            String json = new Scanner(is).useDelimiter("\\A").next();
            Type listType = new TypeToken<List<Translation>>(){}.getType();

            return new Gson().fromJson(json, listType);
        } catch (Exception e) {
            Log.e("TEST", "Error loading translations from " + fileName, e);
            return null;
        }
    }
}
