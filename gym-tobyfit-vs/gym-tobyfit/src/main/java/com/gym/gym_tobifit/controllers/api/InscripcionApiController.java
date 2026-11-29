package com.gym.gym_tobifit.controllers.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gym.gym_tobifit.models.Inscripcion;
import com.gym.gym_tobifit.services.InscripcionService;

@RestController
@RequestMapping("/api/inscripciones")
@PreAuthorize("hasRole('ADMIN')")
public class InscripcionApiController {

    private final InscripcionService service;

    public InscripcionApiController(InscripcionService service) {
        this.service = service;
    }

    @GetMapping
    public List<Inscripcion> listar() {
        return service.listar();
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Inscripcion> listarPorUsuario(
            @PathVariable Long usuarioId) {
        return service.listarPorUsuario(usuarioId);
    }

    @PostMapping
    public ResponseEntity<?> inscribir(
            @RequestBody Map<String, Long> datos) {

        try {
            Long usuarioId = datos.get("usuarioId");
            Long membresiaId = datos.get("membresiaId");

            Inscripcion nueva =
                    service.inscribir(usuarioId, membresiaId);

            return ResponseEntity.status(HttpStatus.CREATED).body(nueva);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}