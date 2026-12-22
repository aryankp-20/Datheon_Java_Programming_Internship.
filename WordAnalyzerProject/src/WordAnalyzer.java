import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Word Counter and Text Corpus Analyzer Utility.
 *
 * Reads a text file, counts words and sentences, and prints the
 * 10 most frequent words.
 *
 * Usage (from the project folder):
 *   java -cp out WordAnalyzer                  uses the default dataset
 *   java -cp out WordAnalyzer path/to/file.txt uses another file
 */
public class WordAnalyzer {

    // Used when no file path is given on the command line.
    private static final String DEFAULT_FILE = "data/sample_article(1).txt";

    // How many words to show in the ranking.
    private static final int TOP_LIMIT = 10;

    public static void main(String[] args) {
        String filePath = (args.length > 0) ? args[0] : DEFAULT_FILE;

        String text;
        try {
            text = readFile(filePath);
        } catch (FileNotFoundException e) {
            // Must come before IOException because it is a subclass of it.
            System.out.println("Error: could not open file: " + filePath);
            System.out.println("Details: " + e.getMessage());
            System.exit(1);
            return; // tells the compiler that we never continue from here
        } catch (IOException e) {
            System.out.println("Error: could not read file: " + filePath);
            System.out.println("Details: " + e.getMessage());
            System.exit(1);
            return;
        }

        if (text.isBlank()) {
            System.out.println("The file is empty, so there is nothing to analyze: " + filePath);
            return;
        }

        List<String> words = splitIntoWords(cleanText(text));
        Map<String, Integer> frequencies = countFrequencies(words);

        int totalWords = words.size();
        int uniqueWords = frequencies.size(); // one key per different word
        // Sentences are counted on the ORIGINAL text, which still has punctuation.
        int totalSentences = countSentences(text);
        double averageLength = averageSentenceLength(totalWords, totalSentences);

        List<Map.Entry<String, Integer>> topWords = topWords(frequencies, TOP_LIMIT);

        printReport(filePath, totalWords, uniqueWords, totalSentences, averageLength, topWords);
    }

    /** Reads the whole file, line by line, into one String. */
    static String readFile(String filePath) throws IOException {
        StringBuilder content = new StringBuilder();

        // try-with-resources closes the reader automatically, even after an error.
        try (BufferedReader reader =
                     new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // readLine() drops the line break, so we add it back.
                // Without it, the last word of a line would join the next word.
                content.append(line).append('\n');
            }
        }
        return content.toString();
    }

    /** Lowercases the text and replaces punctuation and extra spaces with single spaces. */
    static String cleanText(String text) {
        return text.toLowerCase()
                .replaceAll("['\u2019]", "")   // don't -> dont (keeps it as one word)
                .replaceAll("(?U)\\W+", " ")   // every run of non-word characters -> one space
                .trim();
    }

    /** Splits cleaned text into words. */
    static List<String> splitIntoWords(String cleanedText) {
        List<String> words = new ArrayList<>();
        for (String word : cleanedText.split(" ")) {
            // Splitting an empty String gives one empty item, so skip it.
            if (!word.isEmpty()) {
                words.add(word);
            }
        }
        return words;
    }

    /**
     * A sentence ends with one or more of . ? ! followed by a space,
     * a closing quote or bracket, or the end of the text.
     * So "3.14" is not split, and "Really?!" counts only once.
     * Text after the last punctuation mark also counts as a sentence.
     */
    static int countSentences(String text) {
        String[] parts = text.split("[.!?]+(?=[\\s\"')\\]\u2019\u201D]|$)");

        int count = 0;
        for (String part : parts) {
            // Ignore pieces that hold no letters or digits, such as a lone quote.
            if (!cleanText(part).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    /** Total words divided by total sentences (0 if there are no sentences). */
    static double averageSentenceLength(int totalWords, int totalSentences) {
        if (totalSentences == 0) {
            return 0.0;
        }
        // The cast prevents integer division, which would drop the decimals.
        return (double) totalWords / totalSentences;
    }

    /** Builds a map of word -> number of times it appears. */
    static Map<String, Integer> countFrequencies(List<String> words) {
        HashMap<String, Integer> frequencies = new HashMap<>();
        for (String word : words) {
            // Get the old count (0 if the word is new) and add 1.
            frequencies.put(word, frequencies.getOrDefault(word, 0) + 1);
        }
        return frequencies;
    }

    /** Sorts by count (highest first), then alphabetically, and keeps the first 'limit' items. */
    static List<Map.Entry<String, Integer>> topWords(Map<String, Integer> frequencies, int limit) {
        // A HashMap cannot be sorted, so copy its entries into a List.
        List<Map.Entry<String, Integer>> entries = new ArrayList<>(frequencies.entrySet());

        entries.sort((a, b) -> {
            // b before a gives descending order of counts.
            int byCount = Integer.compare(b.getValue(), a.getValue());
            if (byCount != 0) {
                return byCount;
            }
            // Same count: a before b gives A to Z order.
            return a.getKey().compareTo(b.getKey());
        });

        // Math.min handles files with fewer than 'limit' unique words.
        return entries.subList(0, Math.min(limit, entries.size()));
    }

    /** Prints the statistics and the ranking table. */
    static void printReport(String filePath, int totalWords, int uniqueWords,
                            int totalSentences, double averageLength,
                            List<Map.Entry<String, Integer>> topWords) {
        Path fileName = Paths.get(filePath).getFileName();

        System.out.println("============================================");
        System.out.println("   WORD COUNTER & TEXT CORPUS ANALYZER");
        System.out.println("============================================");
        System.out.println();
        System.out.println("File Name: " + fileName);
        System.out.println();
        System.out.println("TEXT STATISTICS");
        System.out.println("--------------------------------------------");
        System.out.printf("%-25s: %d%n", "Total Words", totalWords);
        System.out.printf("%-25s: %d%n", "Unique Words", uniqueWords);
        System.out.printf("%-25s: %d%n", "Total Sentences", totalSentences);
        System.out.printf("%-25s: %.2f words%n", "Average Sentence Length", averageLength);
        System.out.println();
        System.out.println("TOP " + TOP_LIMIT + " MOST FREQUENT WORDS");
        System.out.println("--------------------------------------------");
        System.out.printf("%-6s| %-20s| %s%n", "Rank", "Word", "Frequency");
        System.out.println("--------------------------------------------");

        if (topWords.isEmpty()) {
            System.out.println("No words found.");
        }

        int rank = 1;
        for (Map.Entry<String, Integer> entry : topWords) {
            System.out.printf("%-6d| %-20s| %d%n", rank, entry.getKey(), entry.getValue());
            rank++;
        }
        System.out.println("--------------------------------------------");
    }
}
