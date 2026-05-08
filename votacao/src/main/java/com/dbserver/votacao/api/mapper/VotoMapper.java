package com.dbserver.votacao.api.mapper;

import com.dbserver.votacao.api.dto.VotoDTO;
import com.dbserver.votacao.domain.model.Voto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface VotoMapper {
    @Mapping(source = "pautaId", target = "pauta.id")
    @Mapping(source = "cpf", target = "cpf")
    Voto toEntity(VotoDTO dto);

    @Mapping(source = "pauta.id", target = "pautaId")
    @Mapping(source = "cpf", target = "cpf")
    VotoDTO toDTO(Voto entity);
}
