package com.minilojapix.mini_loja_pix.payment;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PagsmileClient {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PagsmileClient.class);

    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RestClient restClient;
    private final String appId;
    private final String notifyUrl;

    public PagsmileClient(@Value("${pagsmile.base-url}") String baseUrl,
                          @Value("${pagsmile.app-id}") String appId,
                          @Value("${pagsmile.security-key}") String securityKey,
                          @Value("${pagsmile.notify-url}") String notifyUrl) {
        this.appId = appId;
        this.notifyUrl = notifyUrl;
        String credentials = appId + ":" + securityKey;
        String basic = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Basic " + basic)
                .build();
    }

    public PixPayment createPixPayment(String outTradeNo, BigDecimal amount,
                                       String subject, String buyerId) {
        if (appId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Gateway de pagamento não configurado");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("app_id", appId);
        body.put("method", "PIX");
        body.put("out_trade_no", outTradeNo);
        body.put("order_amount", amount.setScale(2).toPlainString());
        body.put("order_currency", "BRL");
        body.put("subject", subject);
        body.put("notify_url", notifyUrl);
        body.put("buyer_id", buyerId);
        body.put("timestamp", LocalDateTime.now(ZoneId.of("America/Sao_Paulo"))
                .format(TIMESTAMP));

        Map<?, ?> response;
        try {
            response = restClient.post()
                    .uri("/trade/pay")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(Map.class);
        } catch (RestClientException e) {
            log.error("Erro ao chamar a Pagsmile: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "Falha ao comunicar com o gateway de pagamento");
        }

        log.info("Resposta da Pagsmile: code={}, sub_msg={}", response == null ? null : response.get("code"), response == null ? null : response.get("sub_msg"));
        if (response == null || !"10000".equals(String.valueOf(response.get("code")))) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "O gateway recusou a criação do pagamento");
        }

        return new PixPayment(
                text(response, "trade_no"),
                text(response, "qr_code"),
                text(response, "qr_code_img"),
                text(response, "pay_url"),
                text(response, "trade_status"));
    }

    private static String text(Map<?, ?> map, String key) {
        Object value = map.get(key);
        return value == null ? null : value.toString();
    }
}
