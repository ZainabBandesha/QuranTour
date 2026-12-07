package com.example.qurantour.data;

public class Surah {

    private int id;
    private String name;
    private String nameArabic;
    private int totalAyah;
    private String revelationType;

    public int getNumber() {
        return id;
    }

    public String getNameEnglish() {
        return name;
    }

    public String getNameArabic() {
        return nameArabic;
    }

    public int getAyahCount() {
        return totalAyah;
    }

    public String getType() {
        return revelationType;
    }
}
