package com.library.main;

import com.library.config.DatabaseConnection;
import com.library.menu.Menu;

import java.sql.SQLException;
import java.sql.Connection;

public class Main {
	public static void main(String[] args) {
		Connection conn = DatabaseConnection.getConnection();

		if (conn != null) {
			System.out.println("+-------------------------------------------------------------------------------------------------------------------------------------------------------+");
			System.out.println("|\t\t\t\t\t                         LIBRARY MANAGEMENT SYSTEM                 \t\t\t\t\t\t|");
			System.out.println("+-------------------------------------------------------------------------------------------------------------------------------------------------------+");
			try {
				Menu.mainMenu(conn);
			} catch (SQLException e) {
				System.err.println("Error during the menu operation: " + e.getMessage());
			}
		} else {
			System.out.println("Failed to establish connection.");
		}

	}
}

