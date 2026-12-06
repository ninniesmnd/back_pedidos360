package com.pedidos.app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.pedidos.app.messaging.bandeja.RabbitBandejaClient;
import com.pedidos.app.messaging.bandeja.RabbitBandejaClient.NotificacionDto;
import com.pedidos.app.messaging.bandeja.RabbitBandejaClient.TicketCocinaDto;
import com.pedidos.app.model.UsuarioLocal;
import com.pedidos.app.repository.UsuarioLocalRepository;

/** Efectos visibles de RabbitMQ para cada rol: notificaciones (Cliente) y tickets de cocina (Cocina / AdminLocal). */
@RestController
@RequestMapping("/api/pedidos")
public class BandejaController {

    private final RabbitBandejaClient bandejaClient;
    private final UsuarioLocalRepository usuarioLocalRepository;

    public BandejaController(RabbitBandejaClient bandejaClient, UsuarioLocalRepository usuarioLocalRepository) {
        this.bandejaClient = bandejaClient;
        this.usuarioLocalRepository = usuarioLocalRepository;
    }

    @GetMapping("/notificaciones")
    @PreAuthorize("hasAuthority('APPROLE_Cliente')")
    public List<NotificacionDto> misNotificaciones(@AuthenticationPrincipal Jwt jwt) {
        return bandejaClient.notificaciones(extraerEmail(jwt));
    }

    @GetMapping("/cocina/tickets")
    @PreAuthorize("hasAnyAuthority('APPROLE_OperadorCocina','APPROLE_AdminLocal')")
    public List<TicketCocinaDto> ticketsDeMiLocal(@AuthenticationPrincipal Jwt jwt) {
        return bandejaClient.tickets(obtenerLocalDelUsuario(jwt));
    }

    private String extraerEmail(Jwt jwt) {
        String email = jwt.getClaimAsString("preferred_username");
        return email != null ? email : jwt.getClaimAsString("email");
    }

    private Long obtenerLocalDelUsuario(Jwt jwt) {
        String email = extraerEmail(jwt);
        return usuarioLocalRepository.findByEmail(email)
                .map(UsuarioLocal::getLocalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "El usuario " + email + " no está asociado a ningún local"));
    }
}