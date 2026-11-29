package com.gym.gym_tobifit.dto;

import java.math.BigDecimal;

public record ValidarPromocionResponse(
        boolean valida,
        String mensaje,
        Long promocionId,
        String nombrePromocion,
        BigDecimal precioOriginal,
        BigDecimal precioPromocional,
        BigDecimal ahorro,
        BigDecimal porcentajeDescuento
) {
}