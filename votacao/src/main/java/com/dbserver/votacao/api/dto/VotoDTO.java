package com.dbserver.votacao.api.dto;

import com.dbserver.votacao.domain.enums.Escolha;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VotoDTO {

    @NotNull(message = "O ID da pauta é obrigatório.")
    private Long pautaId;

    @NotBlank(message = "O CPF é obrigatório.")
    @Size(max = 11)
    private String cpf;

    @NotNull(message = "A escolha (SIM/NAO) é obrigatória.")
    private Escolha escolha;
}
