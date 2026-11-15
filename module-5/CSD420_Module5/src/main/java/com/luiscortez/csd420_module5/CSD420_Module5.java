
/**
 * Author: Luis Leonardo Cortez Velez
 * Date: November 15, 2026
 * Course: CSD420 - Advanced Java Programming
 * Assignment: Module 5.2 - Sets, Maps, and Sorting
 *
 * Description:
 * This program reads words from a text file,
 * removes duplicate words, and displays the
 * unique words in ascending and descending order.
 *
 * @author Luis Leonardo Cortez Velez
 * @version 1.0
 */

package com.luiscortez.csd420_module5;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.TreeSet;

public class CSD420_Module5 {

    /**
     * Runs the word sorting program.
     *
     * @param args command-line arguments (not required)
     */
    public static void main(String[] args) {

        Path filePath = Path.of("collection_of_words.txt");

        try {
            TreeSet<String> uniqueWords;

            // Read words using the reusable method.
            try (Scanner scanner =
                    new Scanner(Files.newBufferedReader(filePath))) {

                uniqueWords = readUniqueWords(scanner);
            }

            // Display unique words in ascending order.
            System.out.println("Unique Words - Ascending Order:");

            for (String word : uniqueWords) {
                System.out.println(word);
            }

            // Display unique words in descending order.
            System.out.println("\nUnique Words - Descending Order:");

            for (String word : uniqueWords.descendingSet()) {
                System.out.println(word);
            }

        } catch (IOException e) {
            System.err.println(
                    "Error reading the file: " + e.getMessage()
            );
        }
    }

    /**
     * Reads words from a Scanner and stores them in a sorted set.
     * Duplicate words are automatically removed.
     *
     * @param scanner the Scanner containing the input words
     * @return a TreeSet containing unique words in ascending order
     */
    static TreeSet<String> readUniqueWords(Scanner scanner) {

        TreeSet<String> words = new TreeSet<>();

        while (scanner.hasNext()) {
            String word = scanner.next().toLowerCase();
            words.add(word);
        }

        return words;
    }
}
