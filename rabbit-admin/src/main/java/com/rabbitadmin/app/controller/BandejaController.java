package com.rabbitadmin.app.controller;

import com.rabbitadmin.app.messaging.bandeja.BandejaMensajes;
import com.rabbitadmin.app.messaging.bandeja.BandejaMensajes.Notificacion;
import com.rabbitadmin.app.messaging.bandeja.BandejaMensajes.TicketCocina;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Consulta interna (solo la llama el servicio de Pedidos).
 * Queda bajo /api/eventos/** a proposito: ya exige X-Internal-Key (InternalApiKeyFilter)
 * y ya esta permitido en SecurityConfig, asi que no hay que tocar la seguridad.
 */
@RestController
@RequestMapping("/api/eventos/bandeja")
@RequiredArgsConstructor
public class BandejaController {

    private final BandejaMensajes bandeja;

    @GetMapping("/notificaciones")
    public List<Notificacion> notificaciones(@RequestParam String email) {
        return bandeja.notificacionesDe(email);
    }

    @GetMapping("/tickets")
    public List<TicketCocina> tickets(@RequestParam Long localId) {
        return bandeja.ticketsDe(localId);
    }
}