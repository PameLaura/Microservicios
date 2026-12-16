package com.ejemplo.mscatalogo.repository;
import com.ejemplo.mscatalogo.entity.Opinion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface OpinionRepository extends JpaRepository<Opinion, Long> {
    List<Opinion> findByProductoIdAndVisibleTrue(Long productoId);
}
