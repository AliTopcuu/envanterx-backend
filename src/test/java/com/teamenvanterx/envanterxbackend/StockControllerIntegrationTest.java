package com.teamenvanterx.envanterxbackend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teamenvanterx.envanterxbackend.dto.StockRequest;
import com.teamenvanterx.envanterxbackend.model.Product;
import com.teamenvanterx.envanterxbackend.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StockControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Product product;

    @BeforeEach
    void setup() {
        productRepository.deleteAll();
        product = new Product();
        product.setName("Integration Product");
        product.setStockQuantity(100);
        product.setUnitCost(5);
        product.setAlertThreshold(10);
        product = productRepository.save(product);
    }

    @Test
    @WithMockUser(roles = {"ADMIN"})
    void purchaseAndFetchMovementsShouldIncludeCounterparty() throws Exception {
        StockRequest request = new StockRequest();
        request.setProductId(product.getId());
        request.setQuantity(10);
        request.setCounterparty("Integration Supplier");
        request.setNote("Test note");

        mockMvc.perform(
                post("/api/stock/purchase")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request))
        ).andExpect(status().isOk());

        String response = mockMvc.perform(
                get("/api/reports/movements")
                    .param("days", "5")
                    .accept(MediaType.APPLICATION_JSON)
        ).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        assertThat(response).contains("Integration Supplier");
        assertThat(response).contains("Test note");
    }
}

