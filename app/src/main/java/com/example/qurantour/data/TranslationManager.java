package com.example.qurantour.data;

import android.content.Context;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TranslationManager {

    private static Map<Integer, String> translationsMap = new HashMap<>();

    public static List<Translation> load(Context context, String fileName) {

        translationsMap.clear();

        List<Translation> list =
                TranslationLoader.load(context, fileName);

        if (list == null) return list;

        for (Translation t : list) {
            translationsMap.put(t.id, t.text);
        }
        return list;
    }

    public static String getTranslation(int ayahId) {

        if (translationsMap.containsKey(ayahId)) {
            return translationsMap.get(ayahId);
        }

        return "Translation not available";
    }
}