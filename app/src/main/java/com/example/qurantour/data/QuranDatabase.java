package com.example.qurantour.data;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Ayah.class, Translation.class}, version = 2)
public abstract class QuranDatabase extends RoomDatabase {

    private static QuranDatabase instance;

    public abstract AyahDao ayahDao();

    public static synchronized QuranDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    QuranDatabase.class,
                    "quran_db"
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }
}
