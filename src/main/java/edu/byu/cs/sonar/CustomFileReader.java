package edu.byu.cs.sonar;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Scanner;

/** Reads UTF-8 dictionary files without retaining open file handles. */
final class CustomFileReader {
    private final String path;
    private String newSentence;
    private int count;

    CustomFileReader(final String fileName) {
        path = Objects.requireNonNull(fileName);
        newSentence = "";
        count = 0;
    }

    private Scanner createScanner() throws FileNotFoundException {
        return new Scanner(new InputStreamReader(
                new FileInputStream(path), StandardCharsets.UTF_8));
    }

    /** Adds one file's word count to the running count, as in the tutorial. */
    int howManyWordsInFile() throws FileNotFoundException {
        try (Scanner scanner = createScanner()) {
            while (scanner.hasNext()) {
                scanner.next();
                count++;
            }
        }
        return count;
    }

    /** Returns the word at a one-based index, starting from the file's beginning. */
    String returnThatWord(final int index) throws FileNotFoundException {
        String returnWord = "";
        try (Scanner scanner = createScanner()) {
            for (int i = 0; i < index; i++) {
                returnWord = scanner.next();
            }
        }
        return returnWord;
    }

    /** Appends the first word containing the supplied sequence and a space. */
    void findNewWord(final CharSequence letter) throws FileNotFoundException {
        try (Scanner scanner = createScanner()) {
            String word = scanner.next();
            while (!word.contains(letter)) {
                word = scanner.next();
            }
            newSentence = newSentence + word + " ";
        }
    }

    String getNewSentence() {
        return newSentence;
    }

    void setNewSentence(final String betterSentence) {
        newSentence = Objects.requireNonNull(betterSentence);
    }

    private int getCount() {
        return count;
    }

    private String getPath() {
        return path;
    }

    @Override
    public int hashCode() {
        return Objects.hash(newSentence, count, path);
    }

    @Override
    public String toString() {
        return newSentence + " " + count;
    }

    @Override
    public boolean equals(final Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof CustomFileReader)) {
            return false;
        }
        final CustomFileReader comparedReader = (CustomFileReader) object;
        return newSentence.equals(comparedReader.getNewSentence())
                && count == comparedReader.getCount()
                && path.equals(comparedReader.getPath());
    }
}
