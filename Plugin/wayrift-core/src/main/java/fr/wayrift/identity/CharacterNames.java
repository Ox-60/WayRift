package fr.wayrift.identity;

import java.text.Normalizer;
import java.util.Locale;

public final class CharacterNames {
    private CharacterNames() {}

    public static String validate(String input) {
        String name = Normalizer.normalize(input.strip().replaceAll(" +", " "), Normalizer.Form.NFC);
        if (name.length() < 3 || name.length() > 48 || !name.matches("\\p{L}[\\p{L} '\\-]*\\p{L}")) {
            throw new IllegalArgumentException("Choisis un nom RP de 3 à 48 caractères, avec des lettres, espaces, apostrophes ou tirets.");
        }
        return name;
    }

    public static String part(String input) {
        String normalized = Normalizer.normalize(input.strip().replaceAll(" +", " "), Normalizer.Form.NFC);
        if (normalized.length() > 46 || !normalized.matches("\\p{L}(?:[\\p{L} '\\-]*\\p{L})?")) {
            throw new IllegalArgumentException("Utilise des lettres, des espaces, des apostrophes ou des tirets.");
        }
        return normalized;
    }

    public static String key(String name) {
        return Normalizer.normalize(name.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
    }

    public static boolean tooClose(String first, String second) {
        int[] left = first.codePoints().toArray();
        int[] right = second.codePoints().toArray();
        if (Math.abs(left.length - right.length) > 2) return false;
        int[] previous = new int[right.length + 1];
        int[] current = new int[right.length + 1];
        for (int column = 0; column <= right.length; column++) previous[column] = column;
        for (int row = 1; row <= left.length; row++) {
            current[0] = row;
            for (int column = 1; column <= right.length; column++) {
                int substitution = left[row - 1] == right[column - 1] ? 0 : 1;
                current[column] = Math.min(previous[column] + 1,
                        Math.min(current[column - 1] + 1, previous[column - 1] + substitution));
            }
            int[] swap = previous;
            previous = current;
            current = swap;
        }
        return previous[right.length] <= 2;
    }
}
