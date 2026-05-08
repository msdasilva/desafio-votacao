package com.dbserver.votacao.api.dto;

public record ResultadoVotacaoDTO(
        String titulo,
        long votosSim,
        long votosNao,
        long totalVotos,
        String statusFinal
) {
    public double getPercentualSim() {
        return totalVotos == 0 ? 0 : (double) votosSim / totalVotos * 100;
    }
}