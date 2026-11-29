package com.gym.gym_tobifit.controllers.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.gym.gym_tobifit.models.AsignacionRutina;
import com.gym.gym_tobifit.services.AsignacionRutinaService;

@RestController
@RequestMapping("/api/asignaciones-rutinas")
@PreAuthorize("hasRole('ADMIN')")
public class AsignacionRutinaApiController {

    private final AsignacionRutinaService service;

    public AsignacionRutinaApiController(
            AsignacionRutinaService service) {
        this.service = service;
    }

    @GetMapping
    public List<AsignacionRutina> listar() {
        return service.listar();
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<?> listarPorUsuario(
            @PathVariable Long usuarioId) {
        try {
            return ResponseEntity.ok(
                    service.listarPorUsuario(usuarioId));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> asignar(
            @RequestBody Map<String, Long> datos) {
        try {
            AsignacionRutina nueva = service.asignar(
                    datos.get("usuarioId"),
                    datos.get("rutinaId"));

            return ResponseEntity.status(HttpStatus.CREATED).body(nueva);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}