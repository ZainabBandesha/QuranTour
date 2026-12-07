package com.example.qurantour.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

import com.example.qurantour.R;
import com.example.qurantour.ReminderActivity;
import com.example.qurantour.utils.ProgressManager;

public class SettingsFragment extends Fragment {

    private SwitchCompat switchNotifications;
    private SwitchCompat switchWhiteMode;
    private TextView tvFontSizeValue;
    private TextView tvAppVersion;
    private TextView tvLanguageValue;

    private LinearLayout rowManageReminders;
    private LinearLayout rowFontSize;
    private LinearLayout rowLanguage;
    private LinearLayout rowClearFavorites;
    private LinearLayout rowResetProgress;
    private LinearLayout rowPrivacyPolicy;

    private final String[] fontSizes = {"Small", "Medium", "Large", "Extra Large"};
    private int selectedFontSizeIndex = 1;

    private final String[] languages = {"English", "Urdu"};
    private final String[] languageCodes = {"en", "ur"};
    private int selectedLanguageIndex = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bindViews(view);
        loadSavedPreferences();
        setListeners();
        
        String currentLang = ProgressManager.getLanguage(requireContext());
        selectedLanguageIndex = currentLang.equals("ur") ? 1 : 0;
        tvLanguageValue.setText(languages[selectedLanguageIndex]);
    }

    private void bindViews(View view) {
        switchNotifications  = view.findViewById(R.id.switchNotifications);
        switchWhiteMode      = view.findViewById(R.id.switchWhiteMode);
        tvFontSizeValue      = view.findViewById(R.id.tvFontSizeValue);
        tvLanguageValue      = view.findViewById(R.id.tvLanguageValue);
        tvAppVersion         = view.findViewById(R.id.tvAppVersion);
        rowManageReminders   = view.findViewById(R.id.rowManageReminders);
        rowFontSize          = view.findViewById(R.id.rowFontSize);
        rowLanguage          = view.findViewById(R.id.rowLanguage);
        rowClearFavorites    = view.findViewById(R.id.rowClearFavorites);
        rowResetProgress     = view.findViewById(R.id.rowResetProgress);
        rowPrivacyPolicy     = view.findViewById(R.id.rowPrivacyPolicy);
    }

    private void loadSavedPreferences() {
        if (getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences("quran_prefs", Context.MODE_PRIVATE);
        
        switchNotifications.setChecked(prefs.getBoolean("notifications", true));
        switchWhiteMode.setChecked(prefs.getBoolean("white_mode", true));
        
        selectedFontSizeIndex = prefs.getInt("font_size_index", 1);
        if (tvFontSizeValue != null) tvFontSizeValue.setText(fontSizes[selectedFontSizeIndex]);
        
        if (tvAppVersion != null) tvAppVersion.setText("v1.0.0");
    }

    private void setListeners() {
        switchNotifications.setOnCheckedChangeListener((btn, isChecked) -> {
            savePreference("notifications", isChecked);
            showToast(isChecked ? "Notifications enabled" : "Notifications disabled");
        });

        switchWhiteMode.setOnCheckedChangeListener((btn, isChecked) -> {
            savePreference("white_mode", isChecked);
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                showToast("White mode on");
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                showToast("Dark mode on");
            }
        });

        rowManageReminders.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ReminderActivity.class);
            startActivity(intent);
        });

        rowFontSize.setOnClickListener(v -> showFontSizeDialog());
        if (rowLanguage != null) rowLanguage.setOnClickListener(v -> showLanguageDialog());
        rowClearFavorites.setOnClickListener(v -> showClearFavoritesDialog());
        rowResetProgress.setOnClickListener(v -> showResetProgressDialog());
        rowPrivacyPolicy.setOnClickListener(v -> openPrivacyPolicy());
    }

    private void showLanguageDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Select Translation Language")
                .setSingleChoiceItems(languages, selectedLanguageIndex, (dialog, which) -> {
                    selectedLanguageIndex = which;
                    String langCode = languageCodes[which];
                    ProgressManager.setLanguage(requireContext(), langCode);
                    tvLanguageValue.setText(languages[selectedLanguageIndex]);
                    
                    dialog.dismiss();
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        requireActivity().recreate();
                    }, 200);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showFontSizeDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Reading Font Size")
                .setSingleChoiceItems(fontSizes, selectedFontSizeIndex, (dialog, which) -> {
                    selectedFontSizeIndex = which;
                    savePreference("font_size_index", which);
                    tvFontSizeValue.setText(fontSizes[which]);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void savePreference(String key, Object value) {
        if (getContext() == null) return;
        SharedPreferences.Editor editor = requireContext().getSharedPreferences("quran_prefs", Context.MODE_PRIVATE).edit();
        if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
        else if (value instanceof String) editor.putString(key, (String) value);
        else if (value instanceof Integer) editor.putInt(key, (Integer) value);
        editor.apply();
    }

    private void showClearFavoritesDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear Favorites")
                .setMessage("Are you sure?")
                .setPositiveButton("Clear", (dialog, which) -> showToast("Favorites cleared"))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showResetProgressDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Reset All Progress")
                .setMessage("This will permanently erase all progress. Are you sure?")
                .setPositiveButton("Reset", (dialog, which) -> showToast("All progress has been reset"))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openPrivacyPolicy() {
        String url = "https://example.com/privacy"; 
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            showToast("Unable to open browser");
        }
    }

    private void showToast(String message) {
        if (getContext() != null) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}
