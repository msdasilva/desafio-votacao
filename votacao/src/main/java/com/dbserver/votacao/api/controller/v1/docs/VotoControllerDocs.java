package com.dbserver.votacao.api.controller.v1.docs;

import com.dbserver.votacao.api.dto.VotoDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.ResponseEntity;

@Tag(name = "Votos", description = "Processamento e registro de votos dos associados")
public interface VotoControllerDocs {

    @Operation(
            summary = "Registrar um novo voto",
            description = "Processa o voto de um associado em uma pauta aberta. "
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Voto registrado com sucesso",
                    content = @Content(schema = @Schema(implementation = VotoDTO.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Voto inválido (CPF incorreto, pauta fechada ou voto duplicado)",
                    content = @Content
            )
    })
    ResponseEntity<VotoDTO> registrarVoto(VotoDTO votoDTO);
}
