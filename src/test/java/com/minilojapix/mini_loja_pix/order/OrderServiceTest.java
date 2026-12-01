package com.minilojapix.mini_loja_pix.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.minilojapix.mini_loja_pix.payment.PagsmileClient;
import com.minilojapix.mini_loja_pix.payment.Payment;
import com.minilojapix.mini_loja_pix.payment.PaymentRepository;
import com.minilojapix.mini_loja_pix.payment.PixPayment;
import com.minilojapix.mini_loja_pix.product.Product;
import com.minilojapix.mini_loja_pix.product.ProductRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private CustomerOrderRepository orderRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private PagsmileClient pagsmileClient;

    @InjectMocks
    private OrderService orderService;

    private final Product product =
            new Product("Caneca Dev", "Caneca de cerâmica", new BigDecimal("39.90"));

    private CreateOrderRequest request() {
        return new CreateOrderRequest(1L, 2, "Maria Teste", "maria@teste.com", "12345678909");
    }

    @Test
    void criaPedidoPendenteComPixQuandoTudoDaCerto() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(i -> i.getArgument(0));
        when(pagsmileClient.createPixPayment(anyString(), any(BigDecimal.class), anyString(), anyString()))
                .thenReturn(new PixPayment("T1", "qr-code", "qr-img", "http://pay", "PROCESSING"));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(i -> i.getArgument(0));

        OrderService.OrderWithPayment result = orderService.create(request());

        assertEquals(OrderStatus.PENDING, result.order().getStatus());
        assertEquals(new BigDecimal("79.80"), result.order().getTotalAmount());
        assertEquals("qr-code", result.payment().getQrCode());
    }

    @Test
    void retorna404QuandoProdutoNaoExiste() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> orderService.create(request()));

        assertEquals(404, ex.getStatusCode().value());
        verifyNoInteractions(pagsmileClient, paymentRepository);
    }

    @Test
    void marcaPedidoComoFalhouQuandoOGatewayFalha() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(orderRepository.save(any(CustomerOrder.class))).thenAnswer(i -> i.getArgument(0));
        when(pagsmileClient.createPixPayment(anyString(), any(BigDecimal.class), anyString(), anyString()))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Falha no gateway"));

        assertThrows(ResponseStatusException.class, () -> orderService.create(request()));

        ArgumentCaptor<CustomerOrder> captor = ArgumentCaptor.forClass(CustomerOrder.class);
        verify(orderRepository, times(2)).save(captor.capture());
        assertEquals(OrderStatus.FAILED, captor.getAllValues().get(1).getStatus());
    }
}
