package com.rabbitadmin.app.messaging.bandeja;

import java.time.LocalDateTime;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

import org.springframework.stereotype.Component;

/** Guarda en memoria lo ultimo que procesaron los consumidores de RabbitMQ, para poder mostrarlo en el front. */
@Component
public class BandejaMensajes {

    private static final int MAX = 100;

    public record Notificacion(Long pedidoId, String clienteEmail, String mensaje, LocalDateTime ocurridoEn) {}

    public record TicketCocina(Long pedidoId, Long localId, String texto, LocalDateTime ocurridoEn) {}

    private final Deque<Notificacion> notificaciones = new ConcurrentLinkedDeque<>();
    private final Deque<TicketCocina> tickets = new ConcurrentLinkedDeque<>();

    public void agregar(Notificacion n) {
        notificaciones.addFirst(n);
        while (notificaciones.size() > MAX) {
            notificaciones.pollLast();
        }
    }

    public void agregar(TicketCocina t) {
        tickets.addFirst(t);
        while (tickets.size() > MAX) {
            tickets.pollLast();
        }
    }

    public List<Notificacion> notificacionesDe(String email) {
        return notificaciones.stream()
                .filter(n -> n.clienteEmail() != null && n.clienteEmail().equalsIgnoreCase(email))
                .toList();
    }

    public List<TicketCocina> ticketsDe(Long localId) {
        return tickets.stream()
                .filter(t -> localId != null && localId.equals(t.localId()))
                .toList();
    }
}