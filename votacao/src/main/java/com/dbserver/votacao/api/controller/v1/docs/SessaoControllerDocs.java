package com.dbserver.votacao.api.controller.v1.docs;

import com.dbserver.votacao.api.dto.SessaoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;

@Tag(name = "Sessões", description = "Gerenciamento de abertura e consulta de sessões de votação")
public interface SessaoControllerDocs {

    @Operation(summary = "Abrir uma nova sessão", description = "Inicia o período de votação para uma pauta específica. Se o tempo não for informado, o sistema assume o tempo padrão de 1 minuto.")
    @ApiResponse(responseCode = "201", description = "Sessão aberta com sucesso")
    @ApiResponse(responseCode = "400", description = "Requisição inválida ou pauta já possui uma sessão de votação", content = @Content)
    @ApiResponse(responseCode = "404", description = "Pauta não encontrada para o ID informado", content = @Content)
    ResponseEntity<SessaoDTO> abrir(SessaoDTO sessaoDTO);

    @Operation(summary = "Buscar sessão por ID", description = "Consulta os detalhes de uma sessão, incluindo data de abertura, encerramento e pauta vinculada.")
    @ApiResponse(responseCode = "200", description = "Sessão encontrada com sucesso")
    @ApiResponse(responseCode = "404", description = "Sessão não encontrada com o ID informado", content = @Content)
    ResponseEntity<SessaoDTO> obterPorId(Long id);
}
