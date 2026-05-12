/**
 * Processes a scores file, stores exam records in an ArrayList,
 * prints a sorted table, displays a grade histogram,
 * and computes statistics.
 *
 * COSC 236 Section 105
 * Program 14: User Defined Classes
 *
 * @author Ayomide Adeloye
 */

import java.util.Scanner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.io.File;
import java.io.FileNotFoundException;

public class Classes {

    /**
     * Prompts the user until a file can be opened.
     *
     * @param console Scanner for keyboard input
     * @return Scanner for the opened file
     */
    public static Scanner askFile(Scanner console) {
        while (true) {
            System.out.print("Enter the name of the scores file: ");
            String filename = console.nextLine();

            try {
                return new Scanner(new File(filename));
            } catch (FileNotFoundException e) {
                System.out.println("Sorry, I cannot open: " + filename + ".");
            }
        }
    }

    public static ExamRecord processLine(String line) {
        Scanner lineScan = new Scanner(line);

        if (lineScan.hasNext()) {
            String surname = lineScan.next();

            if (lineScan.hasNext()) {
                String given = lineScan.next();

                if (lineScan.hasNextInt()) {
                    int score = lineScan.nextInt();

                    if (!lineScan.hasNext()) {
                        lineScan.close();
                        return new ExamRecord(surname, given, score);
                    }
                }
            }
        }

        lineScan.close();
        System.err.println("Error parsing line, \"" + line + "\" skipping");
        return null;
    }

    public static void readRecords(Scanner input, ArrayList<ExamRecord> records) {
        while (input.hasNextLine()) {
            String line = input.nextLine();
            ExamRecord record = processLine(line);

            if (record != null) {
                records.add(record);
            }
        }
    }

    /**
     * Prints the table heading.
     */
    public static void printHeading() {
        System.out.println();
        System.out.println("Results from the Midterm Exam");
        System.out.println();
        System.out.println("Student             Score  Grade");
        System.out.println("-------             -----  -----");
    }

    public static void printTable(ArrayList<ExamRecord> records) {
        printHeading();

        for (int i = 0; i < records.size(); i++) {
            System.out.println(records.get(i));
        }
    }   

    public static void printHistogram(ArrayList<ExamRecord> records) {
        String[] grades = {"A", "A-", "B+", "B", "B-", "C+", "C", "D+", "D", "F"};
        int[] counts = new int[grades.length];

        for (int i = 0; i < records.size(); i++) {
            String grade = records.get(i).getGrade();

            for (int j = 0; j < grades.length; j++) {
                if (grade.equals(grades[j])) {
                    counts[j]++;
                }
            }
        }

        System.out.println();
        System.out.println("Distribution of Grades from the Midterm Exam");
        System.out.println();

        for (int i = 0; i < counts.length; i++) {
            if (counts[i] > 0) {
                System.out.printf("%-2s: ", grades[i]);

                for (int j = 0; j < counts[i]; j++) {
                    System.out.print("*");
                }

                System.out.println();
            }
        }
    }

    public static double average(ArrayList<ExamRecord> records) {
        int sum = 0;

        for (int i = 0; i < records.size(); i++) {
            sum += records.get(i).getScore();
        }

        return (double) sum / records.size();
    }

    public static double standardDeviation(ArrayList<ExamRecord> records, double average) {
        double sum = 0.0;

        for (int i = 0; i < records.size(); i++) {
            sum += Math.pow(records.get(i).getScore() - average, 2);
        }

        return Math.sqrt(sum / (records.size() - 1));
    }
    /**
     * Computes median score.
     *
     * @param scores sorted array of scores
     * @param count number of scores
     * @return median score
     */
    public static double median(ArrayList<ExamRecord> records) {
        Collections.sort(records, new ScoreComparator());

        int middle = records.size() / 2;

        if (records.size() % 2 == 1) {
            return records.get(middle).getScore();
        } else {
            return (records.get(middle - 1).getScore()
                + records.get(middle).getScore()) / 2.0;
        }
    }

    /**
     * Computes and prints the average, median, and standard deviation.
     *
     * @param scores array of scores
     * @param count number of valid scores
     */
    public static void printStatistics(ArrayList<ExamRecord> records) {
        double avg = average(records);
        double dev = standardDeviation(records, avg);
        double med = median(records);

        System.out.println();
        System.out.printf("The average score is:  %.1f%n", avg);
        System.out.printf("The standard deviation is:  %.1f%n", dev);
        System.out.printf("The median score is:  %.1f%n", med);
    }

    public static void main(String[] args) {
        Scanner console = new Scanner(System.in);
        Scanner input = askFile(console);
        ArrayList<ExamRecord> records = new ArrayList<ExamRecord>();

        readRecords(input, records);

        printHistogram(records);
        printStatistics(records);

        Collections.sort(records);
        printTable(records);

        input.close();
        console.close();
    }
}

/**
 * Represents one student's exam record.
 */
class ExamRecord implements Comparable<ExamRecord> {
    private String surname;
    private String given;
    private int score;
    private String grade;

    public ExamRecord(String surname, String given, int score) {
        this.surname = surname;
        this.given = given;
        this.score = score;
        this.grade = getGrade(score);
    }

    public String getName() {
        return surname + ", " + given;
    }

    public int getScore() {
        return score;
    }

    public String getGrade() {
        return grade;
    }

    private String getGrade(int score) {
        if (score >= 93) {
            return "A";
        } else if (score >= 90) {
            return "A-";
        } else if (score >= 87) {
            return "B+";
        } else if (score >= 83) {
            return "B";
        } else if (score >= 80) {
            return "B-";
        } else if (score >= 77) {
            return "C+";
        } else if (score >= 70) {
            return "C";
        } else if (score >= 67) {
            return "D+";
        } else if (score >= 60) {
            return "D";
        } else {
            return "F";
        }
    }

    public int compareTo(ExamRecord other) {
        return getName().compareTo(other.getName());
    }

    public String toString() {
        return String.format("%-20s%5d    %s", getName(), score, grade);
    }
}

/**
 * Compares exam records by score.
 */
class ScoreComparator implements Comparator<ExamRecord> {
    public int compare(ExamRecord first, ExamRecord second) {
        return first.getScore() - second.getScore();
    }
}