# Student Grade Management System

A console-based Java application that manages student marks, calculates statistics and prints report cards.
Built with **Core Java (JDK 17+) and OOP only** 

## Features

- Add students with a unique ID and a non-empty name
- Record or update marks for Math, Science, English and Computer (each 0-100)
- View all students in a formatted table
- Search a student by ID
- Class average and median (overall and per subject, with highest/lowest)
- Individual report card: marks, letter grades, total out of 400, average %, GPA, class rank
- Imports the starting records from `data/sample_student_grades.csv` (nothing is hardcoded)
- Input validation everywhere: marks 0-100, unique IDs, no empty names, bad menu input, bad CSV rows


## How to compile and run  if any one wants to run

Run all commands from the **project root** (the `StudentGradeManagement` folder), so that the default CSV path `data/sample_student_grades.csv` is found.

**Command line**

```bash
javac -d out src/*.java
java -cp out Main
```

(Windows PowerShell: `javac -d out src\*.java` then `java -cp out Main`.)

To use a different CSV file: `java -cp out Main path/to/other.csv`

**VS Code** - install the "Extension Pack for Java", open the `StudentGradeManagement` folder, open `Main.java` and click **Run** above `main`. VS Code runs from the opened folder, so the CSV is found.

**IntelliJ IDEA** - File > New > Project from Existing Sources, choose the folder, mark `src` as *Sources Root* (right-click > Mark Directory as). Then Run > Edit Configurations, set *Main class* = `Main` and *Working directory* = the project root folder. Run `Main`.

## CSV format

```
student_id,name,math_score,science_score,english_score,computer_score
101,Aarav Sharma,88,92,79,95
```

Import rules:

| Problem in a row | What happens |
|---|---|
| Wrong number of columns, non-numeric/duplicate/non-positive ID, empty name | Row skipped, warning printed |
| A mark is missing, not a whole number, or outside 0-100 | Student is imported, that one mark is left blank, warning printed |
| Blank lines | Ignored |
| File missing | Message shown, program starts with an empty list |

Names containing commas are not supported (simple `split(",")` parsing).


This is **not an official institutional GPA**. To change it, edit the three arrays `GPA_MIN_PERCENT`, `GPA_POINTS` and `GPA_LETTERS` at the top of `Student.java`.

## Calculation rules

- **Total** = sum of recorded marks (out of 400 when all four subjects are recorded).
- **Average percentage** = total / number of recorded subjects (each subject is out of 100).
- **Class average / median** = mean / median of the students' average percentages. Students with no marks yet are left out so they do not count as a false 0.
- **Subject statistics** use only the students who have a mark in that subject.
- Marks are whole numbers (0-100).

## Sample session

```
Loading students from: data/sample_student_grades.csv
  CSV import finished: 5 student(s) loaded.

===== Student Grade Management System =====
1. Add Student
2. Record / Update Marks
3. View All Students
4. Search Student by ID
5. Calculate Class Average and Median
6. Generate Individual Report Card
7. Exit
===========================================
Enter your choice (1-7): 3

ID    Name                   Math  Science  English  Computer   Total    Avg %   GPA
------------------------------------------------------------------------------------
101   Aarav Sharma             88       92       79        95     354    88.50   3.0
102   Diya Patel               95       89       94        98     376    94.00   4.0
103   Rohan Gupta              72       68       75        80     295    73.75   2.0
104   Ananya Iyer              91       96       88        94     369    92.25   4.0
105   Vikram Singh             65       70       72        68     275    68.75   1.0

Enter your choice (1-7): 5

Students with marks : 5 of 5
Class average (Avg %): 83.45
Class median  (Avg %): 88.50

Subject      Average    Median   Highest    Lowest
--------------------------------------------------
Math           82.20     88.00        95        65
Science        83.00     89.00        96        68
English        81.60     79.00        94        72
Computer       87.00     94.00        98        68

Enter your choice (1-7): 6
Enter student ID: 104
====================================================
                 STUDENT REPORT CARD
====================================================
Student ID : 104
Name       : Ananya Iyer
----------------------------------------------------
Subject       Marks   Grade    Class Avg
----------------------------------------------------
Math             91       A        82.20
Science          96       A        83.00
English          88       B        81.60
Computer         94       A        87.00
----------------------------------------------------
Total Marks        : 369 / 400
Average Percentage : 92.25%
GPA (assumed 4.0)  : 4.0   Overall Grade: A
Class Rank         : 2 of 5
====================================================
```

