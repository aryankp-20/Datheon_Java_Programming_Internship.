# Word Counter & Text Corpus Analyzer Utility

A Java console application that reads a text file and reports word and sentence statistics.

## Features
- Reads any UTF-8 text file (path given as a command-line argument, or the default dataset)
- Cleans text with regular expressions (lowercase, punctuation removed)
- Counts total words, unique words, sentences and average sentence length
- Shows the top 10 words (highest count first, ties in A to Z order)
- Handles missing, unreadable and empty files

## Folder structure
```
WordAnalyzerProject/
├── src/WordAnalyzer.java
├── data/sample_article(1).txt
├── test-data/            small files for testing
├── README.md
└── LEARNING_GUIDE.md
```

## Setup
Install JDK 17 or later and check it with `javac -version`.
In VS Code, install "Extension Pack for Java", then open the `WordAnalyzerProject` folder.

## Compile and run
Open the terminal (Terminal > New Terminal) in the project folder:

```
javac -d out src/WordAnalyzer.java
java -cp out WordAnalyzer
```

Analyze another file (keep the quotes if the name has spaces or brackets):

```
java -cp out WordAnalyzer "test-data/repeated.txt"
```

## Sample output (from the supplied dataset)
```
============================================
   WORD COUNTER & TEXT CORPUS ANALYZER
============================================

File Name: sample_article(1).txt

TEXT STATISTICS
--------------------------------------------
Total Words              : 46
Unique Words             : 41
Total Sentences          : 3
Average Sentence Length  : 15.33 words

TOP 10 MOST FREQUENT WORDS
--------------------------------------------
Rank  | Word                | Frequency
--------------------------------------------
1     | and                 | 3
2     | data                | 2
3     | modern              | 2
4     | software            | 2
5     | architectures       | 1
6     | are                 | 1
7     | artificial          | 1
8     | automation          | 1
9     | build               | 1
10    | clean               | 1
--------------------------------------------
```

## Counting rules
- **Word:** a run of letters, digits or underscores. `full-stack` is 2 words. Apostrophes are removed first, so `don't` becomes `dont`.
- **Sentence:** text ending in `.`, `?` or `!` (one or more) followed by a space, closing quote/bracket or end of file. Trailing text without punctuation counts as one sentence.
- **Average sentence length:** total words / total sentences (0 if there are no sentences).

## Known limitations
- Abbreviations such as `Dr. Rao` are counted as a sentence break.
- Decimals such as `3.14` stay in one sentence but count as two words (`3` and `14`).
- Common words such as `and` are not filtered out.
- The whole file is held in memory, which is fine for articles but not for very large files.

## Test cases
| Situation | File | Result (words / unique / sentences) |
|---|---|---|
| Normal file | data/sample_article(1).txt | 46 / 41 / 3 |
| Empty file | test-data/empty.txt | "file is empty" message |
| Missing file | missing.txt (does not exist) | error message, exit code 1 |
| Punctuation | test-data/punctuation.txt | 8 / 8 / 3 |
| Upper and lower case | test-data/case.txt | 7 / 2 / 2 (java 4, code 3) |
| Repeated words | test-data/repeated.txt | 7 / 3 / 1 (apple 4) |
| Fewer than 10 unique words | test-data/few-words.txt | 6 / 4 / 2 |
| Multiple sentences | test-data/sentences.txt | 17 / 15 / 6 |
| Equal frequency | test-data/equal-frequency.txt | 10 / 5 / 1 (A to Z order) |
| Only punctuation | test-data/only-punctuation.txt | 0 / 0 / 0 |
