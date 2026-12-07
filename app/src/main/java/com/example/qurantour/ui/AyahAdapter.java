package com.example.qurantour.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qurantour.R;
import com.example.qurantour.data.Ayah;

import java.util.List;

public class AyahAdapter extends RecyclerView.Adapter<AyahAdapter.AyahViewHolder> {

    private List<Ayah> ayahList;

    public AyahAdapter(List<Ayah> ayahList) {
        this.ayahList = ayahList;
    }

    @NonNull
    @Override
    public AyahViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ayah, parent, false);
        return new AyahViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AyahViewHolder holder, int position) {
        Ayah ayah = ayahList.get(position);

        // Fields are public in Ayah.java, so access them directly
        holder.ayahText.setText(ayah.text);
        holder.ayahNumber.setText(String.valueOf(ayah.ayahNumber));
    }

    @Override
    public int getItemCount() {
        return ayahList != null ? ayahList.size() : 0;
    }

    static class AyahViewHolder extends RecyclerView.ViewHolder {
        TextView ayahText;
        TextView ayahNumber;

        public AyahViewHolder(@NonNull View itemView) {
            super(itemView);
            ayahText = itemView.findViewById(R.id.ayahText);
            ayahNumber = itemView.findViewById(R.id.ayahNumber);
        }
    }
}
