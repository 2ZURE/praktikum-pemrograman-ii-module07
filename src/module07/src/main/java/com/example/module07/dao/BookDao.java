package com.example.module07.dao;

import com.example.module07.model.Book;
import javafx.collections.ObservableList;

public interface BookDao {
    void addBook(Book book);
    ObservableList<Book> findAllBooks();
    void updateBook(Book book);
    void deleteBook(String id);
}
