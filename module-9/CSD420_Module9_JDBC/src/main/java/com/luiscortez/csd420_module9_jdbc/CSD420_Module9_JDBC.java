
/*
 * Luis Leonardo Cortez Velez
 * Course: CSD420 - Advanced Java Programming
 * Assignment: Module 9.2 - JDBC Configuration
 * Date: December 6, 2026
 *
 * Description:
 * Connects to a MySQL database using JDBC and retrieves
 * records from the address33 table.
 *
 * Demonstrates database connectivity, SQL query execution,
 * result processing, and exception handling.
 */

package com.luiscortez.csd420_module9_jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CSD420_Module9_JDBC {

    // Database connection configuration.
    private static final String DATABASE_URL =
            "jdbc:mysql://localhost:3306/databasedb";

    private static final String DATABASE_USER = "student1";

    // Assignment-only password for the local test database.
    private static final String DATABASE_PASSWORD = "pass";

    public static void main(String[] args) {

        System.out.println("CSD420 Module 9.2 - JDBC Configuration Test");
        System.out.println("------------------------------------------");

        testDatabaseConnection();
    }

    /**
     * Establishes a connection to MySQL and retrieves
     * records from the address33 table.
     *
     * Uses try-with-resources to automatically close
     * the database connection, statement, and result set.
     */
    private static void testDatabaseConnection() {

        String sql = "SELECT * FROM address33";

        try (Connection connection = DriverManager.getConnection(
                DATABASE_URL,
                DATABASE_USER,
                DATABASE_PASSWORD);

             Statement statement = connection.createStatement();

             ResultSet resultSet = statement.executeQuery(sql)) {

            System.out.println("Database connection successful!");
            System.out.println("Connected to: databasedb");
            System.out.println("User: " + DATABASE_USER);
            System.out.println();

            System.out.println("Records from address33:");
            System.out.println("------------------------------------------");

            int recordCount = 0;

            while (resultSet.next()) {

                int id = resultSet.getInt("ID");
                String firstName = resultSet.getString("FIRSTNAME");
                String lastName = resultSet.getString("LASTNAME");
                String street = resultSet.getString("STREET");
                String city = resultSet.getString("CITY");
                String state = resultSet.getString("STATE");
                String zip = resultSet.getString("ZIP");

                System.out.println("ID: " + id);
                System.out.println("Name: " + firstName + " " + lastName);
                System.out.println("Street: " + street);
                System.out.println("City: " + city);
                System.out.println("State: " + state);
                System.out.println("ZIP: " + zip);
                System.out.println("------------------------------------------");

                recordCount++;
            }

            System.out.println("Total records retrieved: " + recordCount);
            System.out.println("JDBC configuration test completed successfully.");

        } catch (SQLException exception) {

            System.err.println("Database operation failed.");
            System.err.println("Error message: "
                    + exception.getMessage());

            System.err.println("SQL State: "
                    + exception.getSQLState());

            System.err.println("Error code: "
                    + exception.getErrorCode());

            exception.printStackTrace(System.err);
        }
    }
}
