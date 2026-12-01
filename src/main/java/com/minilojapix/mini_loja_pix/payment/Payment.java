package com.minilojapix.mini_loja_pix.payment;

import com.minilojapix.mini_loja_pix.order.CustomerOrder;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "order_id")
    private CustomerOrder order;

    @Column(nullable = false, unique = true)
    private String outTradeNo;

    private String tradeNo;

    @Column(length = 1000)
    private String qrCode;

    @Column(length = 20000)
    private String qrCodeImg;

    @Column(length = 500)
    private String payUrl;

    private String gatewayStatus;

    protected Payment() {
    }

    public Payment(CustomerOrder order, String outTradeNo, PixPayment pix) {
        this.order = order;
        this.outTradeNo = outTradeNo;
        this.tradeNo = pix.tradeNo();
        this.qrCode = pix.qrCode();
        this.qrCodeImg = pix.qrCodeImg();
        this.payUrl = pix.payUrl();
        this.gatewayStatus = pix.status();
    }

    public Long getId() { return id; }
    public CustomerOrder getOrder() { return order; }
    public String getOutTradeNo() { return outTradeNo; }
    public String getTradeNo() { return tradeNo; }
    public String getQrCode() { return qrCode; }
    public String getQrCodeImg() { return qrCodeImg; }
    public String getPayUrl() { return payUrl; }
    public String getGatewayStatus() { return gatewayStatus; }
}
