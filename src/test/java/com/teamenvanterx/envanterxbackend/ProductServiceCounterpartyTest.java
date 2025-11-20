package com.teamenvanterx.envanterxbackend;

import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.model.StockMovement;
import com.teamenvanterx.envanterxbackend.repository.ProductRepository;
import com.teamenvanterx.envanterxbackend.repository.StockMovementRepository;
import com.teamenvanterx.envanterxbackend.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ProductServiceCounterpartyTest {

    @Autowired
    private ProductService productService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockMovementRepository movementRepository;

    @Test
    @Transactional
    void purchaseSavesCounterpartyAndNote() {
        Product product = new Product();
        product.setName("Test Product");
        product.setStockQuantity(0);
        product.setUnitCost(10);
        product.setAlertThreshold(5);
        product = productRepository.save(product);

        productService.purchaseProduct(product.getId(), 5, "Test Supplier", "PO-123");

        List<StockMovement> movements = movementRepository.findAll();
        assertThat(movements).isNotEmpty();
        StockMovement movement = movements.get(0);
        assertThat(movement.getCounterparty()).isEqualTo("Test Supplier");
        assertThat(movement.getNote()).isEqualTo("PO-123");
    }
}

