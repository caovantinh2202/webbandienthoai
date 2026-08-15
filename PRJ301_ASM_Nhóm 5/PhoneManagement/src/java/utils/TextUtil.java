package utils;

import java.text.Normalizer;
import java.util.Locale;

public final class TextUtil {

    private TextUtil() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static String slugify(String value) {
        String normalized = Normalizer.normalize(trim(value), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        return normalized.isEmpty() ? null : normalized;
    }
}
