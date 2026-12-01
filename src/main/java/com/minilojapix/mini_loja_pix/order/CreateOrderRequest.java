package com.minilojapix.mini_loja_pix.order;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record CreateOrderRequest(
        @NotNull(message = "Produto é obrigatório") Long productId,
        @Min(value = 1, message = "Quantidade mínima é 1")
        @Max(value = 10, message = "Quantidade máxima é 10") int quantity,
        @NotBlank(message = "Nome é obrigatório") String customerName,
        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido") String customerEmail,
        @NotBlank(message = "CPF é obrigatório")
        @Pattern(regexp = "\\d{11}", message = "CPF deve ter 11 dígitos numéricos") String customerCpf
) {
}
