
/*
 * Luis Leonardo Cortez Velez
 * Course: CSD420 - Advanced Java Programming
 * Assignment: Module 7.2 - JavaFX CSS
 * Date: November 28, 2026
 *
 * Description:
 * Displays four JavaFX circles styled with an external
 * CSS stylesheet. Two circles have white fills and black
 * outlines, while the remaining circles are red and green.
 * A tall black rectangle surrounds the first white circle.
 *
 * The application includes automated property checks,
 * stylesheet validation, and exception handling.
 */

package com.luiscortez.module7javafxcss;

import java.net.URL;
import java.util.Objects;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

public class App extends Application {

    private static final double CIRCLE_RADIUS = 28;
    private static final double CIRCLE_Y = 140;
    private static final double[] CIRCLE_X = {
        55, 120, 185, 250
    };

    private static final String WHITE_CLASS = "white-circle";
    private static final String RED_ID = "red-circle";
    private static final String GREEN_ID = "green-circle";
    private static final String BORDER_CLASS = "black-border";

    private int testsPassed = 0;

    @Override
    public void start(Stage stage) {

        try {
            // Create all four circles using one reusable method.
            Circle firstCircle = createCircle(CIRCLE_X[0]);
            Circle secondCircle = createCircle(CIRCLE_X[1]);
            Circle thirdCircle = createCircle(CIRCLE_X[2]);
            Circle fourthCircle = createCircle(CIRCLE_X[3]);

            // Apply the reusable style class.
            firstCircle.getStyleClass().add(WHITE_CLASS);
            secondCircle.getStyleClass().add(WHITE_CLASS);

            // Apply individual CSS IDs to colored circles.
            thirdCircle.setId(RED_ID);
            fourthCircle.setId(GREEN_ID);

            // Create the rectangle around the first circle.
            Rectangle border = new Rectangle(25, 15, 60, 250);
            border.getStyleClass().add(BORDER_CLASS);

            // Place the rectangle behind the circles.
            Pane root = new Pane();
            root.getChildren().addAll(
                    border,
                    firstCircle,
                    secondCircle,
                    thirdCircle,
                    fourthCircle
            );

            Scene scene = new Scene(root, 310, 285);

            // Load the external stylesheet safely.
            URL stylesheet = Objects.requireNonNull(
                    App.class.getResource("/mystyle.css"),
                    "The required mystyle.css file was not found."
            );

            scene.getStylesheets().add(
                    stylesheet.toExternalForm()
            );

            // Verify program structure and CSS configuration.
            runTests(
                    firstCircle,
                    secondCircle,
                    thirdCircle,
                    fourthCircle,
                    border,
                    scene
            );

            // Configure and display the JavaFX window.
            stage.setTitle("Exercise31_01");
            stage.setScene(scene);
            stage.setResizable(false);
            stage.show();

            System.out.println(
                    "JavaFX application launched successfully."
            );

        } catch (RuntimeException exception) {

            // Print a meaningful message and the stack trace.
            System.err.println(
                    "Application startup failed: "
                    + exception.getMessage()
            );

            exception.printStackTrace(System.err);

            // Stop execution rather than displaying an
            // incomplete or incorrectly configured application.
            throw exception;
        }
    }

    /**
     * Creates a circle with standardized dimensions.
     *
     * @param centerX horizontal center of the circle
     * @return newly created JavaFX Circle
     */
    private Circle createCircle(double centerX) {

        if (!Double.isFinite(centerX)) {
            throw new IllegalArgumentException(
                    "The circle position must be finite."
            );
        }

        return new Circle(
                centerX,
                CIRCLE_Y,
                CIRCLE_RADIUS
        );
    }

    /**
     * Runs property and configuration tests.
     *
     * @param first first white circle
     * @param second second white circle
     * @param third red circle
     * @param fourth green circle
     * @param border rectangular border
     * @param scene JavaFX scene
     */
    private void runTests(
            Circle first,
            Circle second,
            Circle third,
            Circle fourth,
            Rectangle border,
            Scene scene) {

        System.out.println(
                "\nCSD420 MODULE 7.2 - TEST RESULTS"
        );

        System.out.println(
                "----------------------------------------"
        );

        verify(
                "Four circles were created",
                first != null
                && second != null
                && third != null
                && fourth != null
        );

        verify(
                "First circle uses the white CSS class",
                first.getStyleClass().contains(WHITE_CLASS)
        );

        verify(
                "Second circle uses the white CSS class",
                second.getStyleClass().contains(WHITE_CLASS)
        );

        verify(
                "Third circle uses the red CSS ID",
                RED_ID.equals(third.getId())
        );

        verify(
                "Fourth circle uses the green CSS ID",
                GREEN_ID.equals(fourth.getId())
        );

        verify(
                "All circles have the correct radius",
                first.getRadius() == CIRCLE_RADIUS
                && second.getRadius() == CIRCLE_RADIUS
                && third.getRadius() == CIRCLE_RADIUS
                && fourth.getRadius() == CIRCLE_RADIUS
        );

        verify(
                "Rectangle uses the required CSS class",
                border.getStyleClass().contains(BORDER_CLASS)
        );

        verify(
                "Rectangle has the correct dimensions",
                border.getWidth() == 60
                && border.getHeight() == 250
        );

        verify(
                "First circle is centered inside the rectangle",
                first.getCenterX()
                        == border.getX() + border.getWidth() / 2
                && first.getCenterY()
                        == border.getY() + border.getHeight() / 2
        );

        verify(
                "External CSS stylesheet is attached",
                scene.getStylesheets().stream()
                        .anyMatch(path ->
                                path.endsWith("mystyle.css"))
        );

        System.out.println(
                "----------------------------------------"
        );

        System.out.println(
                "TOTAL TESTS PASSED: " + testsPassed + "/10"
        );
    }

    /**
     * Checks a test condition and reports its result.
     *
     * @param description name of the test
     * @param condition expected test condition
     */
    private void verify(
            String description,
            boolean condition) {

        if (!condition) {
            System.err.println("FAIL - " + description);

            throw new IllegalStateException(
                    "Verification failed: " + description
            );
        }

        testsPassed++;
        System.out.println("PASS - " + description);
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        try {
            launch(args);
        } catch (RuntimeException exception) {

            System.err.println(
                    "JavaFX launch error: "
                    + exception.getMessage()
            );

            exception.printStackTrace(System.err);
        }
    }
}
