package com.minilojapix.mini_loja_pix.payment;

public record PixPayment(
        String tradeNo,
        String qrCode,
        String qrCodeImg,
        String payUrl,
        String status
) {
}
