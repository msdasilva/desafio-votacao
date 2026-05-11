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

    @Operation(summary = "Criar nova pauta", description = "Registra uma nova pauta. O título deve ser único.")
    @ApiResponse(responseCode = "201", description = "Pauta criada com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados da pauta inválidos", content = @Content)
    @ApiResponse(responseCode = "409", description = "Conflito: Já existe uma pauta com este título", content = @Content)
    public ResponseEntity<Pauta> cadastrar(@Valid @RequestBody PautaDTO pautaDto);

    @Operation(summary = "Buscar pauta por ID", description = "Retorna os detalhes de uma pauta específica através do seu identificador.")
    @ApiResponse(responseCode = "200", description = "Pauta encontrada")
    @ApiResponse(responseCode = "404", description = "Pauta não encontrada com o ID informado", content = @Content)
    public ResponseEntity<PautaDTO> buscarPorId(@PathVariable Long id);

    @Operation(summary = "Listar pautas ativas", description = "Retorna uma lista resumida de todas as pautas que possuem sessão de votação aberta no momento.")
    @ApiResponse(responseCode = "200", description = "Lista de pautas ativas retornada com sucesso")
    public ResponseEntity<List<PautaResumoDTO>> listarAtivas();

    @Operation(summary = "Listar pautas encerradas", description = "Retorna uma lista resumida de pautas cujas sessões de votação já foram finalizadas.")
    @ApiResponse(responseCode = "200", description = "Lista de pautas encerradas retornada com sucesso")
    public ResponseEntity<List<PautaResumoDTO>> listarEncerradas();

    @Operation(summary = "Obter resultado da votação", description = "Contabiliza os votos 'Sim' e 'Não' e define se a pauta foi APROVADA, REPROVADA ou se houve EMPATE.")
    @ApiResponse(responseCode = "200", description = "Resultado processado com sucesso")
    @ApiResponse(responseCode = "404", description = "Pauta não encontrada para contabilização", content = @Content)
    public ResponseEntity<ResultadoVotacaoDTO> obterResultado(@Parameter(description = "ID da pauta") @PathVariable Long id);

}
