package com.dbserver.votacao.domain.service;

import com.dbserver.votacao.api.dto.SessaoDTO;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.model.Sessao;
import com.dbserver.votacao.api.mapper.SessaoMapper;
import com.dbserver.votacao.api.exception.ResourceNotFoundException;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SessaoService {

    private final PautaRepository pautaRepository;
    private final SessaoRepository sessaoRepository;
    private final SessaoMapper sessaoMapper;

    public SessaoDTO abrirSessao(SessaoDTO dto) {

        Pauta pauta = buscarPauta(dto);
        validarSessao(pauta);
        Sessao sessao = construirSessao(dto, pauta);
        return sessaoMapper.toDTO(sessaoRepository.save(sessao));
    }

    private static Sessao construirSessao(SessaoDTO dto, Pauta pauta) {
        Sessao sessao = new Sessao();
        sessao.setPauta(pauta);
        sessao.setDataAbertura(LocalDateTime.now());

        int minutos = (dto.getMinutosValidade() != null) ? dto.getMinutosValidade() : 1;
        sessao.setDataEncerramento(sessao.getDataAbertura().plusMinutes(minutos));
        return sessao;
    }

    private void validarSessao(Pauta pauta) {
        if (sessaoRepository.existsByPautaId(pauta.getId())) {
            throw new IllegalArgumentException("Esta pauta já possui uma sessão de votação.");
        }
    }

    private Pauta buscarPauta(SessaoDTO dto) {
        return pautaRepository.findById(dto.getPautaId())
                .orElseThrow(() -> new ResourceNotFoundException("Pauta não encontrada"));
    }

    public SessaoDTO buscarPorId(Long id) {
        return sessaoRepository.findById(id)
                .map(sessaoMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Pauta não encontrada com ID: " + id));
    }
}
