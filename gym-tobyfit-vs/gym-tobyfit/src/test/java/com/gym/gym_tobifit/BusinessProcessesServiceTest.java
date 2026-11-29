package com.gym.gym_tobifit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gym.gym_tobifit.models.*;
import com.gym.gym_tobifit.repositories.*;
import com.gym.gym_tobifit.services.*;
import com.gym.gym_tobifit.dto.ValidarPromocionResponse;

@ExtendWith(MockitoExtension.class)
class BusinessProcessesServiceTest {

    @Mock InscripcionRepository inscripcionRepository;
    @Mock UsuarioRepository usuarioRepository;
    @Mock MembresiaRepository membresiaRepository;
    @Mock AsignacionRutinaRepository asignacionRepository;
    @Mock RutinaRepository rutinaRepository;

    @InjectMocks InscripcionService inscripcionService;
    @InjectMocks AsignacionRutinaService asignacionService;
    @InjectMocks PromocionService promocionService;

    private Usuario usuario(Usuario.Rol rol) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Usuario");
        u.setApellido("Prueba");
        u.setRol(rol);
        return u;
    }

    private Membresia membresia() {
        Membresia m = new Membresia();
        m.setId(1L);
        m.setNombre("Mensual");
        m.setDuracionDias(30);
        m.setActiva(true);
        return m;
    }

    private Rutina rutina() {
        Rutina r = new Rutina();
        r.setId(1L);
        r.setNombre("Rutina inicial");
        r.setObjetivo("Fuerza");
        r.setNivel("Principiante");
        r.setDuracionSemanas(4);
        return r;
    }

    private Promocion promocion(Boolean activa, LocalDate inicio,
                                LocalDate fin, String precio) {
        return new Promocion(
                1L, "Promo prueba", "General", "Descuento de prueba",
                inicio, fin, new BigDecimal(precio), activa);
    }

    // INSCRIPCIONES

    @Test
    void inscripcionCorrecta() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.USUARIO)));
        when(membresiaRepository.findById(1L))
                .thenReturn(Optional.of(membresia()));
        when(inscripcionRepository.findByUsuarioId(1L))
                .thenReturn(List.of());
        when(inscripcionRepository.save(any(Inscripcion.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Inscripcion resultado = inscripcionService.inscribir(1L, 1L);

        assertEquals("ACTIVA", resultado.getEstado());
        assertEquals(LocalDate.now(), resultado.getFechaInicio());
        assertEquals(LocalDate.now().plusDays(29),
                resultado.getFechaVencimiento());
    }

    @Test
    void inscripcionRechazaIdsNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> inscripcionService.inscribir(null, 1L));
    }

    @Test
    void inscripcionRechazaUsuarioInexistente() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> inscripcionService.inscribir(1L, 1L));
    }

    @Test
    void inscripcionRechazaMembresiaInexistente() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.USUARIO)));
        when(membresiaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> inscripcionService.inscribir(1L, 1L));
    }

    @Test
    void inscripcionRechazaMembresiaInactiva() {
        Membresia m = membresia();
        m.setActiva(false);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.USUARIO)));
        when(membresiaRepository.findById(1L))
                .thenReturn(Optional.of(m));

        assertThrows(IllegalArgumentException.class,
                () -> inscripcionService.inscribir(1L, 1L));
    }

    @Test
    void inscripcionRechazaDuracionInvalida() {
        Membresia m = membresia();
        m.setDuracionDias(0);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.USUARIO)));
        when(membresiaRepository.findById(1L))
                .thenReturn(Optional.of(m));

        assertThrows(IllegalArgumentException.class,
                () -> inscripcionService.inscribir(1L, 1L));
    }

    @Test
    void inscripcionRechazaOtraMembresiaActiva() {
        Inscripcion anterior = new Inscripcion();
        anterior.setEstado("ACTIVA");
        anterior.setFechaVencimiento(LocalDate.now().plusDays(5));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.USUARIO)));
        when(membresiaRepository.findById(1L))
                .thenReturn(Optional.of(membresia()));
        when(inscripcionRepository.findByUsuarioId(1L))
                .thenReturn(List.of(anterior));

        assertThrows(IllegalArgumentException.class,
                () -> inscripcionService.inscribir(1L, 1L));
    }

    @Test
    void inscripcionVenceLaAnteriorYRegistraNueva() {
        Inscripcion anterior = new Inscripcion();
        anterior.setEstado("ACTIVA");
        anterior.setFechaVencimiento(LocalDate.now().minusDays(1));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.USUARIO)));
        when(membresiaRepository.findById(1L))
                .thenReturn(Optional.of(membresia()));
        when(inscripcionRepository.findByUsuarioId(1L))
                .thenReturn(List.of(anterior));
        when(inscripcionRepository.save(any(Inscripcion.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Inscripcion nueva = inscripcionService.inscribir(1L, 1L);

        assertEquals("VENCIDA", anterior.getEstado());
        assertEquals("ACTIVA", nueva.getEstado());
        verify(inscripcionRepository, times(2))
                .save(any(Inscripcion.class));
    }

    // ASIGNACION DE RUTINAS

    @Test
    void asignacionCorrecta() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.USUARIO)));
        when(rutinaRepository.findById(1L))
                .thenReturn(Optional.of(rutina()));
        when(asignacionRepository
                .existsByUsuarioIdAndRutinaIdAndEstado(1L, 1L, "ACTIVA"))
                .thenReturn(false);
        when(asignacionRepository.save(any(AsignacionRutina.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        AsignacionRutina resultado = asignacionService.asignar(1L, 1L);

        assertEquals("ACTIVA", resultado.getEstado());
        assertEquals(LocalDate.now(), resultado.getFechaAsignacion());
    }

    @Test
    void asignacionRechazaIdsNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> asignacionService.asignar(null, 1L));
    }

    @Test
    void asignacionRechazaUsuarioInexistente() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> asignacionService.asignar(1L, 1L));
    }

    @Test
    void asignacionRechazaAdministrador() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.ADMIN)));

        assertThrows(IllegalArgumentException.class,
                () -> asignacionService.asignar(1L, 1L));
    }

    @Test
    void asignacionRechazaRutinaInexistente() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.USUARIO)));
        when(rutinaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> asignacionService.asignar(1L, 1L));
    }

    @Test
    void asignacionRechazaDuplicada() {
        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario(Usuario.Rol.USUARIO)));
        when(rutinaRepository.findById(1L))
                .thenReturn(Optional.of(rutina()));
        when(asignacionRepository
                .existsByUsuarioIdAndRutinaIdAndEstado(1L, 1L, "ACTIVA"))
                .thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> asignacionService.asignar(1L, 1L));
    }

    // VALIDACION DE PROMOCIONES

    @Test
    void promocionValidaCalculaAhorroYPorcentaje() {
        Promocion p = promocion(true, LocalDate.now(),
                LocalDate.now(), "80.00");

        ValidarPromocionResponse resultado =
                promocionService.validar(p, new BigDecimal("100.00"));

        assertTrue(resultado.valida());
        assertEquals(0, resultado.ahorro()
                .compareTo(new BigDecimal("20.00")));
        assertEquals(0, resultado.porcentajeDescuento()
                .compareTo(new BigDecimal("20.00")));
    }

    @Test
    void promocionInactivaEsRechazada() {
        Promocion p = promocion(false, LocalDate.now(),
                LocalDate.now(), "80.00");

        assertFalse(promocionService
                .validar(p, new BigDecimal("100.00")).valida());
    }

    @Test
    void promocionFueraDeVigenciaEsRechazada() {
        Promocion p = promocion(true, LocalDate.now().minusDays(10),
                LocalDate.now().minusDays(1), "80.00");

        assertFalse(promocionService
                .validar(p, new BigDecimal("100.00")).valida());
    }

    @Test
    void promocionRechazaPrecioOriginalCero() {
        Promocion p = promocion(true, LocalDate.now(),
                LocalDate.now(), "80.00");

        assertFalse(promocionService
                .validar(p, BigDecimal.ZERO).valida());
    }

    @Test
    void promocionRechazaPrecioPromocionalMayorOIgual() {
        Promocion p = promocion(true, LocalDate.now(),
                LocalDate.now(), "100.00");

        assertFalse(promocionService
                .validar(p, new BigDecimal("100.00")).valida());
    }
}
