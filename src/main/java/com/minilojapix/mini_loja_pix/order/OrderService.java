package com.minilojapix.mini_loja_pix.order;

import com.minilojapix.mini_loja_pix.payment.PagsmileClient;
import com.minilojapix.mini_loja_pix.payment.Payment;
import com.minilojapix.mini_loja_pix.payment.PaymentRepository;
import com.minilojapix.mini_loja_pix.payment.PixPayment;
import com.minilojapix.mini_loja_pix.product.Product;
import com.minilojapix.mini_loja_pix.product.ProductRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    public record OrderWithPayment(CustomerOrder order, Payment payment) {
    }

    private final CustomerOrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final PagsmileClient pagsmileClient;

    public OrderService(CustomerOrderRepository orderRepository,
                        ProductRepository productRepository,
                        PaymentRepository paymentRepository,
                        PagsmileClient pagsmileClient) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.paymentRepository = paymentRepository;
        this.pagsmileClient = pagsmileClient;
    }

    public OrderWithPayment create(CreateOrderRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Produto não encontrado"));

        CustomerOrder order = orderRepository.save(new CustomerOrder(product,
                request.quantity(), request.customerName(),
                request.customerEmail(), request.customerCpf()));

        String outTradeNo = "mlp-" + order.getId() + "-"
                + UUID.randomUUID().toString().replace("-", "").substring(0, 12);

        try {
            PixPayment pix = pagsmileClient.createPixPayment(outTradeNo,
                    order.getTotalAmount(), product.getName(), "buyer-" + order.getId());
            Payment payment = paymentRepository.save(new Payment(order, outTradeNo, pix));
            return new OrderWithPayment(order, payment);
        } catch (ResponseStatusException e) {
            order.setStatus(OrderStatus.FAILED);
            orderRepository.save(order);
            throw e;
        }
    }

    public List<CustomerOrder> list() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public CustomerOrder get(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pedido não encontrado"));
    }

    public Payment findPayment(CustomerOrder order) {
        return paymentRepository.findByOrder(order).orElse(null);
    }
}
