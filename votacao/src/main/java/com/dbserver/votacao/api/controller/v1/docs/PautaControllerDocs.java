package com.dbserver.votacao.api.controller.v1.docs;


import com.dbserver.votacao.api.dto.PautaDTO;
import com.dbserver.votacao.api.dto.PautaResumoDTO;
import com.dbserver.votacao.api.dto.ResultadoVotacaoDTO;
import com.dbserver.votacao.domain.model.Pauta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Tag(name = "Pautas", description = "Gerenciamento do ciclo de vida das pautas de votação")
public interface PautaControllerDocs {

    @Operation(summary = "Criar nova pauta", description = "Registra uma nova pauta para votação futura.")
    @ApiResponse(responseCode = "201", description = "Pauta criada com sucesso")
    public ResponseEntity<Pauta> criarPauta(@Valid @RequestBody PautaDTO pautaDto);

    @Operation(summary = "Buscar pauta por ID", description = "Retorna os detalhes de uma pauta específica.")
    @ApiResponse(responseCode = "200", description = "Pauta encontrada")
    @ApiResponse(responseCode = "404", description = "Pauta não encontrada", content = @Content)
    public ResponseEntity<PautaDTO> buscarPauta(@PathVariable Long id);

    @Operation(summary = "Listar pautas ativas", description = "Retorna pautas com sessão de votação aberta.")
    public ResponseEntity<List<PautaResumoDTO>> listarAtivas();

    @Operation(summary = "Listar pautas encerradas", description = "Retorna pautas cuja votação já finalizou.")
    public ResponseEntity<List<PautaResumoDTO>> listarEncerradas();

    @Operation(summary = "Obter resultado da votação", description = "Contabiliza e retorna o resultado final.")
    @ApiResponse(responseCode = "200", description = "Resultado processado com sucesso")
    public ResponseEntity<ResultadoVotacaoDTO> obterResultado(@Parameter(description = "ID da pauta") @PathVariable Long id);

}
