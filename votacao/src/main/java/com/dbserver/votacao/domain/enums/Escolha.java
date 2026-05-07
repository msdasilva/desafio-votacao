package com.dbserver.votacao.domain.enums;


public enum Escolha {

    SIM('S'), NAO('N');

    private final char codigo;

    Escolha(char codigo) { this.codigo = codigo; }

    public char getCodigo() { return codigo; }

    public static Escolha fromCodigo(char codigo) {
        return codigo == 'S' ? SIM : NAO;
    }
}
