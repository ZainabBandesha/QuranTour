package com.example.qurantour;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.example.qurantour.ui.MyViewPagerAdapter;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TabLayout tabLayout = findViewById(R.id.tabLayout);
        ViewPager2 viewPager = findViewById(R.id.viewPager);

        // Adapter setup
        MyViewPagerAdapter adapter = new MyViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        // Link TabLayout with ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Home");
                    // Using try-catch or safe resource loading to prevent launch crash
                    try {
                        tab.setIcon(R.drawable.baseline_home_24);
                    } catch (Exception e) {
                        tab.setIcon(android.R.drawable.ic_menu_today);
                    }
                    break;
                case 1:
                    tab.setText("Library");
                    try {
                        tab.setIcon(R.drawable.baseline_library_books_24);
                    } catch (Exception e) {
                        tab.setIcon(android.R.drawable.ic_menu_agenda);
                    }
                    break;
                case 2:
                    tab.setText("Settings");
                    try {
                        tab.setIcon(R.drawable.baseline_settings_24);
                    } catch (Exception e) {
                        tab.setIcon(android.R.drawable.ic_menu_preferences);
                    }
                    break;
            }
        }).attach();
    }
}
