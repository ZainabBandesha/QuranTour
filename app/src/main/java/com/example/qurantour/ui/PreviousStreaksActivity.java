package com.example.qurantour.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qurantour.R;
import com.example.qurantour.utils.ProgressManager;

import java.util.List;

public class PreviousStreaksActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_previous_streaks);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewPreviousStreaks);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<String> records = ProgressManager.getPreviousStreaks(this);
        PreviousStreaksAdapter adapter = new PreviousStreaksAdapter(records);
        recyclerView.setAdapter(adapter);
    }

    private static class PreviousStreaksAdapter extends RecyclerView.Adapter<PreviousStreaksAdapter.ViewHolder> {
        private final List<String> records;

        public PreviousStreaksAdapter(List<String> records) {
            this.records = records;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_previous_streak, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String record = records.get(position);
            // Format: "startDate|endDate|count"
            String[] parts = record.split("\\|");
            if (parts.length >= 3) {
                String startDate = parts[0];
                String endDate = parts[1];
                String count = parts[2];

                holder.tvStreakCount.setText(count + " Days Streak");
                holder.tvStreakDates.setText("From " + formatDate(startDate) + " to " + formatDate(endDate));
            } else {
                holder.tvStreakCount.setText("Streak Record");
                holder.tvStreakDates.setText(record);
            }
        }

        @Override
        public int getItemCount() {
            return records.size();
        }

        private String formatDate(String dateStr) {
            if (dateStr == null || dateStr.length() != 8) return dateStr;
            try {
                String year = dateStr.substring(0, 4);
                String month = dateStr.substring(4, 6);
                String day = dateStr.substring(6, 8);
                String[] months = {"", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                int mIdx = Integer.parseInt(month);
                String mName = (mIdx >= 1 && mIdx <= 12) ? months[mIdx] : month;
                return day + " " + mName + " " + year;
            } catch (Exception e) {
                return dateStr;
            }
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvStreakCount;
            TextView tvStreakDates;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvStreakCount = itemView.findViewById(R.id.tvStreakCount);
                tvStreakDates = itemView.findViewById(R.id.tvStreakDates);
            }
        }
    }
}
