package com.minilojapix.mini_loja_pix.order;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class CreateOrderRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void aceitaDadosValidos() {
        var request = new CreateOrderRequest(1L, 1, "Maria Teste", "maria@teste.com", "12345678909");
        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejeitaCpfComMenosDeOnzeDigitos() {
        var request = new CreateOrderRequest(1L, 1, "Maria Teste", "maria@teste.com", "123");
        Set<ConstraintViolation<CreateOrderRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("CPF deve ter 11 dígitos numéricos", violations.iterator().next().getMessage());
    }

    @Test
    void rejeitaQuantidadeZero() {
        var request = new CreateOrderRequest(1L, 0, "Maria Teste", "maria@teste.com", "12345678909");
        Set<ConstraintViolation<CreateOrderRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("Quantidade mínima é 1", violations.iterator().next().getMessage());
    }

    @Test
    void rejeitaEmailInvalido() {
        var request = new CreateOrderRequest(1L, 1, "Maria Teste", "x", "12345678909");
        Set<ConstraintViolation<CreateOrderRequest>> violations = validator.validate(request);
        assertEquals(1, violations.size());
        assertEquals("E-mail inválido", violations.iterator().next().getMessage());
    }
}
