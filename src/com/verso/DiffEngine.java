
package com.verso;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class DiffEngine {

    public enum Type {
        UNCHANGED,
        ADDED,
        REMOVED
    }

    public record Difference(String text, Type type) {}

    // Compare text line by line
    public static List<Difference> compare(String original, String modified) {

        String[] before = original.isEmpty()
                ? new String[0] : original.split("\n", -1);

        String[] after = modified.isEmpty()
                ? new String[0] : modified.split("\n", -1);

        return compareSequences(before, after);
    }

    // Compare individual words and punctuation
    public static List<Difference> compareWords(String original, String modified) {
        return compareSequences(tokenise(original), tokenise(modified));
    }

    private static String[] tokenise(String text) {

        Pattern pattern = Pattern.compile(
                "\\w+|\\s+|[^\\w\\s]",
                Pattern.UNICODE_CHARACTER_CLASS
        );

        return pattern.matcher(text)
                .results()
                .map(match -> match.group())
                .toArray(String[]::new);
    }

    // Shared LCS comparison algorithm
    private static List<Difference> compareSequences(
            String[] before, String[] after) {

        int m = before.length;
        int n = after.length;

        int[][] lcs = new int[m + 1][n + 1];

        for (int i = m - 1; i >= 0; i--) {
            for (int j = n - 1; j >= 0; j--) {

                if (before[i].equals(after[j])) {
                    lcs[i][j] = 1 + lcs[i + 1][j + 1];
                } else {
                    lcs[i][j] = Math.max(
                            lcs[i + 1][j], lcs[i][j + 1]
                    );
                }
            }
        }

        List<Difference> differences = new ArrayList<>();

        int i = 0;
        int j = 0;

        while (i < m && j < n) {

            if (before[i].equals(after[j])) {
                differences.add(new Difference(before[i], Type.UNCHANGED));
                i++;
                j++;
            } else if (lcs[i + 1][j] >= lcs[i][j + 1]) {
                differences.add(new Difference(before[i], Type.REMOVED));
                i++;
            } else {
                differences.add(new Difference(after[j], Type.ADDED));
                j++;
            }
        }

        while (i < m) {
            differences.add(new Difference(before[i++], Type.REMOVED));
        }

        while (j < n) {
            differences.add(new Difference(after[j++], Type.ADDED));
        }

        return differences;
    }
}
