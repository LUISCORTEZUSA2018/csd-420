
/*
 * Luis Leonardo Cortez Velez
 * Course: CSD420 - Advanced Java Programming
 * Assignment: Module 8.2 - Multithreading
 * Date: November 29, 2026
 *
 * Description:
 * Uses three concurrent threads to generate random letters,
 * digits, and special characters. Each thread generates
 * 10,000 characters. JavaFX progressively displays the
 * combined output in a text area.
 *
 * Includes configuration tests, output verification,
 * thread-safe communication, and exception handling.
 */

package com.luiscortez.module8threethreads;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CortezThreeThreads extends Application {

    private static final int CHARACTERS_PER_THREAD = 10000;
    private static final int CHARACTERS_PER_FRAME = 512;

    private static final String LETTERS =
            "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%&*";

    private final ConcurrentLinkedQueue<Character> outputQueue =
            new ConcurrentLinkedQueue<>();

    private final AtomicIntegerArray counts =
            new AtomicIntegerArray(3);

    private final AtomicInteger finishedThreads =
            new AtomicInteger();

    private volatile boolean executionFailed = false;
    private final Thread[] workers = new Thread[3];

    @Override
    public void start(Stage stage) {
        try {
            TextArea outputArea = new TextArea();
            outputArea.setEditable(false);
            outputArea.setWrapText(true);
            outputArea.setStyle(
                    "-fx-font-family: 'Consolas';"
                    + "-fx-font-size: 13px;"
            );

            Label status = new Label(
                    "Generating 30,000 random characters..."
            );

            VBox root = new VBox(10, status, outputArea);
            root.setStyle("-fx-padding: 15;");
            outputArea.setPrefHeight(480);

            Scene scene = new Scene(root, 800, 550);

            stage.setTitle(
                    "CSD420 Module 8.2 - ThreeThreads"
            );
            stage.setScene(scene);

            // Process queued characters on the JavaFX thread.
            AnimationTimer displayTimer = new AnimationTimer() {

                @Override
                public void handle(long now) {
                    StringBuilder batch = new StringBuilder();

                    for (int i = 0;
                            i < CHARACTERS_PER_FRAME; i++) {

                        Character character = outputQueue.poll();

                        if (character == null) {
                            break;
                        }

                        batch.append(character);
                    }

                    if (batch.length() > 0) {
                        outputArea.appendText(batch.toString());
                    }

                    // Finish only after all workers and
                    // queued characters have been processed.
                    if (finishedThreads.get() == 3
                            && outputQueue.isEmpty()) {

                        stop();
                        reportResults(outputArea, status);
                    }
                }
            };

            stage.setOnCloseRequest(event -> {
                displayTimer.stop();

                for (Thread worker : workers) {
                    if (worker != null && worker.isAlive()) {
                        worker.interrupt();
                    }
                }
            });

            stage.show();
            displayTimer.start();

            // Start three independent worker threads.
            startWorker(0, LETTERS, "LetterThread");
            startWorker(1, DIGITS, "DigitThread");
            startWorker(2, SYMBOLS, "SymbolThread");

        } catch (RuntimeException exception) {
            System.err.println(
                    "Application startup error: "
                    + exception.getMessage()
            );
            exception.printStackTrace(System.err);
            throw exception;
        }
    }

    /**
     * Starts a worker that produces random characters.
     *
     * @param index position in the thread counter array
     * @param characterSet permitted output characters
     * @param threadName descriptive worker thread name
     */
    private void startWorker(
            int index,
            String characterSet,
            String threadName) {

        Thread worker = new Thread(() -> {
            try {
                for (int i = 0;
                        i < CHARACTERS_PER_THREAD; i++) {

                    if (Thread.currentThread().isInterrupted()) {
                        break;
                    }

                    char generated = randomCharacter(characterSet);

                    // The shared queue preserves insertion order
                    // and permits concurrent worker access.
                    outputQueue.add(generated);
                    counts.incrementAndGet(index);

                    // Give other workers opportunities to run.
                    if (i % 32 == 0) {
                        Thread.yield();
                    }
                }

            } catch (RuntimeException exception) {
                executionFailed = true;
                System.err.println(
                        threadName + " failed: "
                        + exception.getMessage()
                );
                exception.printStackTrace(System.err);

            } finally {
                finishedThreads.incrementAndGet();
            }
        }, threadName);

        worker.setDaemon(true);
        workers[index] = worker;
        worker.start();
    }

    /**
     * Selects a random character from a permitted set.
     *
     * @param characterSet nonempty string of allowed characters
     * @return randomly selected character
     */
    private static char randomCharacter(String characterSet) {
        if (characterSet == null || characterSet.isEmpty()) {
            throw new IllegalArgumentException(
                    "Character set cannot be null or empty."
            );
        }

        int index = ThreadLocalRandom.current()
                .nextInt(characterSet.length());

        return characterSet.charAt(index);
    }

    /**
     * Verifies final thread counts and displayed output.
     */
    private void reportResults(
            TextArea outputArea,
            Label status) {

        int letters = counts.get(0);
        int digits = counts.get(1);
        int symbols = counts.get(2);
        int total = letters + digits + symbols;

        boolean passed = !executionFailed
                && letters == CHARACTERS_PER_THREAD
                && digits == CHARACTERS_PER_THREAD
                && symbols == CHARACTERS_PER_THREAD
                && outputArea.getLength() == total;

        System.out.println(
                "\nCSD420 MODULE 8.2 - THREAD TEST RESULTS"
        );
        System.out.println("Letters generated: " + letters);
        System.out.println("Digits generated: " + digits);
        System.out.println("Symbols generated: " + symbols);
        System.out.println("Total characters: " + total);

        if (passed) {
            status.setText(
                    "PASS - 30,000 characters generated "
                    + "and displayed successfully."
            );
            System.out.println(
                    "PASS - All three threads completed."
            );
            System.out.println(
                    "PASS - Displayed character count verified."
            );
        } else {
            status.setText(
                    "FAIL - Character generation incomplete."
            );
            System.err.println(
                    "FAIL - Thread output verification failed."
            );
        }
    }

    /**
     * Tests character sets and random character generation.
     * These tests are executed before JavaFX launches.
     */
    private static void runTests() {
        System.out.println(
                "CSD420 MODULE 8.2 - CONFIGURATION TESTS"
        );

        verify("Minimum 10,000 characters per thread",
                CHARACTERS_PER_THREAD >= 10000);

        verify("Letter set contains 26 characters",
                LETTERS.length() == 26);

        verify("Digit set contains 10 characters",
                DIGITS.length() == 10);

        verify("Special character set is configured",
                SYMBOLS.equals("!@#$%&*"));

        for (String set : new String[]{
            LETTERS, DIGITS, SYMBOLS
        }) {
            char sample = randomCharacter(set);

            verify("Generated character belongs to its set",
                    set.indexOf(sample) >= 0);
        }

        System.out.println(
                "PASS - Configuration tests completed.\n"
        );
    }

    /**
     * Reports a failed test with a meaningful message.
     */
    private static void verify(
            String description,
            boolean condition) {

        if (!condition) {
            System.err.println("FAIL - " + description);
            throw new IllegalStateException(description);
        }

        System.out.println("PASS - " + description);
    }

    /**
     * Tests the configuration and launches JavaFX.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        try {
            runTests();
            launch(args);

        } catch (RuntimeException exception) {
            System.err.println(
                    "Program execution error: "
                    + exception.getMessage()
            );
            exception.printStackTrace(System.err);
            throw exception;
        }
    }
}
