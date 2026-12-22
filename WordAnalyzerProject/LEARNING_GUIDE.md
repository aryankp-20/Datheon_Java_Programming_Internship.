# Learning Guide: Word Analyzer

## Step 1: The task in simple words
Give the program a text file. It reads the text, breaks it into words, counts them, counts sentences, and lists the words used most often.

## Step 2: Project structure
`src` holds code, `data` holds the input, `test-data` holds small test inputs, and `out` (created by `javac`) holds the compiled `.class` file.

The program is a pipeline. Each stage is one method:

```
readFile -> cleanText -> splitIntoWords -> countFrequencies -> topWords -> printReport
        \-> countSentences (uses the original text)
```

## Step 3: FileReader and BufferedReader
`FileReader` reads characters from a file. Used alone, you read one character or one array at a time.
`BufferedReader` wraps it, reads a large block into memory (a buffer) and gives you `readLine()`.

```java
try (BufferedReader reader = new BufferedReader(new FileReader("notes.txt"))) {
    String line;
    while ((line = reader.readLine()) != null) {   // null means end of file
        System.out.println(line);
    }
} catch (IOException e) {
    System.out.println("Could not read: " + e.getMessage());
}
```
- The `try ( ... )` form closes the file automatically.
- `IOException` is a *checked* exception: Java makes you catch it or declare `throws`.
- `FileNotFoundException` is a kind of `IOException`, so its `catch` must come first.

## Step 4: HashMap
A `HashMap` stores key -> value pairs. Here the key is the word and the value is its count.

```java
Map<String, Integer> counts = new HashMap<>();
for (String w : new String[] {"cat", "dog", "cat"}) {
    counts.put(w, counts.getOrDefault(w, 0) + 1);
}
// counts: cat=2, dog=1
```
Why it suits this task:
- Each key appears only once, so `size()` is the number of unique words.
- Finding and updating a word takes about constant time, however many words are stored. Searching a list would get slower as it grows.
- It keeps **no order**, so we sort separately (Step 8).

`Integer` is used instead of `int` because collections can only hold objects.

## Step 5: Regular expressions
A regular expression (regex) is a pattern that describes text.

| Pattern | Meaning |
|---|---|
| `\w` | a word character: letter, digit or `_` |
| `\W` | anything that is NOT a word character |
| `+` | one or more in a row |
| `\W+` | a whole run of punctuation and spaces |

In a Java string a backslash is written twice, so `\W+` becomes `"\\W+"`.

```java
"hello, world!  bye".split("\\W+");   // [hello, world, bye]
```
Catch: if the text **starts** with punctuation, `split` returns an empty first item:
`"(hi) there".split("\\W+")` gives `["", "hi", "there"]`, which would inflate the word count.

So the program first replaces each run with one space, then trims, then splits:
```java
text.replaceAll("(?U)\\W+", " ").trim()
```
`(?U)` makes `\W` understand all alphabets, so a word like `café` is not cut apart.

## Step 6: The program
See `src/WordAnalyzer.java`.

## Step 7: Code section by section
1. **Constants:** the default file path and the limit of 10, named so they are easy to change.
2. **main:** picks the path (`args[0]` if given), calls each method in order, and handles errors. `condition ? a : b` is a short if/else.
3. **readFile:** builds the text in a `StringBuilder`, which is efficient for repeated appending. UTF-8 is stated so results do not depend on the computer's settings.
4. **Empty check:** `isBlank()` is true for a file with nothing but spaces or line breaks.
5. **cleanText:** lowercase (so `Java` and `java` match), remove apostrophes, turn other symbols into spaces.
6. **splitIntoWords:** splits on spaces and skips empty items.
7. **countSentences:** splits the *original* text at sentence endings. `(?=...)` means "only if followed by this", which is why the dot in `3.14` does not split. Pieces without letters or digits are ignored.
8. **averageSentenceLength:** `(double)` avoids integer division (`46 / 3` would give `15`). The zero check avoids dividing by zero.
9. **countFrequencies:** the HashMap pattern from Step 4.
10. **topWords:** sorts and keeps the first 10.
11. **printReport:** `printf` aligns columns. `%-20s` means a left-aligned string in 20 characters, `%d` a whole number, `%.2f` two decimals, `%n` a new line.

The methods are `static` so `main` can call them without creating an object.

## Step 8: Sorting with a Comparator
A `HashMap` has no order, so its entries (word + count pairs) are copied into an `ArrayList`.

A `Comparator` answers one question: of `a` and `b`, which goes first?
- negative result: `a` first
- positive result: `b` first
- zero: they are equal

```java
entries.sort((a, b) -> {
    int byCount = Integer.compare(b.getValue(), a.getValue()); // b, a = descending
    if (byCount != 0) return byCount;
    return a.getKey().compareTo(b.getKey());                   // a, b = A to Z
});
```
`(a, b) -> { ... }` is a lambda: a short way to write the comparison method.

Example: `and=3, software=2, data=2` sorts to `and, data, software`.

`subList(0, Math.min(10, entries.size()))` takes at most 10 without crashing on small files.

## Step 9: Compile and run in VS Code
See "Compile and run" in `README.md`. `javac` turns `.java` into bytecode; `java` runs it. `-d out` chooses the output folder and `-cp out` tells Java where to find it. Run from the project folder, because the default path is relative to it.

## Step 10: Testing on your dataset
Result: **46 words, 41 unique, 3 sentences, 15.33 words per sentence**.
`and` appears 3 times; `data`, `modern` and `software` twice each; every other word once. So ranks 5 to 10 are simply the first once-only words in A to Z order.
The other test cases are listed in `README.md`.

**Try it yourself**
1. Ignore common words (`and`, `the`, `a`) using a `HashSet`. How does the top 10 change?
2. Change `TOP_LIMIT` to 5.
3. Before running it, predict the word count of `I can't stop - full-time!`

(Answer to 3: 5 words: i, cant, stop, full, time.)

## Explaining it to your evaluator
"My project is a Java console application that analyzes a text file. It reads the file with a BufferedReader and handles missing or empty files. It uses regular expressions to lowercase and clean the text and split it into words. A HashMap stores each word with its count, which also gives me the number of unique words. To rank words, I copy the map entries into a list and sort them with a Comparator, by frequency and then alphabetically. On the sample article it found 46 words, 41 unique words and 3 sentences, an average of 15.33 words per sentence."

**Likely questions**
- *Why HashMap and not ArrayList?* Fast lookup by word, and no duplicate keys.
- *Why not TreeMap?* It sorts by word, but the ranking needs sorting by count.
- *How do you detect sentences?* By `.`, `?` or `!` followed by a space or the end. Abbreviations are a limitation.
- *What would you improve?* Stop-word filtering, and processing line by line for very large files.
