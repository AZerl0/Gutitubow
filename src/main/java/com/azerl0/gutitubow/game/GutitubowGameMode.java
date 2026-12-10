package com.azerl0.gutitubow.game;

public enum GutitubowGameMode {
    SOLO,
    DUO,
    TRIO;

    public boolean isTeamMode() {
        return this == DUO || this == TRIO;
    }
}
