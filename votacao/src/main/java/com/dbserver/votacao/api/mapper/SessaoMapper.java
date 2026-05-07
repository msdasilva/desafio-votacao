package com.dbserver.votacao.api.mapper;

import com.dbserver.votacao.api.dto.SessaoDTO;
import com.dbserver.votacao.domain.model.Sessao;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
@Mapper(componentModel = "spring")
public interface SessaoMapper {

    @Mapping(source = "pauta.id", target = "pautaId")
    SessaoDTO toDTO(Sessao sessao);

    @Mapping(source = "pautaId", target = "pauta.id")
    Sessao toEntity(SessaoDTO sessaoDTO);
}
