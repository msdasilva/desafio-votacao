package com.dbserver.votacao.api.controller.v1.docs;

import com.dbserver.votacao.api.dto.SessaoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Sessões", description = "Gerenciamento de abertura e consulta de sessões de votação")
public interface SessaoControllerDocs {

    @Operation(
            summary = "Abrir uma nova sessão",
            description = "Inicia o período de votação para uma pauta específica. Se o tempo não for informado, o padrão é 1 minuto."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "210", description = "Sessão aberta com sucesso"),
            @ApiResponse(responseCode = "404", description = "Pauta não encontrada para abrir sessão"),
            @ApiResponse(responseCode = "400", description = "Pauta já possui uma sessão aberta ou finalizada")
    })
    ResponseEntity<SessaoDTO> abrirSessao(SessaoDTO sessaoDTO);

    @Operation(
            summary = "Buscar sessão por ID",
            description = "Consulta o status e o tempo de expiração de uma sessão específica."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sessão encontrada"),
            @ApiResponse(responseCode = "404", description = "Sessão não encontrada")
    })
    ResponseEntity<SessaoDTO> buscarSessao(Long id);
}
