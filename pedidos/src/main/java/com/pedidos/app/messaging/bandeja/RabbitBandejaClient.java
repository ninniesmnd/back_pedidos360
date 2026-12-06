package com.pedidos.app.messaging.bandeja;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/** Consulta a rabbit-admin lo que procesaron los consumidores de RabbitMQ (notificaciones y tickets). */
@Slf4j
@Component
public class RabbitBandejaClient {

    public record NotificacionDto(Long pedidoId, String clienteEmail, String mensaje, LocalDateTime ocurridoEn) {}

    public record TicketCocinaDto(Long pedidoId, Long localId, String texto, LocalDateTime ocurridoEn) {}

    private final RestClient restClient;

    public RabbitBandejaClient(@Value("${app.rabbit-admin.url:http://localhost:8082}") String rabbitAdminUrl,
                               @Value("${app.internal.api-key:dev-internal-key}") String apiKey) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(3));
        this.restClient = RestClient.builder()
                .baseUrl(rabbitAdminUrl)
                .defaultHeader("X-Internal-Key", apiKey)
                .requestFactory(factory)
                .build();
    }

    public List<NotificacionDto> notificaciones(String email) {
        try {
            List<NotificacionDto> r = restClient.get()
                    .uri(u -> u.path("/api/eventos/bandeja/notificaciones").queryParam("email", email).build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<NotificacionDto>>() {});
            return r != null ? r : List.of();
        } catch (Exception ex) {
            log.error("No se pudieron consultar las notificaciones en rabbit-admin: {}", ex.getMessage());
            return List.of();
        }
    }

    public List<TicketCocinaDto> tickets(Long localId) {
        try {
            List<TicketCocinaDto> r = restClient.get()
                    .uri(u -> u.path("/api/eventos/bandeja/tickets").queryParam("localId", localId).build())
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<TicketCocinaDto>>() {});
            return r != null ? r : List.of();
        } catch (Exception ex) {
            log.error("No se pudieron consultar los tickets en rabbit-admin: {}", ex.getMessage());
            return List.of();
        }
    }
}