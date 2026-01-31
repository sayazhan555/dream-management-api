package com.dreamapi.utils;

import com.dreamapi.models.DreamBase;
import com.dreamapi.models.DreamCharacter;

import java.util.Comparator;
import java.util.List;

public class SortingUtils {

    private SortingUtils() {}

    // Lambdas (Comparator) — сортировка снов

    public static void sortDreamsByDateAsc(List<DreamBase> dreams) {
        dreams.sort(Comparator.comparing(DreamBase::getDreamDate));
    }

    public static void sortDreamsByMoodDesc(List<DreamBase> dreams) {
        dreams.sort((a, b) -> Integer.compare(b.getMoodScore(), a.getMoodScore()));
    }

    public static void sortDreamsByIntensityDesc(List<DreamBase> dreams) {
        dreams.sort((a, b) -> Double.compare(b.calculateIntensity(), a.calculateIntensity()));
    }

    // Lambdas — сортировка персонажей

    public static void sortCharactersByNameAsc(List<DreamCharacter> characters) {
        characters.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
    }

    public static void sortCharactersByAppearancesDesc(List<DreamCharacter> characters) {
        characters.sort((a, b) -> Integer.compare(b.getAppearanceCount(), a.getAppearanceCount()));
    }
}
