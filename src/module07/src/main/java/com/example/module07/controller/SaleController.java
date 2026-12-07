package com.example.module07.controller;

import com.example.module07.model.Book;
import com.example.module07.model.Customer;
import com.example.module07.model.Sale;
import com.example.module07.service.BookService;
import com.example.module07.service.CustomerService;
import com.example.module07.service.SaleService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDate;

public class SaleController {

    @FXML private ComboBox<Book> bookComboBox;
    @FXML private ComboBox<Customer> customerComboBox;
    @FXML private DatePicker saleDatePicker;
    @FXML private TextField quantityField;
    @FXML private Label totalPriceLabel;

    @FXML private TableView<Sale> saleTable;
    @FXML private TableColumn<Sale, LocalDate> saleDateColumn;
    @FXML private TableColumn<Sale, String> bookColumn;
    @FXML private TableColumn<Sale, String> customerColumn;
    @FXML private TableColumn<Sale, Integer> quantityColumn;
    @FXML private TableColumn<Sale, Double> totalPriceColumn;

    private final SaleService saleService = new SaleService();
    private final BookService bookService = new BookService();
    private final CustomerService customerService = new CustomerService();

    @FXML
    public void initialize() {
        StringConverter<Book> bookConverter = new StringConverter<>() {
            @Override public String toString(Book b) { return b == null ? "" : b.getTitle() + " (stock: " + b.getStock() + ")"; }
            @Override public Book fromString(String s) { return null; }
        };
        bookComboBox.setConverter(bookConverter);

        customerComboBox.setConverter(new StringConverter<>() {
            @Override public String toString(Customer c) { return c == null ? "" : c.getName(); }
            @Override public Customer fromString(String s) { return null; }
        });

        saleDateColumn.setCellValueFactory(new PropertyValueFactory<>("saleDate"));
        bookColumn.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        customerColumn.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        totalPriceColumn.setCellValueFactory(new PropertyValueFactory<>("totalPrice"));

        saleTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, selectedSale) -> {
                    if (selectedSale != null) {
                        bookComboBox.setValue(findBookById(selectedSale.getBook().getBookId()));
                        customerComboBox.setValue(findCustomerById(selectedSale.getCustomer().getCustomerId()));
                        saleDatePicker.setValue(selectedSale.getSaleDate());
                        quantityField.setText(String.valueOf(selectedSale.getQuantity()));
                    }
                });

        bookComboBox.valueProperty().addListener((obs, o, n) -> updateTotalPrice());
        quantityField.textProperty().addListener((obs, o, n) -> updateTotalPrice());

        saleDatePicker.setValue(LocalDate.now());
        loadComboBoxes();
        loadSales();
    }

    private void loadSales() {
        saleTable.setItems(saleService.findAllSales());
    }

    private void loadComboBoxes() {
        bookComboBox.setItems(bookService.findAllBooks());
        customerComboBox.setItems(customerService.findAllCustomers());
    }

    private Book findBookById(String id) {
        return bookComboBox.getItems().stream()
                .filter(b -> b.getBookId().equals(id)).findFirst().orElse(null);
    }

    private Customer findCustomerById(int id) {
        return customerComboBox.getItems().stream()
                .filter(c -> c.getCustomerId() == id)
                .findFirst()
                .orElse(null);
    }

    private void updateTotalPrice() {
        Book book = bookComboBox.getValue();
        try {
            int qty = Integer.parseInt(quantityField.getText().trim());
            totalPriceLabel.setText(book == null ? "0.0" : String.valueOf(book.getPrice() * qty));
        } catch (NumberFormatException e) {
            totalPriceLabel.setText("0.0");
        }
    }

    private void clearFields() {
        bookComboBox.setValue(null);
        customerComboBox.setValue(null);
        saleDatePicker.setValue(LocalDate.now());
        quantityField.clear();
        totalPriceLabel.setText("0.0");
        saleTable.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleAddSale() {
        Book book = bookComboBox.getValue();
        Customer customer = customerComboBox.getValue();
        if (book == null || customer == null) {
            showAlert("Validation Error", "Please select a book and a customer.");
            return;
        }
        if (quantityField.getText().isBlank()) {
            showAlert("Validation Error", "Quantity must be filled.");
            return;
        }

        try {
            Sale sale = new Sale(
                    saleDatePicker.getValue(),
                    book,
                    customer,
                    Integer.parseInt(quantityField.getText().trim()));
            saleService.addSale(sale);

            loadComboBoxes();
            loadSales();
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Quantity must be a number.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        } catch (RuntimeException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleEditSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to edit.");
            return;
        }

        Book book = bookComboBox.getValue();
        Customer customer = customerComboBox.getValue();
        if (book == null || customer == null) {
            showAlert("Validation Error", "Please select a book and a customer.");
            return;
        }

        try {
            Sale updated = new Sale(
                    selected.getSaleId(),
                    saleDatePicker.getValue(),
                    book,
                    customer,
                    Integer.parseInt(quantityField.getText().trim()));
            saleService.updateSale(updated);

            loadSales();
            clearFields();
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Quantity must be a number.");
        } catch (IllegalArgumentException e) {
            showAlert("Validation Error", e.getMessage());
        } catch (RuntimeException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteSale() {
        Sale selected = saleTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a sale from the table to delete.");
            return;
        }

        try {
            saleService.deleteSale(selected.getSaleId());
            loadSales();
            clearFields();
        } catch (RuntimeException e) {
            showAlert("Database Error", e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        clearFields();
    }
    public void refreshData() {
        loadComboBoxes();
        loadSales();
    }
}