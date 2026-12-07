package com.example.module07.service;

import com.example.module07.dao.BookDao;
import com.example.module07.dao.impl.BookDaoImpl;
import com.example.module07.model.Book;
import javafx.collections.ObservableList;

public class BookService {
    private final BookDao bookDao = new BookDaoImpl();

    public void addBook(Book book) {
        validateBook(book);
        bookDao.addBook(book);
    }

    public ObservableList<Book> findAllBooks() {
        return bookDao.findAllBooks();
    }

    public void updateBook(Book book) {
        validateBook(book);
        bookDao.updateBook(book);
    }

    public void deleteBook(String bookId) {
        bookDao.deleteBook(bookId);
    }

    private void validateBook(Book book) {
        if (book.getTitle() == null || book.getTitle().isBlank() ||
                book.getAuthor() == null || book.getAuthor().isBlank()) {
            throw new IllegalArgumentException("Title and Author must be filled.");
        }
        if (book.getPrice() <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0.");
        }
        if (book.getStock() < 0) {
            throw new IllegalArgumentException("Stock must not be negative.");
        }
    }
}
