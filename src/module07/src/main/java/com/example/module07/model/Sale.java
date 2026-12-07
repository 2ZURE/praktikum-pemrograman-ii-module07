package com.example.module07.model;

import java.time.LocalDate;

public class Sale {
    private int saleId;
    private LocalDate saleDate;
    private Book book;
    private Customer customer;
    private int quantity;
    private double totalPrice;

    public Sale(LocalDate saleDate, Book book, Customer customer, int quantity) {
        this(0, saleDate, book, customer, quantity);
    }

    public Sale(int saleId, LocalDate saleDate, Book book, Customer customer, int quantity) {
        this.saleId = saleId;
        this.saleDate = saleDate;
        this.book = book;
        this.customer = customer;
        this.quantity = quantity;
        calculateTotalPrice();
    }

    private void calculateTotalPrice() {
        this.totalPrice = book.getPrice() * quantity;
    }

    public int getSaleId() { return saleId; }
    public void setSaleId(int saleId) { this.saleId = saleId; }

    public LocalDate getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDate saleDate) { this.saleDate = saleDate; }

    public Book getBook() { return book; }
    public void setBook(Book book) {
        this.book = book;
        calculateTotalPrice();
    }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateTotalPrice();
    }

    public double getTotalPrice() { return totalPrice; }
    public String getBookTitle() { return book.getTitle(); }
    public String getCustomerName() { return customer.getName(); }
}