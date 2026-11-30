package com.minilojapix.mini_loja_pix.product;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ProductSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    public ProductSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (productRepository.count() > 0) {
            return;
        }
        productRepository.saveAll(List.of(
            new Product("Caneca Dev", "Caneca de cerâmica para o café do código", new BigDecimal("39.90")),
            new Product("Camiseta Java", "Camiseta 100% algodão com estampa Java", new BigDecimal("69.90")),
            new Product("Kit de Adesivos", "10 adesivos para decorar o notebook", new BigDecimal("19.90")),
            new Product("Mousepad Gamer", "Mousepad grande antiderrapante", new BigDecimal("49.90"))
        ));
    }
}
