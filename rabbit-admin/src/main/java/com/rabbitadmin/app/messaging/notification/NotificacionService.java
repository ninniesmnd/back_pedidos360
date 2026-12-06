package com.rabbitadmin.app.messaging.notification;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.rabbitadmin.app.messaging.bandeja.BandejaMensajes;
import com.rabbitadmin.app.messaging.bandeja.BandejaMensajes.Notificacion;
import com.rabbitadmin.app.messaging.error.MensajeNoProcesableException;
import com.rabbitadmin.app.messaging.event.PedidoEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final BandejaMensajes bandeja;

    public String notificar(PedidoEvent evento) {
        if (evento == null || evento.pedidoId() == null || evento.tipoEvento() == null) {
            throw new MensajeNoProcesableException("Evento de pedido incompleto: pedidoId y tipoEvento son obligatorios");
        }

        String mensaje = switch (evento.tipoEvento()) {
            case "PEDIDO_CREADO" ->
                    String.format("Tu pedido #%d fue recibido", evento.pedidoId());
            case "PEDIDO_ESTADO_CAMBIADO" ->
                    String.format("Tu pedido #%d cambio de %s a %s",
                            evento.pedidoId(), evento.estadoAnterior(), evento.estado());
            default -> throw new MensajeNoProcesableException(
                    "Tipo de evento desconocido: " + evento.tipoEvento());
        };

        log.info("[NOTIFICACION] para {}: {}", evento.clienteEmail(), mensaje);
        bandeja.agregar(new Notificacion(evento.pedidoId(), evento.clienteEmail(), mensaje, LocalDateTime.now()));
        return mensaje;
    }
}