
/**
 * Student: Luis Leonardo Cortez Velez
 * Course: CSD420 - Advanced Java Programming
 * Assignment: Module 6.2 - Generic Bubble Sort
 * Date: November 22, 2026
 *
 * Description:
 * This program implements two generic Bubble Sort methods.
 * The first method uses the Comparable interface to sort
 * elements in their natural order. The second method uses
 * the Comparator interface to apply custom sorting rules.
 *
 * The program includes multiple test cases to verify
 * sorting functionality, handle edge cases, and demonstrate
 * appropriate exception handling.
 */

package com.luiscortez.module6bubblesort;

import java.util.Arrays;
import java.util.Comparator;

/**
 * Demonstrates generic Bubble Sort algorithms using
 * Comparable and Comparator.
 *
 * @author Luis Leonardo Cortez Velez
 */
public class Module6BubbleSort {

    /**
     * Sorts an array using the natural ordering of its elements.
     *
     * @param <T> the comparable element type
     * @param array the array to sort
     * @throws IllegalArgumentException if the array is null
     */
    public static <T extends Comparable<? super T>> void bubbleSort(
            T[] array) {

        if (array == null) {
            throw new IllegalArgumentException(
                    "Array cannot be null.");
        }

        for (int i = 0; i < array.length - 1; i++) {

            boolean swapped = false;

            for (int j = 0; j < array.length - 1 - i; j++) {

                if (array[j].compareTo(array[j + 1]) > 0) {

                    T temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;

                    swapped = true;
                }
            }

            // Stop early when the array is already sorted.
            if (!swapped) {
                break;
            }
        }
    }

    /**
     * Sorts an array using a custom Comparator.
     *
     * @param <T> the element type
     * @param array the array to sort
     * @param comparator the comparison rule
     * @throws IllegalArgumentException if an argument is null
     */
    public static <T> void bubbleSort(
            T[] array, Comparator<? super T> comparator) {

        if (array == null || comparator == null) {
            throw new IllegalArgumentException(
                    "Array and comparator cannot be null.");
        }

        for (int i = 0; i < array.length - 1; i++) {

            boolean swapped = false;

            for (int j = 0; j < array.length - 1 - i; j++) {

                if (comparator.compare(array[j], array[j + 1]) > 0) {

                    T temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;

                    swapped = true;
                }
            }

            // Stop early when no swaps are necessary.
            if (!swapped) {
                break;
            }
        }
    }

    /**
     * Compares actual test results with expected results.
     *
     * @param <T> the element type
     * @param testName the name of the test
     * @param actual the actual sorted array
     * @param expected the expected sorted array
     */
    private static <T> void verify(
            String testName, T[] actual, T[] expected) {

        if (!Arrays.equals(actual, expected)) {

            throw new AssertionError(
                    testName + " failed. Expected "
                    + Arrays.toString(expected)
                    + ", but received "
                    + Arrays.toString(actual));
        }

        System.out.println(
                "PASS - " + testName + ": "
                + Arrays.toString(actual));
    }

    /**
     * Executes the Bubble Sort test cases.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        int passedTests = 0;

        try {

            System.out.println(
                    "CSD420 - MODULE 6.2 GENERIC BUBBLE SORT");
            System.out.println(
                    "Student: Luis Leonardo Cortez Velez");
            System.out.println(
                    "----------------------------------------");

            // Test 1: Sort integers using Comparable.
            Integer[] numbers = {8, 3, 7, 1, 5};

            bubbleSort(numbers);

            verify("Comparable integers", numbers,
                    new Integer[]{1, 3, 5, 7, 8});
            passedTests++;

            // Test 2: Sort strings alphabetically.
            String[] words = {"Zebra", "Apple", "Mango"};

            bubbleSort(words);

            verify("Comparable strings", words,
                    new String[]{"Apple", "Mango", "Zebra"});
            passedTests++;

            // Test 3: Sort integers in descending order.
            Integer[] descending = {4, 9, 2, 6};

            bubbleSort(descending, Comparator.reverseOrder());

            verify("Comparator descending", descending,
                    new Integer[]{9, 6, 4, 2});
            passedTests++;

            // Test 4: Sort strings by their length.
            String[] byLength = {"Banana", "Fig", "Apple"};

            bubbleSort(byLength,
                    Comparator.comparingInt(String::length));

            verify("Comparator string length", byLength,
                    new String[]{"Fig", "Apple", "Banana"});
            passedTests++;

            // Test 5: Sort an array containing duplicates.
            Integer[] duplicates = {4, 2, 4, 1, 2};

            bubbleSort(duplicates);

            verify("Duplicate values", duplicates,
                    new Integer[]{1, 2, 2, 4, 4});
            passedTests++;

            // Test 6: Test an already sorted array.
            Integer[] sorted = {1, 2, 3, 4};

            bubbleSort(sorted);

            verify("Already sorted", sorted,
                    new Integer[]{1, 2, 3, 4});
            passedTests++;

            // Test 7: Test an array with one element.
            Integer[] single = {42};

            bubbleSort(single);

            verify("Single element", single,
                    new Integer[]{42});
            passedTests++;

            // Test 8: Test an empty array.
            Integer[] empty = {};

            bubbleSort(empty);

            verify("Empty array", empty,
                    new Integer[]{});
            passedTests++;

            // Test 9: Verify null array handling.
            try {

                bubbleSort((Integer[]) null);

                throw new AssertionError(
                        "Null array was accepted.");

            } catch (IllegalArgumentException exception) {

                System.out.println(
                        "PASS - Null array rejected: "
                        + exception.getMessage());

                passedTests++;
            }

            // Test 10: Verify null Comparator handling.
            try {

                bubbleSort(new Integer[]{3, 1},
                        (Comparator<Integer>) null);

                throw new AssertionError(
                        "Null comparator was accepted.");

            } catch (IllegalArgumentException exception) {

                System.out.println(
                        "PASS - Null comparator rejected: "
                        + exception.getMessage());

                passedTests++;
            }

            System.out.println(
                    "----------------------------------------");

            System.out.println(
                    "TOTAL TESTS PASSED: " + passedTests + "/10");

            if (passedTests == 10) {

                System.out.println(
                        "ALL TESTS COMPLETED SUCCESSFULLY.");

            }

        } catch (RuntimeException | AssertionError exception) {

            System.err.println(
                    "Testing failed: " + exception.getMessage());
        }
    }
}
