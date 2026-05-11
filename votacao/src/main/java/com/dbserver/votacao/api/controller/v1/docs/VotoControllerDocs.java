package com.dbserver.votacao.api.controller.v1.docs;

import com.dbserver.votacao.api.dto.VotoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Votos", description = "Processamento e registro de votos dos associados")
public interface VotoControllerDocs {

    @Operation(summary = "Registrar um novo voto", description = "Processa o voto de um associado. Valida a elegibilidade do CPF, a existência da pauta, se a sessão está aberta e se o voto é único por pauta.")
    @ApiResponse(responseCode = "201", description = "Voto registrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Regra de negócio violada: CPF não autorizado, voto duplicado ou sessão encerrada", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pauta não encontrada para o ID informado", content = @Content)
    ResponseEntity<VotoDTO> registrar(VotoDTO votoDTO);
}
