package com.rabbitadmin.app.messaging.cocina;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.rabbitadmin.app.messaging.bandeja.BandejaMensajes;
import com.rabbitadmin.app.messaging.bandeja.BandejaMensajes.TicketCocina;
import com.rabbitadmin.app.messaging.error.MensajeNoProcesableException;
import com.rabbitadmin.app.messaging.event.PedidoEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketCocinaService {

    private final BandejaMensajes bandeja;

    public String generarTicket(PedidoEvent evento) {
        if (evento == null || evento.pedidoId() == null
                || evento.items() == null || evento.items().isEmpty()) {
            throw new MensajeNoProcesableException("Evento de pedido incompleto: no se puede generar ticket de cocina");
        }

        StringBuilder ticket = new StringBuilder();
        ticket.append("=== TICKET COCINA ===\n")
                .append("Pedido #").append(evento.pedidoId())
                .append(" | Local ").append(evento.localId())
                .append(" | ").append(evento.tipoDespacho()).append('\n');
        evento.items().forEach(i -> ticket.append(" - ")
                .append(i.cantidad()).append(" x ").append(i.nombreProducto()).append('\n'));
        ticket.append("=====================");

        log.info("[TICKET-COCINA]\n{}", ticket);
        bandeja.agregar(new TicketCocina(evento.pedidoId(), evento.localId(), ticket.toString(), LocalDateTime.now()));
        return ticket.toString();
    }
}