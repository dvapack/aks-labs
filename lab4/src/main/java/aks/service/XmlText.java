package aks.service;

final class XmlText {
    static void check(String text) {
        if (!text.codePoints().allMatch(XmlText::isAllowed)) {
            throw new InvalidDataException("Текст содержит символы, недопустимые в XML.");
        }
    }

    // Допустимые символы XML 1.0.
    private static boolean isAllowed(int c) {
        return c == '\t' || c == '\n' || c == '\r'
                || (c >= 0x20 && c <= 0xD7FF)
                || (c >= 0xE000 && c <= 0xFFFD)
                || c >= 0x10000;
    }
}
