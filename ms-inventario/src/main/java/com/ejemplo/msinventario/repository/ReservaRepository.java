package com.ejemplo.msinventario.repository;

import com.ejemplo.msinventario.entity.Reserva;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ReservaRepository extends JpaRepository<Reserva, String> {
    boolean existsByProductoIdAndEstado(Long productoId, String estado);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reserva r where r.token = :token")
    Optional<Reserva> bloquear(@Param("token") String token);
    @Query("select r.token from Reserva r where r.estado = :estado and r.vence < :fecha")
    List<String> vencidas(@Param("estado") String estado, @Param("fecha") Instant fecha);
}
