package com.dbserver.votacao.domain.service;

import com.dbserver.votacao.api.dto.CpfResponseDTO;
import com.dbserver.votacao.api.exception.ResourceNotFoundException;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@Primary
public class CpfValidatorFacade implements CpfValidatorClient {

    private final Random random = new Random();

    @Override
    public CpfResponseDTO consultarCpf(String cpf) {
        final int sorteio = random.nextInt(3);

        return switch (sorteio) {
            case 0 -> new CpfResponseDTO("ABLE_TO_VOTE");
            case 1 -> new CpfResponseDTO("UNABLE_TO_VOTE");
            default -> throw new ResourceNotFoundException("CPF inválido ou não encontrado");
        };
    }
}
