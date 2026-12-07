package com.example.qurantour.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.qurantour.ui.AyahAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qurantour.R;
import com.example.qurantour.viewmodel.QuranViewModel;

public class SurahDetailFragment extends Fragment {

    private static final String ARG_SURAH_NUMBER = "surah_number";
    private int surahNumber;
    private RecyclerView recyclerView;
    private QuranViewModel viewModel;

    public SurahDetailFragment() {
        // Required empty public constructor
    }

    public static SurahDetailFragment newInstance(int surahNumber) {
        SurahDetailFragment fragment = new SurahDetailFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_SURAH_NUMBER, surahNumber);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            surahNumber = getArguments().getInt(ARG_SURAH_NUMBER);
            android.util.Log.d("SURAH_DETAIL", "Received Surah: " + surahNumber);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_surah_detail, container, false);
        
        recyclerView = view.findViewById(R.id.ayahRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        viewModel = new ViewModelProvider(requireActivity()).get(QuranViewModel.class);
        
        viewModel.getAyahsBySurah(surahNumber).observe(getViewLifecycleOwner(), ayahs -> {
            if (ayahs != null) {
                android.util.Log.e("SURAH_DETAIL", "Ayah list empty");
                AyahAdapter adapter = new AyahAdapter(ayahs);
                recyclerView.setAdapter(adapter);
            }
            Log.d("SURAH_NUMBER", "Surah number: " + surahNumber);
        });

        return view;
    }
}
