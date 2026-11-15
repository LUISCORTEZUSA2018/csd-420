
/**
 * Author: Luis Leonardo Cortez Velez
 * Date: November 15, 2026
 * Course: CSD420 - Advanced Java Programming
 * Assignment: Module 5.2 - JUnit Tests
 *
 * Tests the word collection and sorting functionality.
 */

package com.luiscortez.csd420_module5;

import java.util.List;
import java.util.Scanner;
import java.util.TreeSet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CSD420_Module5Test {

    /**
     * Verifies that duplicate words are removed.
     */
    @Test
    void testDuplicateRemoval() {
        Scanner scanner = new Scanner("apple banana apple cherry banana");

        TreeSet<String> result = CSD420_Module5.readUniqueWords(scanner);

        assertEquals(3, result.size());
        assertEquals(List.of("apple", "banana", "cherry"),
                List.copyOf(result));
    }

    /**
     * Verifies that words are sorted in ascending order.
     */
    @Test
    void testAscendingOrder() {
        Scanner scanner = new Scanner("orange apple banana");

        TreeSet<String> result = CSD420_Module5.readUniqueWords(scanner);

        assertEquals(List.of("apple", "banana", "orange"),
                List.copyOf(result));
    }

    /**
     * Verifies that words are sorted in descending order.
     */
    @Test
    void testDescendingOrder() {
        Scanner scanner = new Scanner("orange apple banana");

        TreeSet<String> result = CSD420_Module5.readUniqueWords(scanner);

        assertEquals(List.of("orange", "banana", "apple"),
                List.copyOf(result.descendingSet()));
    }

    /**
     * Verifies that empty input returns an empty collection.
     */
    @Test
    void testEmptyInput() {
        Scanner scanner = new Scanner("");

        TreeSet<String> result = CSD420_Module5.readUniqueWords(scanner);

        assertTrue(result.isEmpty());
    }
}
