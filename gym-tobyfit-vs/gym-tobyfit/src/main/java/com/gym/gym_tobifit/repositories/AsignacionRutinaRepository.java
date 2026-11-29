package com.gym.gym_tobifit.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.gym.gym_tobifit.models.AsignacionRutina;

public interface AsignacionRutinaRepository
        extends JpaRepository<AsignacionRutina, Long> {

    List<AsignacionRutina> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioIdAndRutinaIdAndEstado(
            Long usuarioId, Long rutinaId, String estado);
}