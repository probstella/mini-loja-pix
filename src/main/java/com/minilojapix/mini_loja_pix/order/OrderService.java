package com.minilojapix.mini_loja_pix.order;

import com.minilojapix.mini_loja_pix.product.Product;
import com.minilojapix.mini_loja_pix.product.ProductRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(CustomerOrderRepository orderRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CustomerOrder create(CreateOrderRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Produto não encontrado"));
        CustomerOrder order = new CustomerOrder(product, request.quantity(),
                request.customerName(), request.customerEmail(), request.customerCpf());
        return orderRepository.save(order);
    }

    public List<CustomerOrder> list() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public CustomerOrder get(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido não encontrado"));
    }
}
