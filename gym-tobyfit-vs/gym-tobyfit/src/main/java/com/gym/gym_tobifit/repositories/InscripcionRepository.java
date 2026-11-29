package com.gym.gym_tobifit.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gym.gym_tobifit.models.Inscripcion;

public interface InscripcionRepository
        extends JpaRepository<Inscripcion, Long> {

    List<Inscripcion> findByUsuarioId(Long usuarioId);

    List<Inscripcion> findByEstado(String estado);
}
