
package com.shelfiq.database;

import java.sql.Connection;
import java.sql.SQLException;

public class DBConnectionTest {

    public static void main(String[] args) {

        System.out.println("Testing ShelfIQ database connection...");

        try (Connection connection = DBConnection.getConnection()) {

            if (connection != null && connection.isValid(2)) {

                System.out.println("================================");
                System.out.println("DATABASE CONNECTION SUCCESSFUL!");
                System.out.println("================================");

                System.out.println(
                    "Connected Database: " + connection.getCatalog()
                );

                System.out.println(
                    "Connection Status: Active"
                );

            }

        } catch (SQLException e) {

            System.out.println("DATABASE CONNECTION FAILED!");
            System.out.println("Error: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
