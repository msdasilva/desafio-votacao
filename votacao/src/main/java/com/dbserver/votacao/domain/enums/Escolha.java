package com.dbserver.votacao.domain.enums;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum Escolha {

    SIM("Sim",'S'),
    NAO("Não", 'N');

    private final String descricao;
    private final char codigo;

    public static Escolha deCodigo(char codigo) {
        return Arrays.stream(values())
                .filter(resultado -> resultado.codigo == codigo)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Código de resultado inválido: " + codigo));
    }

}
