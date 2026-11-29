package com.gym.gym_tobifit.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gym.gym_tobifit.models.Inscripcion;
import com.gym.gym_tobifit.models.Membresia;
import com.gym.gym_tobifit.models.Usuario;
import com.gym.gym_tobifit.repositories.InscripcionRepository;
import com.gym.gym_tobifit.repositories.MembresiaRepository;
import com.gym.gym_tobifit.repositories.UsuarioRepository;

@Service
public class InscripcionService {

    private final InscripcionRepository inscripcionRepository;
    private final UsuarioRepository usuarioRepository;
    private final MembresiaRepository membresiaRepository;

    public InscripcionService(
            InscripcionRepository inscripcionRepository,
            UsuarioRepository usuarioRepository,
            MembresiaRepository membresiaRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.usuarioRepository = usuarioRepository;
        this.membresiaRepository = membresiaRepository;
    }

    @Transactional
    public Inscripcion inscribir(Long usuarioId, Long membresiaId) {

        if (usuarioId == null || membresiaId == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un usuario y una membresia.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Usuario no encontrado."));

        Membresia membresia = membresiaRepository.findById(membresiaId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Membresia no encontrada."));

        if (!Boolean.TRUE.equals(membresia.getActiva())) {
            throw new IllegalArgumentException(
                    "No se puede contratar una membresia inactiva.");
        }

        if (membresia.getDuracionDias() == null
                || membresia.getDuracionDias() <= 0) {
            throw new IllegalArgumentException(
                    "La duracion de la membresia no es valida.");
        }

        LocalDate hoy = LocalDate.now();

        List<Inscripcion> anteriores =
                inscripcionRepository.findByUsuarioId(usuarioId);

        for (Inscripcion anterior : anteriores) {
            if ("ACTIVA".equals(anterior.getEstado())
                    && anterior.getFechaVencimiento() != null
                    && anterior.getFechaVencimiento().isBefore(hoy)) {
                anterior.setEstado("VENCIDA");
                inscripcionRepository.save(anterior);
            }

            if ("ACTIVA".equals(anterior.getEstado())) {
                throw new IllegalArgumentException(
                        "El usuario ya tiene una membresia activa.");
            }
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setUsuario(usuario);
        inscripcion.setMembresia(membresia);
        inscripcion.setFechaInicio(hoy);

        LocalDate vencimiento = hoy.plusDays(
                membresia.getDuracionDias() - 1L);

        inscripcion.setFechaVencimiento(vencimiento);
        inscripcion.setEstado("ACTIVA");

        return inscripcionRepository.save(inscripcion);
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> listar() {
        return inscripcionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> listarPorUsuario(Long usuarioId) {
        return inscripcionRepository.findByUsuarioId(usuarioId);
    }
}