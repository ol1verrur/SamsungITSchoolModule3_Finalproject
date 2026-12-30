package ru.samsung.gamestudio;

public enum Difficulty {
    EASY,
    HARD;

    public String label() {
        return this == EASY ? "EASY" : "HARD";
    }

    public Difficulty toggled() {
        return this == EASY ? HARD : EASY;
    }
}
