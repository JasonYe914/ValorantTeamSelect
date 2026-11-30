package com.example.Valorant_Team_picker.tournament;

public enum SeriesFormat {
    BO3(2),
    BO5(3);

    private final int mapsToWin;

    SeriesFormat(int mapsToWin) {
        this.mapsToWin = mapsToWin;
    }

    public int mapsToWin() {
        return mapsToWin;
    }
}
