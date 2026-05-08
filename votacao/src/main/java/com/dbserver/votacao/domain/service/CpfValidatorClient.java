package com.dbserver.votacao.domain.service;

import com.dbserver.votacao.api.dto.CpfResponseDTO;

public interface CpfValidatorClient {
    CpfResponseDTO consultarCpf(String cpf);
}
