package com.gym.gym_tobifit.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.gym.gym_tobifit.dto.ValidarPromocionResponse;
import com.gym.gym_tobifit.models.Promocion;
import com.gym.gym_tobifit.repositories.PromocionRepository;

@Service
public class PromocionService {

    private final PromocionRepository repository;

    public PromocionService(PromocionRepository repository) {
        this.repository = repository;
    }

    public List<Promocion> listar() {
        return repository.findAll();
    }

    public Optional<Promocion> buscarPorId(Long id) {
        return repository.findById(id);
    }

    public Promocion guardar(Promocion promocion) {
        return repository.save(promocion);
    }

    public void eliminar(Long id) {
        repository.deleteById(id);
    }

    public ValidarPromocionResponse validar(
            Promocion promocion, BigDecimal precioOriginal) {

        if (precioOriginal == null || precioOriginal.compareTo(BigDecimal.ZERO) <= 0) {
            return respuestaInvalida(promocion, precioOriginal,
                    "El precio original debe ser mayor que cero.");
        }

        if (!Boolean.TRUE.equals(promocion.getActiva())) {
            return respuestaInvalida(promocion, precioOriginal,
                    "La promoción está inactiva.");
        }

        LocalDate hoy = LocalDate.now();

        if (promocion.getInicio() == null || promocion.getFin() == null
                || hoy.isBefore(promocion.getInicio())
                || hoy.isAfter(promocion.getFin())) {
            return respuestaInvalida(promocion, precioOriginal,
                    "La promoción no está vigente en la fecha actual.");
        }

        BigDecimal precioPromocional = promocion.getPrecio();

        if (precioPromocional == null
                || precioPromocional.compareTo(BigDecimal.ZERO) <= 0
                || precioPromocional.compareTo(precioOriginal) >= 0) {
            return respuestaInvalida(promocion, precioOriginal,
                    "El precio promocional debe ser positivo y menor que el precio original.");
        }

        BigDecimal ahorro = precioOriginal.subtract(precioPromocional)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal porcentaje = ahorro
                .multiply(new BigDecimal("100"))
                .divide(precioOriginal, 2, RoundingMode.HALF_UP);

        return new ValidarPromocionResponse(
                true,
                "Promoción válida. El descuento se puede aplicar.",
                promocion.getId(),
                promocion.getNombre(),
                precioOriginal.setScale(2, RoundingMode.HALF_UP),
                precioPromocional.setScale(2, RoundingMode.HALF_UP),
                ahorro,
                porcentaje
        );
    }

    private ValidarPromocionResponse respuestaInvalida(
            Promocion promocion, BigDecimal precioOriginal, String mensaje) {

        return new ValidarPromocionResponse(
                false,
                mensaje,
                promocion.getId(),
                promocion.getNombre(),
                precioOriginal,
                promocion.getPrecio(),
                BigDecimal.ZERO.setScale(2),
                BigDecimal.ZERO.setScale(2)
        );
    }
}