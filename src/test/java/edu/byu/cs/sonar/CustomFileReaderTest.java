package edu.byu.cs.sonar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomFileReaderTest {
    @TempDir
    Path directory;
    private CustomFileReader sut;

    @BeforeEach
    void setUp() {
        sut = new CustomFileReader("readMe1.txt");
    }

    @Test
    void testHowManyWordsInFile() throws FileNotFoundException {
        assertEquals(4, sut.howManyWordsInFile(), "There should be 4 words in readMe1.txt");
    }

    @Test
    void testReturnThatWord() throws FileNotFoundException {
        assertEquals("I", sut.returnThatWord(1), "The first word should be I in readMe1.txt");
    }

    @Test
    void testFindNewWord() throws FileNotFoundException {
        sut.findNewWord("C");
        assertEquals("Computer ", sut.getNewSentence(), "Computer should be found when C queried");
    }

    @Test
    void testGetNewSentence() {
        assertEquals("", sut.getNewSentence(), "New sentence should be empty initially");
    }

    @Test
    void setNewSentence() {
        String betterSentence = "New Sentence.";
        sut.setNewSentence(betterSentence);
        assertEquals(betterSentence, sut.getNewSentence());
    }

    @Test
    void countsAccumulateAcrossFreshScanners() throws FileNotFoundException {
        sut.howManyWordsInFile();
        assertEquals(8, sut.howManyWordsInFile());
    }

    @Test
    void indexedReadsRestartAtTheBeginning() throws FileNotFoundException {
        assertEquals("Science!", sut.returnThatWord(4));
        assertEquals("love", sut.returnThatWord(2));
    }

    @Test
    void nonPositiveIndexReturnsEmptyWord() throws FileNotFoundException {
        assertEquals("", sut.returnThatWord(0));
    }

    @Test
    void indexBeyondEndThrows() {
        assertThrows(NoSuchElementException.class, () -> sut.returnThatWord(5));
    }

    @Test
    void searchesRestartAndAppendToSentence() throws FileNotFoundException {
        sut.findNewWord("C");
        sut.findNewWord("I");
        assertEquals("Computer I ", sut.getNewSentence());
    }

    @Test
    void missingMatchDoesNotChangeSentence() {
        assertThrows(NoSuchElementException.class, () -> sut.findNewWord("zzz"));
        assertEquals("", sut.getNewSentence());
    }

    @Test
    void missingFilesPropagateFromAllReadingMethods() {
        CustomFileReader missing = new CustomFileReader(directory.resolve("missing.txt").toString());
        assertThrows(FileNotFoundException.class, missing::howManyWordsInFile);
        assertThrows(FileNotFoundException.class, () -> missing.returnThatWord(1));
        assertThrows(FileNotFoundException.class, () -> missing.findNewWord("a"));
    }

    @Test
    void readsUtf8IndependentlyOfDefaultEncoding() throws IOException {
        Path file = directory.resolve("unicode.txt");
        Files.writeString(file, "café\nnaïve 東京", StandardCharsets.UTF_8);
        CustomFileReader reader = new CustomFileReader(file.toString());
        assertEquals(3, reader.howManyWordsInFile());
        assertEquals("naïve", reader.returnThatWord(2));
        reader.findNewWord("京");
        assertEquals("東京 ", reader.getNewSentence());
    }

    @Test
    void handlesEmptyFiles() throws IOException {
        Path file = Files.createFile(directory.resolve("empty.txt"));
        CustomFileReader reader = new CustomFileReader(file.toString());
        assertEquals(0, reader.howManyWordsInFile());
        assertThrows(NoSuchElementException.class, () -> reader.returnThatWord(1));
        assertThrows(NoSuchElementException.class, () -> reader.findNewWord("a"));
    }

    @Test
    void closesFilesAfterSuccessfulAndFailedReads() throws IOException {
        Path file = directory.resolve("replaceable.txt");
        Files.writeString(file, "first second", StandardCharsets.UTF_8);
        CustomFileReader reader = new CustomFileReader(file.toString());
        assertEquals(2, reader.howManyWordsInFile());
        assertEquals("second", reader.returnThatWord(2));
        reader.findNewWord("fir");
        assertThrows(NoSuchElementException.class, () -> reader.returnThatWord(3));
        assertThrows(NoSuchElementException.class, () -> reader.findNewWord("absent"));
        // Moving/deleting fails on Windows if a scanner still owns an open file handle.
        Path moved = Files.move(file, directory.resolve("moved.txt"));
        Files.delete(moved);
        assertFalse(Files.exists(moved));
    }

    @Test
    void equalityAndHashCodeUseValues() throws FileNotFoundException {
        CustomFileReader second = new CustomFileReader(String.format(Locale.ROOT, "readMe%d.txt", 1));
        CustomFileReader third = new CustomFileReader("readMe1.txt");
        sut.setNewSentence("A sentence that is not a number.");
        second.setNewSentence(sut.getNewSentence());
        third.setNewSentence(sut.getNewSentence());
        sut.howManyWordsInFile();
        second.howManyWordsInFile();
        third.howManyWordsInFile();
        assertEquals(sut, second);
        assertEquals(second, sut);
        assertEquals(second, third);
        assertEquals(sut, third);
        assertEquals(sut.hashCode(), second.hashCode());
        Set<CustomFileReader> readers = new HashSet<>();
        readers.add(sut);
        assertTrue(readers.contains(second));
    }

    @Test
    void equalityRejectsDifferentStateAndHandlesNull() throws FileNotFoundException {
        CustomFileReader[] sameState = {sut, new CustomFileReader("readMe1.txt")};
        for (CustomFileReader reader : sameState) {
            assertEquals(sut, reader);
        }
        Object[] unrelated = {null, new Object()};
        for (Object candidate : unrelated) {
            assertNotEquals(sut, candidate);
        }
        CustomFileReader differentSentence = new CustomFileReader("readMe1.txt");
        differentSentence.setNewSentence("different");
        assertNotEquals(sut, differentSentence);
        CustomFileReader differentCount = new CustomFileReader("readMe1.txt");
        differentCount.howManyWordsInFile();
        assertNotEquals(sut, differentCount);
        CustomFileReader differentPath = new CustomFileReader("readMe2.txt");
        assertNotEquals(sut, differentPath);
    }

    @Test
    void toStringIncludesSentenceAndCount() throws FileNotFoundException {
        sut.setNewSentence("Example.");
        sut.howManyWordsInFile();
        assertEquals("Example. 4", sut.toString());
    }

    @Test
    void rejectsNullPathAndSentence() {
        assertThrows(NullPointerException.class, () -> new CustomFileReader(null));
        assertThrows(NullPointerException.class, () -> sut.setNewSentence(null));
    }
}
