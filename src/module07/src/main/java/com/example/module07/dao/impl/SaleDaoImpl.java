package com.example.module07.dao.impl;

import com.example.module07.config.DatabaseConnection;
import com.example.module07.dao.SaleDao;
import com.example.module07.model.Book;
import com.example.module07.model.Customer;
import com.example.module07.model.Sale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class SaleDaoImpl implements SaleDao {

    private static final String SELECT_ALL =
            "SELECT s.sale_id, s.sale_date, s.quantity, " +
                    "b.book_id, b.title, b.author, b.price, b.stock, " +
                    "c.customer_id, c.name, c.email, c.phone " +
                    "FROM sales s " +
                    "JOIN books b ON s.book_id = b.book_id " +
                    "JOIN customers c ON s.customer_id = c.customer_id " +
                    "ORDER BY s.sale_id";

    @Override
    public void addSale(Sale sale) {
        String insertSql = "INSERT INTO sales (sale_date, book_id, customer_id, quantity, total_price) " +
                "VALUES (?, ?, ?, ?, ?)";
        String stockSql = "UPDATE books SET stock = stock - ? WHERE book_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertSql);
                 PreparedStatement psStock = conn.prepareStatement(stockSql)) {

                ps.setDate(1, Date.valueOf(sale.getSaleDate()));
                ps.setString(2, sale.getBook().getBookId());
                ps.setInt(3, sale.getCustomer().getCustomerId());
                ps.setInt(4, sale.getQuantity());
                ps.setDouble(5, sale.getTotalPrice());
                ps.executeUpdate();

                psStock.setInt(1, sale.getQuantity());
                psStock.setString(2, sale.getBook().getBookId());
                psStock.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add sale: " + e.getMessage(), e);
        }
    }

    @Override
    public ObservableList<Sale> findAllSales() {
        ObservableList<Sale> sales = FXCollections.observableArrayList();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Book book = new Book(
                        rs.getString("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getDouble("price"),
                        rs.getInt("stock"));

                // SESUAIKAN urutan parameter dengan konstruktor Customer kamu
                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"));

                sales.add(new Sale(
                        rs.getInt("sale_id"),
                        rs.getDate("sale_date").toLocalDate(),
                        book,
                        customer,
                        rs.getInt("quantity")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load sales: " + e.getMessage(), e);
        }
        return sales;
    }

    @Override
    public void updateSale(Sale sale) {
        String sql = "UPDATE sales SET sale_date = ?, book_id = ?, customer_id = ?, " +
                "quantity = ?, total_price = ? WHERE sale_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(sale.getSaleDate()));
            ps.setString(2, sale.getBook().getBookId());
            ps.setInt(3, sale.getCustomer().getCustomerId());
            ps.setInt(4, sale.getQuantity());
            ps.setDouble(5, sale.getTotalPrice());
            ps.setInt(6, sale.getSaleId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update sale: " + e.getMessage(), e);
        }
    }

    @Override
    public void deleteSale(int saleId) {
        String sql = "DELETE FROM sales WHERE sale_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, saleId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete sale: " + e.getMessage(), e);
        }
    }
}