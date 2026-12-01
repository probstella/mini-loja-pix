package com.minilojapix.mini_loja_pix.payment;

import com.minilojapix.mini_loja_pix.order.CustomerOrder;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrder(CustomerOrder order);

    Optional<Payment> findByOutTradeNo(String outTradeNo);
}
