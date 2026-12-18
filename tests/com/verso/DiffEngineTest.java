
package com.verso;

import java.util.List;
import com.verso.DiffEngine.Difference;
import com.verso.DiffEngine.Type;

public class DiffEngineTest {

    public static void main(String[] args) {

        testIdenticalText();
        testEmptyText();
        testAddedLine();
        testRemovedLine();
        testModifiedLine();
        testRepeatedLines();
        testEmptyOriginal();
        testEmptyModified();
        testWordChanges();
        testPunctuation();
        testWhitespace();
        testUnicode();

        System.out.println("\nAll 12 tests passed!");
    }

    private static void testIdenticalText() {

        var result = DiffEngine.compare("Hello", "Hello");

        check("Identical text", result,
                new Difference("Hello", Type.UNCHANGED));
    }

    private static void testEmptyText() {

        var result = DiffEngine.compare("", "");

        check("Empty text", result);
    }

    private static void testAddedLine() {

        var result = DiffEngine.compare(
                "Hello\nGoodbye",
                "Hello\nVerso\nGoodbye"
        );

        check("Added line", result,
                new Difference("Hello", Type.UNCHANGED),
                new Difference("Verso", Type.ADDED),
                new Difference("Goodbye", Type.UNCHANGED));
    }

    private static void testRemovedLine() {

        var result = DiffEngine.compare(
                "Hello\nVerso\nGoodbye",
                "Hello\nGoodbye"
        );

        check("Removed line", result,
                new Difference("Hello", Type.UNCHANGED),
                new Difference("Verso", Type.REMOVED),
                new Difference("Goodbye", Type.UNCHANGED));
    }

    private static void testModifiedLine() {

        var result = DiffEngine.compare(
                "Hello world",
                "Hello Verso"
        );

        check("Modified line", result,
                new Difference("Hello world", Type.REMOVED),
                new Difference("Hello Verso", Type.ADDED));
    }

    private static void testRepeatedLines() {

        var result = DiffEngine.compare(
                "Hello\nHello\nGoodbye",
                "Hello\nGoodbye"
        );

        check("Repeated lines", result,
                new Difference("Hello", Type.UNCHANGED),
                new Difference("Hello", Type.REMOVED),
                new Difference("Goodbye", Type.UNCHANGED));
    }

    private static void testEmptyOriginal() {

        var result = DiffEngine.compare("", "Hello");

        check("Empty original", result,
                new Difference("Hello", Type.ADDED));
    }

    private static void testEmptyModified() {

        var result = DiffEngine.compare("Hello", "");

        check("Empty modified", result,
                new Difference("Hello", Type.REMOVED));
    }

    private static void testWordChanges() {

        var result = DiffEngine.compareWords(
                "Hello world",
                "Hello Verso"
        );

        check("Word changes", result,
                new Difference("Hello", Type.UNCHANGED),
                new Difference(" ", Type.UNCHANGED),
                new Difference("world", Type.REMOVED),
                new Difference("Verso", Type.ADDED));
    }

    private static void testPunctuation() {

        var result = DiffEngine.compareWords(
                "Hello!",
                "Hello?"
        );

        check("Punctuation changes", result,
                new Difference("Hello", Type.UNCHANGED),
                new Difference("!", Type.REMOVED),
                new Difference("?", Type.ADDED));
    }

    private static void testWhitespace() {

        var result = DiffEngine.compareWords(
                "Hello world",
                "Hello  world"
        );

        check("Whitespace changes", result,
                new Difference("Hello", Type.UNCHANGED),
                new Difference(" ", Type.REMOVED),
                new Difference("  ", Type.ADDED),
                new Difference("world", Type.UNCHANGED));
    }

    private static void testUnicode() {

        var result = DiffEngine.compare(
                "Hello",
                "こんにちは"
        );

        check("Unicode text", result,
                new Difference("Hello", Type.REMOVED),
                new Difference("こんにちは", Type.ADDED));
    }

    // Checks whether the result matches what we expected
    private static void check(String name,
                              List<Difference> actual,
                              Difference... expected) {

        if (!actual.equals(List.of(expected))) {

            throw new AssertionError(
                    name + " failed."
                            + "\nExpected: " + List.of(expected)
                            + "\nActual: " + actual
            );
        }

        System.out.println("[PASS] " + name);
    }
}
