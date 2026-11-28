package edu.byu.cs.sonar;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {
    @TempDir
    Path directory;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final ByteArrayOutputStream error = new ByteArrayOutputStream();
    private PrintStream originalOutput;
    private PrintStream originalError;

    @BeforeEach
    void captureConsole() {
        originalOutput = System.out;
        originalError = System.err;
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(error, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreConsole() {
        System.out.close();
        System.err.close();
        System.setOut(originalOutput);
        System.setErr(originalError);
    }

    @Test
    void testMain() {
        String[] args = {"readMe1.txt", "readMe2.txt", "readMe3.txt", "5"};
        assertDoesNotThrow(() -> Main.main(args));
        assertEquals("", error.toString(StandardCharsets.UTF_8));
        assertEquals(5, output.toString(StandardCharsets.UTF_8).trim().split("\\s+").length);
    }

    @Test
    void buildsTheExpectedSentence() throws IOException {
        String[] args = dictionaryArguments("one two", "skip Sun skip Moon", "sun moon", "2");
        Main.main(args);
        assertEquals("sun moon " + System.lineSeparator(), output.toString(StandardCharsets.UTF_8));
        assertEquals("", error.toString(StandardCharsets.UTF_8));
    }

    @Test
    void printsEmptySentenceForZeroWords() {
        Main.main(new String[]{"readMe1.txt", "readMe2.txt", "readMe3.txt", "0"});
        assertEquals(System.lineSeparator(), output.toString(StandardCharsets.UTF_8));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    void reportsWhichDictionaryIsMissing(final int fileIndex) {
        String[] args = {"readMe1.txt", "readMe2.txt", "readMe3.txt", "1"};
        args[fileIndex] = directory.resolve("missing-" + fileIndex + ".txt").toString();
        assertDoesNotThrow(() -> Main.main(args));
        String message = error.toString(StandardCharsets.UTF_8);
        assertTrue(message.startsWith("Did not find dictionary file. "));
        assertTrue(message.contains(args[fileIndex]));
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void lowercasesIndependentlyOfDefaultLocale() throws IOException {
        String[] args = dictionaryArguments("word", "Iris", "iris", "1");
        Locale originalLocale = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            Main.main(args);
        } finally {
            Locale.setDefault(originalLocale);
        }
        assertEquals("iris " + System.lineSeparator(), output.toString(StandardCharsets.UTF_8));
    }

    private String[] dictionaryArguments(final String first, final String second,
                                         final String third, final String words) throws IOException {
        String[] contents = {first, second, third};
        String[] args = new String[4];
        for (int i = 0; i < contents.length; i++) {
            Path file = directory.resolve("dictionary-" + i + ".txt");
            Files.writeString(file, contents[i], StandardCharsets.UTF_8);
            args[i] = file.toString();
        }
        args[3] = words;
        return args;
    }
}
