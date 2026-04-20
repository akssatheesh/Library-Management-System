package com.library.ui;

import com.library.modules.User;
import com.library.modules.Book;
import com.library.services.UserServices;
import com.library.services.BookServices;
import com.library.exceptions.UsernameException;
import com.library.exceptions.PasswordException;
import com.library.exceptions.EmailException;
import com.library.exceptions.PhoneNumberException;
import com.library.exceptions.ISBNException;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class AdminUI {
    private UserServices userServices;
    private BookServices bookServices;
    private Scanner scanner;

    public AdminUI(UserServices userServices, BookServices bookServices, Scanner scanner) {
        this.userServices = userServices;
        this.bookServices = bookServices;
        this.scanner = scanner;
    }

    public void displayAdminMenu() {
        start();
    }

    public void start() {
        while (true) {
            System.out.println("\n\t\t+---------------------------------------+");
            System.out.println("\t\t|             Admin Menu                |");
            System.out.println("\t\t+---------------------------------------+");
            System.out.println("\t\t| 1. Manage Users                       |");
            System.out.println("\t\t| 2. Manage Books                       |");
            System.out.println("\t\t| 3. Logout                             |");
            System.out.println("\t\t+---------------------------------------+\n");

            int choice = getPositiveIntInput("Choose an option: ");
            if (choice == -1) continue;

            switch (choice) {
                case 1:
                    manageUsers();
                    break;
                case 2:
                    manageBooks();
                    break;
                case 3:
                    return; // Logout
                default:
                    System.out.println("\nInvalid choice.");
            }
        }
    }

    private void manageUsers() {
        while (true) {
            System.out.println("\n\t\t+---------------------------------------+");
            System.out.println("\t\t|             Manage User               |");
            System.out.println("\t\t+---------------------------------------+");
            System.out.println("\t\t| 1. Add User                           |");
            System.out.println("\t\t| 2. View Users                         |");
            System.out.println("\t\t| 3. Update User                        |");
            System.out.println("\t\t| 4. Delete User                        |");
            System.out.println("\t\t| 5. Back                               |");
            System.out.println("\t\t+---------------------------------------+\n");

            int choice = getPositiveIntInput("Choose an option: ");
            if (choice == -1) continue;

            switch (choice) {
                case 1:
                    addUser();
                    break;
                case 2:
                    viewUsers();
                    break;
                case 3:
                    updateUser();
                    break;
                case 4:
                    deleteUser();
                    break;
                case 5:
                    return; // Back to main menu
                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private void addUser() {
        try {
            System.out.print("\nEnter User ID: ");
            int id = getPositiveIntInput();
            if (id < 0) return;

            String username = getInput("Enter Username: ");
            validateUsername(username);

            String password = getInput("Enter Password: ");
            validatePassword(password);

            String role = getInput("Enter Role: ");
            if (role == null) return;

            String email = getInput("Enter Email: ");
            validateEmail(email);

            String phone = getInput("Enter Phone: ");
            validatePhoneNumber(phone);

            String address = getInput("Enter Address: ");
            if (address == null) return;

            User user = new User(id, username, password, role, email, phone, address);
            userServices.addUser(user);
            System.out.println("\nUser added successfully.");
        } catch (UsernameException | PasswordException | EmailException | PhoneNumberException e) {
            System.out.println(e.getMessage());
        }
    }

    private void viewUsers() {
        List<User> users = userServices.getAllUsers();
        if (users == null || users.isEmpty()) {
            System.out.println("\nNo users found.");
            return;
        }

        for (User user : users) {
            System.out.println("\nID: " + user.getId());
            System.out.println("Username: " + user.getUsername());
            System.out.println("Role: " + user.getRole());
            System.out.println("Email: " + user.getEmail());
            System.out.println("Phone: " + user.getPhone());
            System.out.println("Address: " + user.getAddress());
            System.out.println();
        }
    }

    private void updateUser() {
        System.out.print("\nEnter User ID to update: ");
        int id = getPositiveIntInput();
        if (id < 0) return;

        User currentUser = userServices.getUserById(id);
        if (currentUser == null) {
            System.out.println("\nUser ID not found.");
            return;
        }

        System.out.println("\nLeave fields blank to keep the current value.\n");

        String username = getOptionalInput("Enter new Username (" + currentUser.getUsername() + "): ", currentUser.getUsername());
        try {
            if (!username.isEmpty()) validateUsername(username);
        } catch (UsernameException e) {
            System.out.println(e.getMessage());
            return;
        }

        String password = getOptionalInput("Enter new Password (" + currentUser.getPassword() + "): ", currentUser.getPassword());
        try {
            if (!password.isEmpty()) validatePassword(password);
        } catch (PasswordException e) {
            System.out.println(e.getMessage());
            return;
        }

        String role = getOptionalInput("Enter new Role (" + currentUser.getRole() + "): ", currentUser.getRole());
        String email = getOptionalInput("Enter new Email (" + currentUser.getEmail() + "): ", currentUser.getEmail());
        try {
            if (!email.isEmpty()) validateEmail(email);
        } catch (EmailException e) {
            System.out.println(e.getMessage());
            return;
        }

        String phone = getOptionalInput("Enter new Phone (" + currentUser.getPhone() + "): ", currentUser.getPhone());
        try {
            if (!phone.isEmpty()) validatePhoneNumber(phone);
        } catch (PhoneNumberException e) {
            System.out.println(e.getMessage());
            return;
        }

        String address = getOptionalInput("Enter new Address (" + currentUser.getAddress() + "): ", currentUser.getAddress());

        User updatedUser = new User(id, 
                                     username.isEmpty() ? currentUser.getUsername() : username,
                                     password.isEmpty() ? currentUser.getPassword() : password,
                                     role.isEmpty() ? currentUser.getRole() : role,
                                     email.isEmpty() ? currentUser.getEmail() : email,
                                     phone.isEmpty() ? currentUser.getPhone() : phone,
                                     address.isEmpty() ? currentUser.getAddress() : address);
        userServices.updateUser(updatedUser);
        System.out.println("\nUser updated successfully.");
    }

    private void deleteUser() {
        System.out.print("\nEnter User ID to delete: ");
        int id = getPositiveIntInput();
        if (id < 0) return;

        User user = userServices.getUserById(id);
        if (user == null) {
            System.out.println("\nUser ID not found.");
            return;
        }

        System.out.println("\nUser details:");
        System.out.println("ID: " + user.getId());
        System.out.println("Username: " + user.getUsername());
        System.out.println("Role: " + user.getRole());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Phone: " + user.getPhone());
        System.out.println("Address: " + user.getAddress());
        
        String confirmation = getInput("Are you sure you want to delete this user? (yes/no): ").toLowerCase();
        if (confirmation.equals("yes")) {
            userServices.deleteUser(id);
            System.out.println("\nUser deleted successfully.");
        } else {
            System.out.println("\nUser deletion canceled.");
        }
    }

    private void manageBooks() {
        while (true) {
            System.out.println("\n\t\t+---------------------------------------+");
            System.out.println("\t\t|             Manage Books              |");
            System.out.println("\t\t+---------------------------------------+");
            System.out.println("\t\t| 1. Add Book                           |");
            System.out.println("\t\t| 2. View Books                         |");
            System.out.println("\t\t| 3. Update Book                        |");
            System.out.println("\t\t| 4. Delete Book                        |");
            System.out.println("\t\t| 5. Back                               |");
            System.out.println("\t\t+---------------------------------------+\n");

            int choice = getPositiveIntInput("Choose an option: ");
            if (choice == -1) continue;

            switch (choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    viewBooks();
                    break;
                case 3:
                    updateBook();
                    break;
                case 4:
                    deleteBook();
                    break;
                case 5:
                    return; // Back to main menu
                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }
        }
    }

    private void addBook() {
        try {
            System.out.print("\nEnter Book ID: ");
            int id = getPositiveIntInput();
            if (id < 0) return;

            String title = getInput("Enter Book Title: ");
            if (title == null) return;

            String author = getInput("Enter Author: ");
            if (author == null) return;

            String isbn = getInput("Enter ISBN: ");
            validateISBN(isbn);

            String genre = getInput("Enter Genre: ");
            if (genre == null) return;

            String publicationDate = getInput("Enter Publication Date (YYYY-MM-DD): ");
            // You can add validation for the publication date format if necessary

            String status = getInput("Enter Book Status (Available/Checked Out): ");
            if (status == null || (!status.equalsIgnoreCase("Available") && !status.equalsIgnoreCase("Checked Out"))) {
                System.out.println("Invalid status. It must be 'Available' or 'Checked Out'.");
                return;
            }

            Book book = new Book(id, title, author, genre, isbn, publicationDate, status);
            bookServices.addBook(book);
            System.out.println("\nBook added successfully.");
        } catch (ISBNException e) {
            System.out.println(e.getMessage());
        }
    }

    private void viewBooks() {
        List<Book> books = bookServices.getAllBooks();
        if (books == null || books.isEmpty()) {
            System.out.println("\nNo books found.");
            return;
        }

        for (Book book : books) {
            System.out.println("\nID: " + book.getId());
            System.out.println("Title: " + book.getTitle());
            System.out.println("Author: " + book.getAuthor());
            System.out.println("ISBN: " + book.getIsbn());
            System.out.println("Genre: " + book.getGenre());
            System.out.println("Publication Date: " + book.getPublicationDate());
            System.out.println("Status: " + book.getStatus());
            System.out.println();
        }
    }

    private void updateBook() {
        System.out.print("\nEnter Book ID to update: ");
        int id = getPositiveIntInput();
        if (id < 0) return;

        Book currentBook = bookServices.getBookById(id);
        if (currentBook == null) {
            System.out.println("\nBook ID not found.");
            return;
        }

        System.out.println("\nLeave fields blank to keep the current value.\n");

        String title = getOptionalInput("Enter new Title (" + currentBook.getTitle() + "): ", currentBook.getTitle());
        String author = getOptionalInput("Enter new Author (" + currentBook.getAuthor() + "): ", currentBook.getAuthor());
        String isbn = getOptionalInput("Enter new ISBN (" + currentBook.getIsbn() + "): ", currentBook.getIsbn());
        try {
            if (!isbn.isEmpty()) validateISBN(isbn);
        } catch (ISBNException e) {
            System.out.println(e.getMessage());
            return;
        }

        String genre = getOptionalInput("Enter new Genre (" + currentBook.getGenre() + "): ", currentBook.getGenre());
        String publicationDate = getOptionalInput("Enter new Publication Date (" + currentBook.getPublicationDate() + "): ", currentBook.getPublicationDate());
        String status = getOptionalInput("Enter new Status (" + currentBook.getStatus() + "): ", currentBook.getStatus());
        if (status != null && !status.equalsIgnoreCase("Available") && !status.equalsIgnoreCase("Checked Out")) {
            System.out.println("Invalid status. It must be 'Available' or 'Checked Out'.");
            return;
        }
        
        Book updatedBook = new Book(id, 
                                    title.isEmpty() ? currentBook.getTitle() : title,
                                    author.isEmpty() ? currentBook.getAuthor() : author,
                                    genre.isEmpty() ? currentBook.getGenre() : genre,
                                    isbn.isEmpty() ? currentBook.getIsbn() : isbn,
                                    publicationDate.isEmpty() ? currentBook.getPublicationDate() : publicationDate,
                                    status.isEmpty() ? currentBook.getStatus() : status);
        bookServices.updateBook(updatedBook);
        System.out.println("\nBook updated successfully.");
    }

    private void deleteBook() {
        System.out.print("\nEnter Book ID to delete: ");
        int id = getPositiveIntInput();
        if (id < 0) return;

        Book book = bookServices.getBookById(id);
        if (book == null) {
            System.out.println("\nBook ID not found.");
            return;
        }

        System.out.println("\nBook details:");
        System.out.println("ID: " + book.getId());
        System.out.println("Title: " + book.getTitle());
        System.out.println("Author: " + book.getAuthor());
        System.out.println("ISBN: " + book.getIsbn());
        System.out.println("Genre: " + book.getGenre());
        System.out.println("Publication Date: " + book.getPublicationDate());
        System.out.println("Status: " + book.getStatus());
        
        String confirmation = getInput("Are you sure you want to delete this book? (yes/no): ").toLowerCase();
        if (confirmation.equals("yes")) {
            bookServices.deleteBook(id);
            System.out.println("\nBook deleted successfully.");
        } else {
            System.out.println("\nBook deletion canceled.");
        }
    }

    private int getPositiveIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int input = scanner.nextInt();
                scanner.nextLine(); 
                if (input < 0) {
                    System.out.println("Input must be a positive integer.");
                    continue;
                }
                return input;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
                scanner.nextLine();
            }
        }
    }

    private int getPositiveIntInput() {
        while (true) {
            try {
                int input = scanner.nextInt();
                scanner.nextLine(); 
                if (input < 0) {
                    System.out.println("Input must be a positive integer.");
                    return -1;
                }
                return input;
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a valid integer.");
                scanner.nextLine(); 
            }
        }
    }

    private String getInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private String getOptionalInput(String prompt, String currentValue) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? currentValue : input;
    }

    private void validateUsername(String username) throws UsernameException {
        if (username == null || username.isEmpty()) {
            throw new UsernameException("Username cannot be empty.");
        }
        if (username.length() < 3 || username.length() > 15) {
            throw new UsernameException("Username must be between 3 and 15 characters.");
        }
        if (!username.matches("^[a-zA-Z0-9]*$")) {
            throw new UsernameException("Username can only contain alphanumeric characters.");
        }
    }

    private void validatePassword(String password) throws PasswordException {
        if (password == null || password.isEmpty()) {
            throw new PasswordException("Password cannot be empty.");
        }
        if (password.length() < 8) {
            throw new PasswordException("Password must be at least 8 characters long.");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new PasswordException("Password must contain at least one uppercase letter.");
        }
        if (!password.matches(".*[a-z].*")) {
            throw new PasswordException("Password must contain at least one lowercase letter.");
        }
        if (!password.matches(".*[0-9].*")) {
            throw new PasswordException("Password must contain at least one digit.");
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            throw new PasswordException("Password must contain at least one special character.");
        }
    }

    private void validateEmail(String email) throws EmailException {
        if (email == null || email.isEmpty()) {
            throw new EmailException("Email cannot be empty.");
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        if (!email.matches(emailRegex)) {
            throw new EmailException("Invalid email format.");
        }
    }

    private void validatePhoneNumber(String phone) throws PhoneNumberException {
        if (phone == null || phone.isEmpty()) {
            throw new PhoneNumberException("Phone number cannot be empty.");
        }
        if (!phone.matches("\\d{10}")) {
            throw new PhoneNumberException("Phone number must be exactly 10 digits.");
        }
    }

    private void validateISBN(String isbn) throws ISBNException {
        if (isbn == null || isbn.isEmpty()) {
            throw new ISBNException("ISBN cannot be empty.");
        }
        String isbnRegex = "^(978|979)\\d{10}$"; 
        if (!isbn.matches(isbnRegex)) {
            throw new ISBNException("Invalid ISBN format. It must be 13 digits long and start with 978 or 979.");
        }
    }

}
