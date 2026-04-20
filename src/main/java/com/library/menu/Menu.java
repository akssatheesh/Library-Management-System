package com.library.menu;

import com.library.exceptions.PasswordException;
import com.library.exceptions.UsernameException;
import com.library.modules.User;
import com.library.services.UserServices;
import com.library.services.BookServices;
import com.library.ui.AdminUI;
import com.library.ui.LibrarianUI;
import com.library.ui.MemberUI;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.Scanner;

public class Menu {
    // Main Menu
    public static void mainMenu(Connection connection) throws SQLException {
        UserServices userService = new UserServices(connection);
        BookServices bookService = new BookServices(connection);
        boolean flag = true; 

        try (Scanner choiceScanner = new Scanner(System.in)) {
            while (flag) {
                System.out.println("\n\t\t+---------------------------------------+");
                System.out.println("\t\t|             Main Menu                 |");
                System.out.println("\t\t+---------------------------------------+");
                System.out.println("\t\t| 1. Admin                              |");
                System.out.println("\t\t| 2. Librarian                          |");
                System.out.println("\t\t| 3. Member                             |");
                System.out.println("\t\t| 4. Exit                               |");
                System.out.println("\t\t+---------------------------------------+\n");

                System.out.print("Enter your Option: ");
                try {
                    int role = choiceScanner.nextInt();
                    choiceScanner.nextLine();  

                    switch (role) {
                        case 1:
                            adminLogin(userService, bookService, choiceScanner);
                            break;
                        case 2:
                            librarianLogin(userService, connection, choiceScanner);
                            break;
                        case 3:
                            memberLogin(userService, connection, choiceScanner);
                            break;
                        case 4:
                            flag = false;  
                            break;
                        default:
                            System.out.println("Please enter a valid choice.");
                            break;
                    }
                } catch (InputMismatchException e) {
                    System.err.println("Invalid Input! Please enter a number.");
                    choiceScanner.next(); 
                }
            }
        }
    }

    // Login for Admin
    public static void adminLogin(UserServices userService, BookServices bookService, Scanner scanner) {
        try {
            System.out.print("\nEnter Admin Username: ");
            String username = scanner.nextLine();
            validateUsername(username); 

            System.out.print("Enter Admin Password: ");
            String password = scanner.nextLine();
            validatePassword(password);

            User user = userService.login(username, password);

            if (user != null && "admin".equalsIgnoreCase(user.getRole())) {
                System.out.println("\nWelcome Admin, " + user.getUsername());
                AdminUI adminUI = new AdminUI(userService, bookService, scanner);
                adminUI.displayAdminMenu();
            } else {
                System.err.println("\nInvalid Admin credentials or access denied.\n");
            }
        } catch (UsernameException | PasswordException e) {
            System.err.println(e.getMessage());
        }
    }

    // Login for Librarian
    public static void librarianLogin(UserServices userService, Connection connection, Scanner scanner) {
        try {
            System.out.print("\nEnter Librarian Username: ");
            String username = scanner.nextLine();
            validateUsername(username); 

            System.out.print("Enter Librarian Password: ");
            String password = scanner.nextLine();
            validatePassword(password); 
            User user = userService.login(username, password);

            if (user != null && "librarian".equalsIgnoreCase(user.getRole())) {
                System.out.println("\nWelcome Librarian, " + user.getUsername());
                LibrarianUI librarianUI = new LibrarianUI(connection);
                librarianUI.displayLibrarianMenu();
            } else {
                System.out.println("\nInvalid Librarian credentials or access denied.\n");
            }
        } catch (UsernameException | PasswordException e) {
            System.err.println(e.getMessage());
        }
    }

    public static void memberLogin(UserServices userService, Connection connection, Scanner scanner) {
        try {
            System.out.print("\nEnter Member Username: ");
            String username = scanner.nextLine();
            validateUsername(username);

            System.out.print("Enter Member Password: ");
            String password = scanner.nextLine();
            validatePassword(password);

            User user = userService.login(username, password);

            if (user != null && "user".equalsIgnoreCase(user.getRole())) {
                System.out.println("\nWelcome Member, " + user.getUsername());
                MemberUI memberUI = new MemberUI(connection, user);
                memberUI.displayMemberMenu(); 
            } else {
                System.out.println("\nInvalid Member credentials or access denied.\n");
            }
        } catch (UsernameException | PasswordException e) {
            System.err.println(e.getMessage());
        } catch (Exception e) {
            System.err.println("An unexpected error occurred: " + e.getMessage());
        }
    }


    // Validate username
    private static void validateUsername(String username) throws UsernameException {
        if (username == null || username.isEmpty()) {
            throw new UsernameException("Username cannot be empty.");
        }
        if (!username.matches("^[a-zA-Z0-9]{3,15}$")) {
            throw new UsernameException("Username must be 3 to 15 characters long and contain only letters and digits.");
        }
    }

    // Validate password
    private static void validatePassword(String password) throws PasswordException {
        if (password == null || password.length() < 8) {
            throw new PasswordException("Password must be at least 8 characters long.");
        }
        if (!password.matches(".*[!@#$%^&*()_+].*")) {
            throw new PasswordException("Password must contain at least one special character.");
        }
    }
}
