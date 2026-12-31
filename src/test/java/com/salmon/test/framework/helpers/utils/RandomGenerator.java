package com.salmon.test.framework.helpers.utils;

import com.salmon.test.enums.PermittedCharacters;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class RandomGenerator {
    private static final char[] LETTERS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private static final char[] DIGITS = "0123456789".toCharArray();

    private RandomGenerator() {
    }

    public static String randomInteger(Integer length) {
        return randomFromCharacters(length, DIGITS);
    }

    public static String randomString(Integer length) {
        return randomAlphabetic(length);
    }

    public static String randomAlphanumeric(Integer length) {
        return randomFromCharacters(length, "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray());
    }

    public static String randomAlphabetic(Integer length) {
        return randomFromCharacters(length, LETTERS);
    }

    public static String randomEmailAddress(Integer length) {
        return (randomAlphanumeric(length) + "@example.com").toLowerCase(Locale.ROOT);
    }

    public static String randomGenderShortText() {
        return new String[]{"M", "F", "U"}[ThreadLocalRandom.current().nextInt(3)];
    }

    public static String randomGenderFullText() {
        return new String[]{"Male", "Female", "Unspecified"}[ThreadLocalRandom.current().nextInt(3)];
    }

    public static String randomPlusOrMinus() {
        return ThreadLocalRandom.current().nextBoolean() ? "+" : "-";
    }

    public static LocalDate randomAdultsDOB() {
        return LocalDate.now().minusYears(18 + ThreadLocalRandom.current().nextInt(33));
    }

    public static String formatDate(LocalDate date, String dateformat) {
        return date.format(DateTimeFormatter.ofPattern(dateformat, Locale.ROOT));
    }

    public static DateTimeFormatter dateFormatterWithLocale(Locale locale) {
        return DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale);
    }

    public static String dateWithNoLeadingZero(String dateWithLeadingZero) {
        return dateWithLeadingZero.replaceFirst("^0+(?!$)", "");
    }

    public static String randomFutureFormattedDate(String dateformat) {
        LocalDate date = LocalDate.now().plusYears(1 + ThreadLocalRandom.current().nextInt(9));
        return formatDate(date, dateformat);
    }

    public static String randomAsciiCharacters(Integer characterAmount) {
        requireLength(characterAmount);
        StringBuilder value = new StringBuilder(characterAmount);
        for (int i = 0; i < characterAmount; i++) {
            value.append((char) ThreadLocalRandom.current().nextInt(32, 127));
        }
        return value.toString();
    }

    public static String random(Integer length, PermittedCharacters permittedCharacters) {
        if (permittedCharacters == null) {
            throw new IllegalArgumentException("Permitted character set must not be null.");
        }
        switch (permittedCharacters) {
            case ALPHABETS:
                return randomAlphabetic(length);
            case NUMERIC:
                return randomInteger(length);
            case ALPHANUMERIC:
                return randomAlphanumeric(length);
            case ANY_CHARACTERS:
                return randomAsciiCharacters(length);
            case ANY_CHARACTERS_SUPPORTS_MULTILINGUAL:
                return randomUnicodeCharacters(length);
            default:
                throw new IllegalArgumentException("Unsupported character set: " + permittedCharacters);
        }
    }

    private static String randomFromCharacters(Integer length, char[] characters) {
        requireLength(length);
        StringBuilder value = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            value.append(characters[ThreadLocalRandom.current().nextInt(characters.length)]);
        }
        return value.toString();
    }

    private static String randomUnicodeCharacters(Integer length) {
        requireLength(length);
        StringBuilder value = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int codePoint;
            do {
                codePoint = ThreadLocalRandom.current().nextInt(0x20, Character.MAX_CODE_POINT + 1);
            } while (!Character.isDefined(codePoint)
                    || (codePoint >= Character.MIN_SURROGATE && codePoint <= Character.MAX_SURROGATE));
            value.appendCodePoint(codePoint);
        }
        return value.toString();
    }

    private static void requireLength(Integer length) {
        if (length == null || length < 0) {
            throw new IllegalArgumentException("Random string length must be zero or greater.");
        }
    }
}
