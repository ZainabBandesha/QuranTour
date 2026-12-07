package com.example.qurantour.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.AssetFileDescriptor;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.qurantour.R;
import com.example.qurantour.data.Ayah;
import com.example.qurantour.data.TranslationManager;
import com.example.qurantour.utils.ProgressManager;
import com.example.qurantour.viewmodel.QuranViewModel;

import java.util.List;

public class HomeFragment extends Fragment {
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

    private List<Ayah> displayedAyahs;
    private MediaPlayer mediaPlayer;
    private int currentAyahIndex = 0;
    private int pausePosition = 0;
    private boolean isPlayingBismillah = false;
    private TextView tvStreak;
    private ImageButton btnPlayAudio;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvSurahName = view.findViewById(R.id.tvSurahName);
        TextView tvAyahInfo = view.findViewById(R.id.tvAyahInfo);
        LinearLayout containerAyahs = view.findViewById(R.id.containerAyahs);
        CardView cardFavourites = view.findViewById(R.id.cardFavourites);
        CardView cardPreviousStreaks = view.findViewById(R.id.cardPreviousStreaks);
        btnPlayAudio = view.findViewById(R.id.btnPlayAudio);
        tvStreak = view.findViewById(R.id.streak);

        String lang = ProgressManager.getLanguage(requireContext());
        String file = lang.equals("ur") ? "quran_ur.json" : "quran_en.json";
        TranslationManager.load(requireContext(), file);

        QuranViewModel vm = new ViewModelProvider(this).get(QuranViewModel.class);
        int startAyah = ProgressManager.getTodayAyah(requireContext());
        int endAyah = startAyah + 1;

        vm.getAyahs(startAyah, endAyah).observe(getViewLifecycleOwner(), ayahs -> {
            if (ayahs != null && !ayahs.isEmpty()) {
                displayedAyahs = ayahs;

                Ayah firstAyah = ayahs.get(0);
                Ayah lastAyah = ayahs.get(ayahs.size() - 1);

                if (firstAyah.surahNumber > 0 && firstAyah.surahNumber <= surahNames.length) {
                    if (ayahs.size() == 1) {
                        tvSurahName.setText("Surah " + surahNames[firstAyah.surahNumber - 1]);
                        tvAyahInfo.setText("Ayah " + firstAyah.ayahNumber);
                        tvAyahInfo.setVisibility(View.VISIBLE);
                    } else {
                        if (firstAyah.surahNumber == lastAyah.surahNumber) {
                            tvSurahName.setText("Surah " + surahNames[firstAyah.surahNumber - 1]);
                            tvAyahInfo.setText("Ayah " + firstAyah.ayahNumber + " - " + lastAyah.ayahNumber);
                            tvAyahInfo.setVisibility(View.VISIBLE);
                        } else {
                            // Cross-surah (e.g. Surah Al-Fatiha Ayah 7, Surah Al-Baqarah Ayah 1)
                            tvSurahName.setText("Surah " + surahNames[firstAyah.surahNumber - 1] + " Ayah " + firstAyah.ayahNumber + 
                                               ", Surah " + surahNames[lastAyah.surahNumber - 1] + " Ayah " + lastAyah.ayahNumber);
                            tvAyahInfo.setVisibility(View.GONE);
                        }
                    }
                }

                containerAyahs.removeAllViews();
                LayoutInflater inflater1 = LayoutInflater.from(getContext());
                for (int i = 0; i < ayahs.size(); i++) {
                    Ayah a = ayahs.get(i);
                    View itemView = inflater1.inflate(R.layout.item_home_ayah, containerAyahs, false);

                    TextView tvItemAyahNumber = itemView.findViewById(R.id.tvItemAyahNumber);
                    TextView tvItemAyahText = itemView.findViewById(R.id.tvItemAyahText);
                    TextView tvItemAyahTranslation = itemView.findViewById(R.id.tvItemAyahTranslation);
                    ImageButton btnItemFavorite = itemView.findViewById(R.id.btnItemFavorite);

                    String sName = (a.surahNumber > 0 && a.surahNumber <= surahNames.length) ? surahNames[a.surahNumber - 1] : "";
                    tvItemAyahNumber.setText("Surah " + sName + " • Ayah " + a.ayahNumber);
                    tvItemAyahText.setText(a.text);
                    tvItemAyahTranslation.setText(TranslationManager.getTranslation(a.id));

                    updateHeartIcon(btnItemFavorite, a.id);

                    btnItemFavorite.setOnClickListener(v -> {
                        ProgressManager.toggleFavorite(requireContext(), a.id);
                        updateHeartIcon(btnItemFavorite, a.id);
                    });

                    containerAyahs.addView(itemView);
                }
            }
        });

        cardFavourites.setOnClickListener(v -> startActivity(new Intent(requireContext(), FavoritesActivity.class)));
        cardPreviousStreaks.setOnClickListener(v -> startActivity(new Intent(requireContext(), PreviousStreaksActivity.class)));

        updateStreakUI();
        checkAndShowStreakDialog();

        btnPlayAudio.setOnClickListener(v -> {
            if (displayedAyahs == null || displayedAyahs.isEmpty()) return;

            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                mediaPlayer.pause();
                pausePosition = mediaPlayer.getCurrentPosition();
                btnPlayAudio.setImageResource(R.drawable.ic_play);
            } else if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                mediaPlayer.seekTo(pausePosition);
                mediaPlayer.start();
                btnPlayAudio.setImageResource(R.drawable.ic_pause);
            } else {
                currentAyahIndex = 0;
                pausePosition = 0;
                isPlayingBismillah = false;
                playSequentialAudio();
            }
        });
    }

    private void updateHeartIcon(ImageButton btn, int ayahId) {
        boolean isFav = ProgressManager.isFavorite(requireContext(), ayahId);
        btn.setImageResource(R.drawable.ic_heart);
        if (isFav) {
            btn.setColorFilter(Color.parseColor("#E91E63")); // Pink/Red
        } else {
            btn.setColorFilter(Color.parseColor("#FFFFFF")); // White
        }
    }

    private void updateStreakUI() {
        int streak = ProgressManager.getStreak(requireContext());
        if (tvStreak != null) {
            tvStreak.setText(String.valueOf(streak));
        }
    }

    private void checkAndShowStreakDialog() {
        if (ProgressManager.isStreakBroken(requireContext())) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Streak Broken!")
                    .setMessage("You missed a day. Do you want to continue your streak or start from 0?")
                    .setPositiveButton("Continue", (dialog, which) -> updateStreakUI())
                    .setNegativeButton("Restart from 0", (dialog, which) -> {
                        ProgressManager.setStreak(requireContext(), 1);
                        updateStreakUI();
                    })
                    .setCancelable(false)
                    .show();
        }
    }

    private void playSequentialAudio() {
        if (displayedAyahs == null || currentAyahIndex >= displayedAyahs.size()) {
            mediaPlayer = null;
            isPlayingBismillah = false;
            if (btnPlayAudio != null) {
                btnPlayAudio.setImageResource(R.drawable.ic_play);
            }
            return;
        }

        try {
            Ayah ayah = displayedAyahs.get(currentAyahIndex);
            String fileName;

            // If entering a new Surah (ayahNumber == 1, not Surah 1 and not Surah 9), play Bismillah first (001001.mp3)
            if (!isPlayingBismillah && ayah.ayahNumber == 1 && ayah.surahNumber != 1 && ayah.surahNumber != 9) {
                isPlayingBismillah = true;
                fileName = "001001.mp3";
            } else {
                isPlayingBismillah = false;
                fileName = String.format("%03d%03d.mp3", ayah.surahNumber, ayah.ayahNumber);
            }

            AssetFileDescriptor afd = requireContext().getAssets().openFd("QuranAudio/" + fileName);

            if (mediaPlayer != null) {
                mediaPlayer.release();
            }

            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
            
            mediaPlayer.setOnCompletionListener(mp -> {
                if (isPlayingBismillah) {
                    // Bismillah completed, now play the actual ayah without advancing currentAyahIndex
                    playSequentialAudio();
                } else {
                    currentAyahIndex++;
                    pausePosition = 0;
                    playSequentialAudio();
                }
            });

            mediaPlayer.setOnPreparedListener(mp -> {
                if (!isPlayingBismillah) {
                    mp.seekTo(pausePosition);
                }
                mp.start();
                if (btnPlayAudio != null) {
                    btnPlayAudio.setImageResource(R.drawable.ic_pause);
                }
            });
            mediaPlayer.prepareAsync();

        } catch (Exception e) {
            Log.e("AudioError", "Could not find or play file");
            if (isPlayingBismillah) {
                isPlayingBismillah = false;
            } else {
                currentAyahIndex++;
            }
            pausePosition = 0;
            playSequentialAudio();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
