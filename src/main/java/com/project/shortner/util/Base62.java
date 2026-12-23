package com.project.shortner.util;

public final class Base62 {

    private static final String ALPHABET =
            "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final int BASE = ALPHABET.length(); // 62

    // 62^6, so every code made from an id has 7 characters
    private static final long CODE_OFFSET = 56_800_235_584L;

    private Base62() {}

    /** Plain Base-62 conversion of any non-negative number. */
    public static String encode(long number) {
        if (number < 0) {
            throw new IllegalArgumentException("number must be non-negative");
        }
        if (number == 0) {
            return String.valueOf(ALPHABET.charAt(0));
        }
        StringBuilder sb = new StringBuilder();
        while (number > 0) {
            sb.append(ALPHABET.charAt((int) (number % BASE)));
            number /= BASE;
        }
        return sb.reverse().toString();
    }

    /** Converts a database id into a 7-character short code. */
    public static String encodeId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("id must be non-negative");
        }
        return encode(id + CODE_OFFSET);
    }
}