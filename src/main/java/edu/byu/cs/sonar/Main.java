package edu.byu.cs.sonar;

import java.io.FileNotFoundException;
import java.util.Locale;

/** Builds a sentence using the three dictionary files supplied on the command line. */
// Console output and a concise file error are intentional for this console program.
@SuppressWarnings({"java:S106", "java:S1166"})
final class Main {
    private Main() {
    }

    /** Arguments: first file, second file, third file, number of words. */
    public static void main(final String[] args) {
        final CustomFileReader reader1 = new CustomFileReader(args[0]);
        final CustomFileReader reader2 = new CustomFileReader(args[1]);
        final CustomFileReader reader3 = new CustomFileReader(args[2]);
        final int numberOfWords = Integer.parseInt(args[3]);

        try {
            for (int i = 0; i < numberOfWords; i++) {
                final int howManyWords = reader1.howManyWordsInFile();
                final String wordFromIndex = reader2.returnThatWord(howManyWords);
                final CharSequence firstLetter = wordFromIndex.substring(0, 1).toLowerCase(Locale.US);
                reader3.findNewWord(firstLetter);
            }
            final String sentenceForReader1 = reader3.getNewSentence();
            reader1.setNewSentence(sentenceForReader1);
            System.out.println(reader1.getNewSentence());
        } catch (FileNotFoundException e) {
            System.err.println("Did not find dictionary file. " + e.getMessage());
        }
    }
}
