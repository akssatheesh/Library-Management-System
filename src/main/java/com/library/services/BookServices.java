package com.library.services;

import com.library.dao.BookDAO;
import com.library.modules.Book;

import java.sql.Connection;
import java.util.List;

public class BookServices {
    private final BookDAO bookDAO;

    public BookServices(Connection connection) {
        this.bookDAO = new BookDAO(connection);
    }

    public void addBook(Book book) {
        bookDAO.addBook(book);
    }

    public List<Book> getAllBooks() {
        return bookDAO.getAllBooks();
    }

    public Book getBookById(int bookId) {
        return bookDAO.getBookById(bookId);
    }

    public void updateBook(Book book) {
        bookDAO.updateBook(book);
    }

    public void deleteBook(int bookId) {
        bookDAO.deleteBook(bookId);
    }
    
    public List<Book> searchBooksByKeyword(String keyword) {
        return bookDAO.searchBooksByKeyword(keyword);
    }
    
    public boolean isBookAvailable(int bookId) {
        Book book = getBookById(bookId);
        return book != null && "available".equalsIgnoreCase(book.getStatus());
    }

    public void updateBookAvailability(int bookId, boolean available) {
        Book book = getBookById(bookId);
        if (book != null) {
            book.setStatus(available ? "available" : "unavailable");
            updateBook(book);
        }
    }
}
