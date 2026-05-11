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

    private static final int TEMPO_PADRAO_SESSAO_MINUTOS = 1;

    public SessaoDTO abrir(SessaoDTO dto) {

        Pauta pauta = consultarPauta(dto.getPautaId());
        validarSePautaJaPossuiSessao(pauta.getId());
        Sessao sessao = iniciarNovaSessao(pauta, dto.getMinutosValidade());
        return sessaoMapper.toDTO(sessaoRepository.save(sessao));
    }

    private static Sessao iniciarNovaSessao(Pauta pauta, Integer minutosValidade) {
        LocalDateTime abertura = LocalDateTime.now();
        int duracao = (minutosValidade != null) ? minutosValidade : TEMPO_PADRAO_SESSAO_MINUTOS;

        return Sessao.builder()
                .pauta(pauta)
                .dataAbertura(abertura)
                .dataEncerramento(abertura.plusMinutes(duracao))
                .build();
    }

    private void validarSePautaJaPossuiSessao(Long pautaId) {
        if (sessaoRepository.existsByPautaId(pautaId)) {
            throw new IllegalArgumentException("Esta pauta já possui uma sessão de votação.");
        }
    }

    private Pauta consultarPauta(Long pautaId) {
        return pautaRepository.findById(pautaId)
                .orElseThrow(() -> new ResourceNotFoundException("Pauta não encontrada"));
    }

    public SessaoDTO obterPorId(Long id) {
        return sessaoRepository.findById(id)
                .map(sessaoMapper::toDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Pauta não encontrada com ID: " + id));
    }
}
