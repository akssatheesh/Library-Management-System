package com.library.ui;

import com.library.services.BookServices;
import com.library.services.BorrowServices;
import com.library.services.FineServices;
import com.library.services.UserServices;
import com.library.services.ReservationServices;

import com.library.modules.Book;
import com.library.modules.Borrow;
import com.library.modules.User;
import com.library.modules.Reservation;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class MemberUI {
    private final BookServices bookServices;
    private final BorrowServices borrowServices;
    private final FineServices fineServices;
    private final ReservationServices reservationServices;
    private final UserServices userServices;
    private final Scanner scanner;
    private final User loggedInUser; 

    public MemberUI(Connection connection, User loggedInUser) {
        this.bookServices = new BookServices(connection);
        this.borrowServices = new BorrowServices(connection);
        this.fineServices = new FineServices(connection);
        this.reservationServices = new ReservationServices(connection);
        this.userServices = new UserServices(connection);
        this.scanner = new Scanner(System.in);
        this.loggedInUser = loggedInUser;
    }

    public void start() {
        while (true) {
        	System.out.println("\n\t\t+---------------------------------------+");
			System.out.println("\t\t|             Member Menu               |");
			System.out.println("\t\t+---------------------------------------+");
			System.out.println("\t\t| 1. Search Books                       |");
			System.out.println("\t\t| 2. Reserve a Book                     |");
			System.out.println("\t\t| 3. View Borrowed Books                |");
			System.out.println("\t\t| 4. Borrow a Book                      |");
			System.out.println("\t\t| 5. Manage Fines                       |");
			System.out.println("\t\t| 6. Update Account Details             |");
			System.out.println("\t\t| 7. Logout                             |");
			System.out.println("\t\t+---------------------------------------+\n");

            System.out.print("\nChoose an option: ");

            int choice;
            try {
                choice = scanner.nextInt();
                scanner.nextLine(); 
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); 
                continue;
            }

            switch (choice) {
                case 1:
                    searchBooks();
                    break;
                case 2:
                    reserveBook();
                    break;
                case 3:
                    viewBorrowedBooks();
                    break;
                case 4:
                    borrowBook();
                    break;
                case 5:
                    manageFines();
                    break;
                case 6:
                    updateAccountDetails();
                    break;
                case 7:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    public void displayMemberMenu() {
        start(); 
    }

    public void searchBooks() {
        System.out.print("\nEnter keyword to search (Title, Author, Genre): ");
        String keyword = scanner.nextLine();
        List<Book> books = bookServices.searchBooksByKeyword(keyword);

        if (books.isEmpty()) {
            System.out.println("\nNo books found.");
        } else {
            System.out.println("\nSearch Results:");
            for (Book book : books) {
                System.out.println(book.getTitle() + " by " + book.getAuthor() + " (Genre: " + book.getGenre() + ")");
            }
        }
    }

    public void reserveBook() {
        System.out.print("Enter Book ID to reserve: ");
        int bookId = scanner.nextInt();
        scanner.nextLine();

        boolean success = reservationServices.addReservation(new Reservation(loggedInUser.getId(), bookId));
        if (success) {
            System.out.println("Book reserved successfully.");
        } else {
            System.out.println("Failed to reserve the book.");
        }
    }

    public void viewBorrowedBooks() {
        List<Borrow> borrowedBooks = borrowServices.getBorrowedBooksByUserId(loggedInUser.getId());
        if (borrowedBooks.isEmpty()) {
            System.out.println("No borrowed books.");
        } else {
            System.out.println("Borrowed Books:");
            for (Borrow borrow : borrowedBooks) {
                System.out.println("Book ID: " + borrow.getBookId());
            }
        }
    }

    public void borrowBook() {
        System.out.print("Enter Book ID to borrow: ");
        int bookId = scanner.nextInt();
        scanner.nextLine();

        // Check if the book is available
        Book book = bookServices.getBookById(bookId);
        if (book == null) {
            System.out.println("Book not found.");
            return;
        }

        // Check if the book is already borrowed by the user
        List<Borrow> borrowedBooks = borrowServices.getBorrowedBooksByUserId(loggedInUser.getId());
        boolean alreadyBorrowed = false;

        // Traditional for loop to check if the book is already borrowed
        for (Borrow borrow : borrowedBooks) {
            if (borrow.getBookId() == bookId) {
                alreadyBorrowed = true;
                break; // Exit the loop early if the book is found
            }
        }

        if (alreadyBorrowed) {
            System.out.println("You have already borrowed this book.");
        } else {
            // Perform the borrowing operation
            Borrow newBorrow = new Borrow(0, loggedInUser.getId(), bookId, LocalDate.now(), null); // ID can be auto-generated
            boolean borrowSuccess = borrowServices.borrowBook(newBorrow);
            if (borrowSuccess) {
                System.out.println("Book borrowed successfully.");
            } else {
                System.out.println("Failed to borrow the book.");
            }
        }
    }

    private void manageFines() {
        System.out.println("1. View Fines");
        System.out.println("2. Pay Fine");
        System.out.println("3. Exit");
        
        System.out.print("Choose an option: ");

        int choice;
        try {
            choice = scanner.nextInt();
            scanner.nextLine(); 
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.nextLine(); 
            return;
        }

        switch (choice) {
            case 1:
                fineServices.viewFineNotifications(loggedInUser.getId());
                break;
            case 2:
                System.out.print("Enter fine ID to pay: ");
                int fineId = scanner.nextInt();
                scanner.nextLine(); 
                if (fineServices.payFine(fineId)) {
                    System.out.println("Fine paid successfully.");
                } else {
                    System.out.println("Failed to pay the fine.");
                }
                break;
            case 3:
                return;
            default:
                System.out.println("Invalid choice.");
        }
    }

    private void updateAccountDetails() {
        System.out.println("Update Account Details:");

        User currentUser = loggedInUser;

        System.out.println("Current Username: " + currentUser.getUsername());
        System.out.println("Current Email: " + currentUser.getEmail());

        System.out.print("Enter new username : ");
        String newUsername = scanner.nextLine();
        if (!newUsername.isEmpty()) {
            currentUser.setUsername(newUsername);
        }

        System.out.print("Enter new email : ");
        String newEmail = scanner.nextLine();
        if (!newEmail.isEmpty()) {
            currentUser.setEmail(newEmail);
        }

        System.out.print("Enter new password : ");
        String newPassword = scanner.nextLine();
        if (!newPassword.isEmpty()) {
            currentUser.setPassword(newPassword);
        }

        System.out.print("Enter new phone : ");
        String newPhone = scanner.nextLine();
        if (!newPhone.isEmpty()) {
            currentUser.setPhone(newPhone);
        }

        System.out.print("Enter new address : ");
        String newAddress = scanner.nextLine();
        if (!newAddress.isEmpty()) {
            currentUser.setAddress(newAddress);
        }

        boolean updateSuccess = userServices.updateUser(currentUser);

        if (updateSuccess) {
            System.out.println("Account details updated successfully.");
        } else {
            System.out.println("Failed to update account details.");
        }
    }
}
