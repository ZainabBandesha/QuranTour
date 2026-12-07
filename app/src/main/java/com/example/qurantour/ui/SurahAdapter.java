package com.example.qurantour.ui;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qurantour.R;
import com.example.qurantour.data.Surah;

import java.util.ArrayList;
import java.util.List;

public class SurahAdapter extends RecyclerView.Adapter<SurahAdapter.SurahViewHolder> implements Filterable {

    private List<Surah> surahList;
    private List<Surah> surahListFull;
    private OnSurahClickListener listener;

    public interface OnSurahClickListener {
        void onSurahClick(Surah surah);
    }

    public SurahAdapter(List<Surah> surahList, OnSurahClickListener listener) {
        this.surahList = surahList;
        this.surahListFull = new ArrayList<>(surahList);
        this.listener = listener;
    }

    @NonNull
    @Override
    public SurahViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_surah, parent, false);
        return new SurahViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SurahViewHolder holder, int position) {
        Surah surah = surahList.get(position);
        
        holder.tvSurahNumber.setText(String.valueOf(surah.getNumber()));
        holder.nameEnglish.setText(surah.getNameEnglish());
        holder.nameArabic.setText(surah.getNameArabic());
        holder.details.setText(surah.getAyahCount() + " Ayahs • " + surah.getType());

        holder.itemView.setOnClickListener(v -> {
            Log.d("SURAH_CLICK", "Clicked Surah: " + surah.getNameEnglish());
            if (listener != null) {
                listener.onSurahClick(surah);
            }
        });
    }

    @Override
    public int getItemCount() {
        return surahList != null ? surahList.size() : 0;
    }

    @Override
    public Filter getFilter() {
        return surahFilter;
    }

    private Filter surahFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Surah> filteredList = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(surahListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();

                for (Surah item : surahListFull) {
                    if (item.getNameEnglish().toLowerCase().contains(filterPattern) ||
                        item.getNameArabic().contains(filterPattern)) {
                        filteredList.add(item);
                    }
                }
            }

            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            surahList.clear();
            surahList.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };

    static class SurahViewHolder extends RecyclerView.ViewHolder {
        TextView tvSurahNumber;
        TextView nameEnglish;
        TextView nameArabic;
        TextView details;

        public SurahViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSurahNumber = itemView.findViewById(R.id.tvSurahNumber);
            nameEnglish = itemView.findViewById(R.id.nameEnglish);
            nameArabic = itemView.findViewById(R.id.nameArabic);
            details = itemView.findViewById(R.id.details);
        }
    }
}
