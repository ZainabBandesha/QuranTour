package com.example.qurantour.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qurantour.R;
import com.example.qurantour.data.Ayah;
import com.example.qurantour.data.QuranRepository;
import com.example.qurantour.data.TranslationManager;
import com.example.qurantour.utils.ProgressManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FavoritesActivity extends AppCompatActivity {

    private final String[] surahNames = {
            "Al-Fatihah","Al-Baqarah","Aal-E-Imran","An-Nisa","Al-Ma'idah","Al-An'am","Al-A'raf","Al-Anfal",
            "At-Tawbah","Yunus","Hud","Yusuf","Ar-Ra'd","Ibrahim","Al-Hijr","An-Nahl","Al-Isra","Al-Kahf",
            "Maryam","Ta-Ha","Al-Anbiya","Al-Hajj","Al-Mu'minun","An-Nur","Al-Furqan","Ash-Shu'ara","An-Naml",
            "Al-Qasas","Al-Ankabut","Ar-Rum","Luqman","As-Sajdah","Al-Ahzab","Saba","Fatir","Ya-Sin","As-Saffat",
            "Sad","Az-Zumar","Ghafir","Fussilat","Ash-Shura","Az-Zukhruf","Ad-Dukhan","Al-Jathiyah","Al-Ahqaf",
            "Muhammad","Al-Fath","Al-Hujurat","Qaf","Adh-Dhariyat","At-Tur","An-Najm","Al-Qamar","Ar-Rahman",
            "Al-Waqi'ah","Al-Hadid","Al-Mujadila","Al-Hashr","Al-Mumtahanah","As-Saff","Al-Jumu'ah","Al-Munafiqun",
            "At-Taghabun","At-Talaq","At-Tahrim","Al-Mulk","Al-Qalam","Al-Haqqah","Al-Ma'arij","Nuh","Al-Jinn",
            "Al-Muzzammil","Al-Muddaththir","Al-Qiyamah","Al-Insan","Al-Mursalat","An-Naba","An-Nazi'at","Abasa",
            "At-Takwir","Al-Infitar","Al-Mutaffifin","Al-Inshiqaq","Al-Buruj","At-Tariq","Al-A'la","Al-Ghashiyah",
            "Al-Fajr","Al-Balad","Ash-Shams","Al-Layl","Ad-Duha","Ash-Sharh","At-Tin","Al-Alaq","Al-Qadr",
            "Al-Bayyinah","Az-Zalzalah","Al-Adiyat","Al-Qari'ah","At-Takathur","Al-Asr","Al-Humazah","Al-Fil",
            "Quraysh","Al-Ma'un","Al-Kawthar","Al-Kafirun","An-Nasr","Al-Masad","Al-Ikhlas","Al-Falaq","An-Nas"
    };

    private RecyclerView recyclerView;
    private List<Ayah> favoriteAyahs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        recyclerView = findViewById(R.id.recyclerViewFavorites);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        String lang = ProgressManager.getLanguage(this);
        String file = lang.equals("ur") ? "quran_ur.json" : "quran_en.json";
        TranslationManager.load(this, file);

        loadFavorites();
    }

    private void loadFavorites() {
        Set<String> favIdsStr = ProgressManager.getFavoriteIds(this);
        if (favIdsStr.isEmpty()) {
            favoriteAyahs.clear();
            FavoritesAdapter adapter = new FavoritesAdapter();
            recyclerView.setAdapter(adapter);
            return;
        }

        List<Integer> ids = new ArrayList<>();
        for (String idStr : favIdsStr) {
            try {
                ids.add(Integer.parseInt(idStr));
            } catch (Exception ignored) {}
        }

        new Thread(() -> {
            QuranRepository repo = new QuranRepository(this);
            List<Ayah> ayahs = repo.getAyahsByIds(ids);
            runOnUiThread(() -> {
                favoriteAyahs = ayahs != null ? ayahs : new ArrayList<>();
                FavoritesAdapter adapter = new FavoritesAdapter();
                recyclerView.setAdapter(adapter);
            });
        }).start();
    }

    private class FavoritesAdapter extends RecyclerView.Adapter<FavoritesAdapter.FavoriteViewHolder> {

        @NonNull
        @Override
        public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_ayah, parent, false);
            return new FavoriteViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
            Ayah a = favoriteAyahs.get(position);

            String sName = (a.surahNumber > 0 && a.surahNumber <= surahNames.length) ? surahNames[a.surahNumber - 1] : "";
            holder.tvItemAyahNumber.setText("Surah " + sName + " • Ayah " + a.ayahNumber);
            holder.tvItemAyahText.setText(a.text);
            holder.tvItemAyahTranslation.setText(TranslationManager.getTranslation(a.id));

            holder.btnItemFavorite.setImageResource(R.drawable.ic_heart);
            holder.btnItemFavorite.setColorFilter(Color.parseColor("#E91E63"));

            holder.btnItemFavorite.setOnClickListener(v -> {
                ProgressManager.toggleFavorite(FavoritesActivity.this, a.id);
                int adapterPos = holder.getAbsoluteAdapterPosition();
                if (adapterPos != RecyclerView.NO_POSITION && adapterPos < favoriteAyahs.size()) {
                    favoriteAyahs.remove(adapterPos);
                    notifyItemRemoved(adapterPos);
                    notifyItemRangeChanged(adapterPos, favoriteAyahs.size());
                }
            });
        }

        @Override
        public int getItemCount() {
            return favoriteAyahs.size();
        }

        class FavoriteViewHolder extends RecyclerView.ViewHolder {
            TextView tvItemAyahNumber;
            TextView tvItemAyahText;
            TextView tvItemAyahTranslation;
            ImageButton btnItemFavorite;

            public FavoriteViewHolder(@NonNull View itemView) {
                super(itemView);
                tvItemAyahNumber = itemView.findViewById(R.id.tvItemAyahNumber);
                tvItemAyahText = itemView.findViewById(R.id.tvItemAyahText);
                tvItemAyahTranslation = itemView.findViewById(R.id.tvItemAyahTranslation);
                btnItemFavorite = itemView.findViewById(R.id.btnItemFavorite);
            }
        }
    }
}
