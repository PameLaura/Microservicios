package com.ejemplo.msinventario.service;

import com.ejemplo.msinventario.entity.*;
import com.ejemplo.msinventario.repository.*;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ReservaService {
    private final StockRepository stock;
    private final ReservaRepository reservas;
    private final MovimientoStockRepository movimientos;
    public ReservaService(StockRepository stock, ReservaRepository reservas, MovimientoStockRepository movimientos) {
        this.stock = stock; this.reservas = reservas; this.movimientos = movimientos;
    }
    public record Solicitud(Long productoId, Integer cantidad) {}
    private ResponseStatusException conflicto(String mensaje) {
        return new ResponseStatusException(HttpStatus.CONFLICT, mensaje);
    }
    @Transactional
    public Reserva crear(Solicitud s) {
        if (s.productoId() == null || s.cantidad() == null || s.cantidad() <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cantidad inválida");
        Stock fila = stock.bloquear(s.productoId()).orElseThrow(() -> conflicto("Sin stock disponible"));
        if (fila.getCantidad() < s.cantidad()) throw conflicto("Stock insuficiente");
        fila.setCantidad(fila.getCantidad() - s.cantidad());
        stock.save(fila);
        Reserva r = new Reserva();
        r.token = UUID.randomUUID().toString(); r.productoId = s.productoId();
        r.cantidad = s.cantidad(); r.vence = Instant.now().plusSeconds(300); r.estado = "ACTIVA";
        return reservas.save(r);
    }
    @Transactional
    public void confirmar(String token, Solicitud s) {
        Reserva r = reservas.bloquear(token).orElseThrow(() -> conflicto("Reserva inexistente"));
        if (!"ACTIVA".equals(r.estado) || !r.vence.isAfter(Instant.now()) ||
            !r.productoId.equals(s.productoId()) || !r.cantidad.equals(s.cantidad()))
            throw conflicto("Reserva vencida, usada o incompatible");
        r.estado = "CONFIRMADA";
        reservas.save(r);
        movimientos.save(new MovimientoStock(r.productoId, r.cantidad, "SALIDA"));
    }
    private void liberar(Reserva r) {
        if (!"ACTIVA".equals(r.estado)) return;
        Stock fila = stock.bloquear(r.productoId).orElseThrow(() -> conflicto("Stock inexistente"));
        fila.setCantidad(Math.addExact(fila.getCantidad(), r.cantidad));
        stock.save(fila); r.estado = "LIBERADA"; reservas.save(r);
    }
    @Transactional
    public void cancelar(String token) {
        Reserva r = reservas.bloquear(token).orElseThrow(() -> conflicto("Reserva inexistente"));
        liberar(r);
    }
    @Scheduled(fixedDelay = 15000)
    @Transactional
    public void vencer() {
        for (String token : reservas.vencidas("ACTIVA", Instant.now())) {
            reservas.bloquear(token).ifPresent(this::liberar);
        }
    }
}
