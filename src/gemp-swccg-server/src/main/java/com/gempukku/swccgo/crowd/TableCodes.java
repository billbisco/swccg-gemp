package com.gempukku.swccgo.crowd;

import java.util.Random;
import java.util.function.Predicate;

/** The codes in the links to tables for up to eight: six letters and digits that nobody mixes up. */
public final class TableCodes {
    private static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private TableCodes() {
    }

    /** @param taken whether there is a table with this code */
    public static String next(Random random, Predicate<String> taken) {
        String code;
        do {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 6; i++)
                sb.append(LETTERS.charAt(random.nextInt(LETTERS.length())));
            code = sb.toString();
        } while (taken.test(code));
        return code;
    }
}
