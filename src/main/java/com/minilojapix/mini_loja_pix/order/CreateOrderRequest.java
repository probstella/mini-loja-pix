package com.minilojapix.mini_loja_pix.order;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateOrderRequest(
        @NotNull Long productId,
        @Min(1) @Max(10) int quantity,
        @NotBlank String customerName,
        @NotBlank @Email String customerEmail,
        @NotBlank @Pattern(regexp = "\\d{11}", message = "CPF deve ter 11 dígitos numéricos") String customerCpf
) {
}
