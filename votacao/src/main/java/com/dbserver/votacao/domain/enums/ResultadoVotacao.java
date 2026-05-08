package com.dbserver.votacao.domain.enums;

public enum ResultadoVotacao {

    APROVADA('A'), REPROVADA('R'), EMPATE('E');

    private final char codigo;

    ResultadoVotacao(char codigo) { this.codigo = codigo; }

    public char getCodigo() { return codigo; }

}
