package com.dbserver.votacao.api.dto;

import java.time.LocalDateTime;

public record PautaResumoDTO(
        Long id,
        String titulo,
        LocalDateTime dataAbertura,
        boolean aberta
) {
}
