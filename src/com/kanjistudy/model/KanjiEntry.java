package com.kanjistudy.model;

import java.util.UUID;

public class KanjiEntry {

    public static final int LEVEL_UNRATED = -1;
    public static final int LEVEL_WRONG = 0;
    public static final int LEVEL_HARD = 1;
    public static final int LEVEL_GOOD = 2;
    public static final int LEVEL_EASY = 3;

    private String id;
    private String character;
    private String meaning;
    private String imagePath; // relative to data dir, nullable
    private String createdAt;
    private int level;
    private int reviewCount;

    public KanjiEntry(String character, String meaning, String imagePath, String createdAt) {
        this.id = UUID.randomUUID().toString();
        this.character = character;
        this.meaning = meaning;
        this.imagePath = imagePath;
        this.createdAt = createdAt;
        this.level = LEVEL_UNRATED;
        this.reviewCount = 0;
    }

    public KanjiEntry(String id, String character, String meaning, String imagePath,
                       String createdAt, int level, int reviewCount) {
        this.id = id;
        this.character = character;
        this.meaning = meaning;
        this.imagePath = imagePath;
        this.createdAt = createdAt;
        this.level = level;
        this.reviewCount = reviewCount;
    }

    public String getId() {
        return id;
    }

    public String getCharacter() {
        return character;
    }

    public void setCharacter(String character) {
        this.character = character;
    }

    public String getMeaning() {
        return meaning;
    }

    public void setMeaning(String meaning) {
        this.meaning = meaning;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public static String levelLabel(int level) {
        switch (level) {
            case LEVEL_WRONG:
                return "틀림";
            case LEVEL_HARD:
                return "어려움";
            case LEVEL_GOOD:
                return "보통";
            case LEVEL_EASY:
                return "쉬움";
            default:
                return "미평가";
        }
    }

    @Override
    public String toString() {
        return character + " (" + meaning + ")";
    }
}
