package com.example.module07.service;

import com.example.module07.dao.SaleDao;
import com.example.module07.dao.impl.SaleDaoImpl;
import com.example.module07.model.Sale;
import javafx.collections.ObservableList;

public class SaleService {
    private final SaleDao saleDao = new SaleDaoImpl();

    public void addSale(Sale sale) {
        validateSale(sale);
        if (sale.getQuantity() > sale.getBook().getStock()) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Available: " + sale.getBook().getStock());
        }
        saleDao.addSale(sale);
    }

    public ObservableList<Sale> findAllSales() {
        return saleDao.findAllSales();
    }

    public void updateSale(Sale sale) {
        validateSale(sale);
        saleDao.updateSale(sale);
    }

    public void deleteSale(int saleId) {
        saleDao.deleteSale(saleId);
    }

    private void validateSale(Sale sale) {
        if (sale.getSaleDate() == null) {
            throw new IllegalArgumentException("Sale date must be filled.");
        }
        if (sale.getBook() == null) {
            throw new IllegalArgumentException("Please select a book.");
        }
        if (sale.getCustomer() == null) {
            throw new IllegalArgumentException("Please select a customer.");
        }
        if (sale.getQuantity() <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0.");
        }
    }
}