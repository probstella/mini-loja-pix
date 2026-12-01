package com.minilojapix.mini_loja_pix.order;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.minilojapix.mini_loja_pix.product.Product;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CustomerOrderTest {

    @Test
    void calculaTotalPelaQuantidadeEIniciaPendente() {
        Product product = new Product("Camiseta Java", "Camiseta", new BigDecimal("69.90"));

        CustomerOrder order = new CustomerOrder(product, 3, "Maria Teste", "maria@teste.com", "12345678909");

        assertEquals(new BigDecimal("209.70"), order.getTotalAmount());
        assertEquals(OrderStatus.PENDING, order.getStatus());
    }
}
