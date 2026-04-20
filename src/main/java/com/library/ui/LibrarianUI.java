package com.library.ui;

import com.library.services.BookServices;
import com.library.services.BorrowServices;
import com.library.services.FineServices;
import com.library.services.NotificationService;
import com.library.services.ReservationServices;
import com.library.modules.Notification;
import com.library.modules.Borrow;
import com.library.exceptions.ISBNException;
import com.library.modules.Book;
import com.library.modules.Fine;
import com.library.modules.Reservation;

import java.sql.Connection;
import java.util.Scanner;
import java.time.LocalDate;
import java.util.InputMismatchException;
import java.util.List;

public class LibrarianUI {
	private final BookServices bookServices;
	private final BorrowServices borrowServices;
	private final FineServices fineServices;
	private final NotificationService notificationService;
	private final ReservationServices reservationServices;
	private final Scanner scanner;

	public LibrarianUI(Connection connection) {
		this.bookServices = new BookServices(connection);
		this.borrowServices = new BorrowServices(connection);
		this.fineServices = new FineServices(connection);
		this.notificationService = new NotificationService(connection);
		this.reservationServices = new ReservationServices(connection);
		this.scanner = new Scanner(System.in);
	}

	public void displayLibrarianMenu() {
		start(); 
	}

	public void start() {
		while (true) {
			System.out.println("\n\t\t+---------------------------------------+");
			System.out.println("\t\t|            Librarian Menu             |");
			System.out.println("\t\t+---------------------------------------+");
			System.out.println("\t\t| 1. Manage Books                       |");
			System.out.println("\t\t| 2. Manage Reservations                |");
			System.out.println("\t\t| 3. Manage Borrow request & Issue books|");
			System.out.println("\t\t| 4. Manage Fines                       |");
			System.out.println("\t\t| 5. Manage Notification                |");
			System.out.println("\t\t| 6. Logout                             |");
			System.out.println("\t\t+---------------------------------------+\n");


			System.out.print("\nChoose an option: ");
			int choice = scanner.nextInt();
			scanner.nextLine();

			switch (choice) {
			case 1:
				manageBooks();
				break;
			case 2:
				manageReservations();
				break;
			case 3:
				manageBorrowAndIssueBooks();
				break;
			case 4:
				manageFines();
				break;
			case 5:
				manageNotification();
				break;
			case 6:
				return;
			default:
				System.out.println("Invalid choice.");
			}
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
	
	 public void manageBorrowAndIssueBooks() {
		 
		 	System.out.println("\n\t\t+---------------------------------------+");
			System.out.println("\t\t|      Manage Borrows & Issue Books     |");
			System.out.println("\t\t+---------------------------------------+");
			System.out.println("\t\t| 1. View Borrow Requests               |");
			System.out.println("\t\t| 2. Issue Book to Member               |");
			System.out.println("\t\t| 3. Back                               |");
			System.out.println("\t\t+---------------------------------------+\n");
	       
	        int choice = getPositiveIntInput("Select an option: ");
	        
	        switch (choice) {
	            case 1:
	                viewBorrowRequests();
	                break;
	            case 2:
	                issueBookToMember();
	                break;
	            case 3:
	                break;
	            default:
	                System.out.println("Invalid choice. Please try again.");
	        }
	    }

	    // View borrow requests by user ID
	    private void viewBorrowRequests() {
	        int userId = getPositiveIntInput("Enter the User ID to view borrow requests: ");
	        List<Borrow> borrows = borrowServices.getBorrowedBooksByUserId(userId);

	        if (borrows.isEmpty()) {
	            System.out.println("No pending borrow requests for this user.");
	        } else {
	            System.out.println("Pending Borrow Requests:");
	            for (Borrow borrow : borrows) {
	                System.out.println("Borrow ID: " + borrow.getId() + ", Book ID: " + borrow.getBookId() +
	                        ", Borrow Date: " + borrow.getBorrowDate() +
	                        ", Return Date: " + (borrow.getReturnDate() != null ? borrow.getReturnDate() : "N/A"));
	            }
	        }
	    }

	    private void issueBookToMember() {
	        int bookId = getPositiveIntInput("Enter the Book ID to issue: ");
	        int userId = getPositiveIntInput("Enter the User ID to issue the book : ");

	        boolean issued = borrowServices.issueBookBasedOnReservation(bookId, userId);
	        if (issued) {
	            System.out.println("Book issued successfully to User ID: " + userId);
	        } else {
	            System.out.println("Failed to issue the book. Please check reservations or availability.");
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

	/*private void issueBooks() {
		System.out.print("\nEnter User ID: ");
		int userId = scanner.nextInt();

		System.out.print("Enter Book ID: ");
		int bookId = scanner.nextInt();

		if (!bookServices.isBookAvailable(bookId)) {
			System.out.println("\nBook is not available for borrowing.");
			return;
		}

		if (!borrowServices.issueBookBasedOnReservation(bookId, userId)) {
			System.out.println("\nNo reservation found for this book by User ID: " + userId);
			return;
		}

		bookServices.updateBookAvailability(bookId, false);
		System.out.println("\nBook successfully issued to User ID: " + userId);
	}*/

	private void manageFines() {
		System.out.println("\n\t\t+---------------------------------------+");
		System.out.println("\t\t|             Manage Fines              |");
		System.out.println("\t\t+---------------------------------------+");
		System.out.println("\t\t| 1. View All Fines                     |");
		System.out.println("\t\t| 2. View Fines by User ID              |");
		System.out.println("\t\t| 3. Back                               |");
		System.out.println("\t\t+---------------------------------------+\n");

		System.out.print("\nChoose an option: ");
		int choice = scanner.nextInt();
		scanner.nextLine(); 

		switch (choice) {
		case 1:
			List<Fine> allFines = fineServices.getAllFines();
			if (allFines.isEmpty()) {
				System.out.println("No fines found.");
			} else {
				for (Fine fine : allFines) {
					System.out.println(fine); 
				}
			}
			break;

		case 2:
			System.out.print("Enter User ID: ");
			int userId = scanner.nextInt();
			scanner.nextLine();
			List<Fine> userFines = fineServices.getFinesByUserId(userId);
			if (userFines.isEmpty()) {
				System.out.println("No fines found for User ID: " + userId);
			} else {
				for (Fine fine : userFines) {
					System.out.println(fine); 
				}
			}
			break;
		case 3:
			return;

		default:
			System.out.println("Invalid choice.");
		}
	}

	private void manageNotification() {
	    System.out.println("\n\t\t+---------------------------------------+");
	    System.out.println("\t\t|             Manage Notifications      |");
	    System.out.println("\t\t+---------------------------------------+");
	    System.out.println("\t\t| 1. View All Notifications             |");
	    System.out.println("\t\t| 2. View Notifications by User ID      |");
	    System.out.println("\t\t| 3. Delete Notification                |");
	    System.out.println("\t\t| 4. Back                               |");
	    System.out.println("\t\t+---------------------------------------+\n");

	    int choice = getPositiveIntInput("Choose an option: ");
	    switch (choice) {
	        case 1:
	            viewAllNotifications();
	            break;
	        case 2:
	            viewNotificationsByUserId();
	            break;
	        case 3:
	            deleteNotification();
	            break;
	        case 4:
	            return;
	        default:
	            System.out.println("Invalid choice. Please try again.");
	    }
	}

	private void viewAllNotifications() {
	    List<Notification> allNotifications = notificationService.getAllNotifications();
	    if (allNotifications.isEmpty()) {
	        System.out.println("No notifications found.");
	    } else {
	        for (Notification notification : allNotifications) {
	            System.out.println(notification);
	        }
	    }
	}

	private void viewNotificationsByUserId() {
	    int userId = getPositiveIntInput("Enter User ID: ");
	    List<Notification> userNotifications = notificationService.getNotificationsByUserId(userId);
	    if (userNotifications.isEmpty()) {
	        System.out.println("No notifications found for User ID: " + userId);
	    } else {
	        for (Notification notification : userNotifications) {
	            System.out.println(notification);
	        }
	    }
	}

	private void deleteNotification() {
	    int notificationId = getPositiveIntInput("Enter Notification ID to delete: ");
	    boolean isDeleted = notificationService.deleteNotification(notificationId); // Now correctly captures the boolean return value
	    if (isDeleted) {
	        System.out.println("Notification deleted successfully.");
	    } else {
	        System.out.println("Failed to delete notification. Please check the ID and try again.");
	    }
	}



	public void manageReservations() {
		while (true) {
			System.out.println("\n\t\t+---------------------------------------+");
			System.out.println("\t\t|          Manage Reservations          |");
			System.out.println("\t\t+---------------------------------------+");
			System.out.println("\t\t| 1. View All Reservations              |");
			System.out.println("\t\t| 2. Update Reservation                 |");
			System.out.println("\t\t| 3. Cancel Reservation                 |");
			System.out.println("\t\t| 4. Reserve Book for User              |");
			System.out.println("\t\t| 5. Back                               |");
			System.out.println("\t\t+---------------------------------------+\n");

			int choice = getPositiveIntInput("Choose an option: ");
			if (choice == -1) continue; // Repeat if input was invalid

			switch (choice) {
			case 1:
				List<Reservation> reservations = reservationServices.getAllReservations();
				for (Reservation reservation : reservations) {
					System.out.println(reservation);
				}
				break;
			case 2:
				updateReservation();
				break;
			case 3:
				cancelReservation();
				break;
			case 4:
				reserveBookForUser();
				break;
			case 5:
				return; // Back to the main menu
			default:
				System.out.println("Invalid choice. Please try again.");
			}
		}
	}

	public void updateReservation() {
		System.out.print("Enter reservation ID to update: ");
		int reservationId = scanner.nextInt();
		System.out.print("Enter new reservation date (yyyy-MM-dd): ");
		LocalDate newDate = LocalDate.parse(scanner.next());

		if (reservationServices.updateReservationDate(reservationId, newDate)) {
			System.out.println("Reservation updated successfully.");
		} else {
			System.out.println("Failed to update reservation.");
		}
	}

	public void cancelReservation() {
		System.out.print("Enter reservation ID to cancel: ");
		int reservationId = scanner.nextInt();

		if (reservationServices.cancelReservation(reservationId)) {
			System.out.println("Reservation cancelled.");
		} else {
			System.out.println("Failed to cancel reservation.");
		}
	}

	public void reserveBookForUser() {
		System.out.print("Enter book ID to reserve: ");
		int bookId = scanner.nextInt();
		System.out.print("Enter user ID: ");
		int userId = scanner.nextInt();

		if (reservationServices.isBookAlreadyReserved(bookId)) {
			System.out.println("Book is already reserved.");
		} else {
			Reservation reservation = new Reservation(userId, bookId);
			if (reservationServices.addReservation(reservation)) {
				reservationServices.notifyMember(reservation);
				System.out.println("Book reserved and member notified.");
			} else {
				System.out.println("Failed to reserve the book.");
			}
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
