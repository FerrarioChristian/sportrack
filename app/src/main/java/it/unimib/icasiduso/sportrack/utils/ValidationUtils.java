package it.unimib.icasiduso.sportrack.utils;

public class ValidationUtils {
    public static final int MIN_CALORIES = 500;
    public static final int MAX_CALORIES = 4000;

    public static boolean isValidCalories(int kcal) {
        return kcal >= MIN_CALORIES && kcal <= MAX_CALORIES;
    }
}