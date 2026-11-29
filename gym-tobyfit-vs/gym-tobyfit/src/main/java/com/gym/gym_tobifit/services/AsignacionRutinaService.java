package com.gym.gym_tobifit.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gym.gym_tobifit.models.AsignacionRutina;
import com.gym.gym_tobifit.models.Rutina;
import com.gym.gym_tobifit.models.Usuario;
import com.gym.gym_tobifit.repositories.AsignacionRutinaRepository;
import com.gym.gym_tobifit.repositories.RutinaRepository;
import com.gym.gym_tobifit.repositories.UsuarioRepository;

@Service
public class AsignacionRutinaService {

    private final AsignacionRutinaRepository asignacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final RutinaRepository rutinaRepository;

    public AsignacionRutinaService(
            AsignacionRutinaRepository asignacionRepository,
            UsuarioRepository usuarioRepository,
            RutinaRepository rutinaRepository) {
        this.asignacionRepository = asignacionRepository;
        this.usuarioRepository = usuarioRepository;
        this.rutinaRepository = rutinaRepository;
    }

    @Transactional
    public AsignacionRutina asignar(Long usuarioId, Long rutinaId) {

        if (usuarioId == null || rutinaId == null) {
            throw new IllegalArgumentException(
                    "Debes seleccionar un usuario y una rutina.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "El usuario seleccionado no existe."));

        if (usuario.getRol() != Usuario.Rol.USUARIO) {
            throw new IllegalArgumentException(
                    "Solo se pueden asignar rutinas a usuarios.");
        }

        Rutina rutina = rutinaRepository.findById(rutinaId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "La rutina seleccionada no existe."));

        if (asignacionRepository.existsByUsuarioIdAndRutinaIdAndEstado(
                usuarioId, rutinaId, "ACTIVA")) {
            throw new IllegalArgumentException(
                    "El usuario ya tiene esta rutina asignada y activa.");
        }

        AsignacionRutina asignacion = new AsignacionRutina();
        asignacion.setUsuario(usuario);
        asignacion.setRutina(rutina);
        asignacion.setFechaAsignacion(LocalDate.now());
        asignacion.setEstado("ACTIVA");

        return asignacionRepository.save(asignacion);
    }

    public List<AsignacionRutina> listar() {
        return asignacionRepository.findAll();
    }

    public List<AsignacionRutina> listarPorUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new IllegalArgumentException(
                    "El usuario seleccionado no existe.");
        }
        return asignacionRepository.findByUsuarioId(usuarioId);
    }
}