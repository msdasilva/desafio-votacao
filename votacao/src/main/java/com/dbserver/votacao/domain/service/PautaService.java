package com.dbserver.votacao.domain.service;

import com.dbserver.votacao.api.dto.PautaDTO;
import com.dbserver.votacao.api.dto.PautaResumoDTO;
import com.dbserver.votacao.api.dto.ResultadoVotacaoDTO;
import com.dbserver.votacao.api.mapper.GenericMapper;
import com.dbserver.votacao.domain.enums.Escolha;
import com.dbserver.votacao.domain.enums.ResultadoVotacao;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.api.exception.ResourceNotFoundException;
import com.dbserver.votacao.domain.model.Sessao;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import com.dbserver.votacao.domain.repository.VotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PautaService {

    private final PautaRepository pautaRepository;
    private final SessaoRepository sessaoRepository;
    private final VotoRepository votoRepository;
    private final GenericMapper mapper;

    public Pauta criarPauta(PautaDTO pautaDTO) {
        validarPauta(pautaDTO);
        Pauta pauta = this.mapper.map(pautaDTO, Pauta.class);
        return salvarPauta(pauta);
    }

    private Pauta salvarPauta(Pauta pauta) {
        try {
            Pauta pautaSalva = pautaRepository.saveAndFlush(pauta);
            return this.pautaRepository.save(pautaSalva);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Erro de consistência: este título acabou de ser ocupado.");
        }
    }

    private void validarPauta(PautaDTO pautaDTO) {
        if (pautaRepository.existsByTitulo(pautaDTO.getTitulo())) {
            throw new IllegalArgumentException("Já existe uma pauta cadastrada com este título.");
        }
    }

    public PautaDTO buscarPorId(Long id) {
        return pautaRepository.findById(id)
                .map(pauta -> mapper.map(pauta, PautaDTO.class))
                .orElseThrow(() -> new ResourceNotFoundException("Pauta não encontrada com ID: " + id));
    }

    @Cacheable(value = "resultados", key = "#pautaId")
    public ResultadoVotacaoDTO contabilizarVotacao(Long pautaId) {
        Pauta pauta = pautaRepository.findById(pautaId)
                .orElseThrow(() -> new ResourceNotFoundException("Pauta não encontrada"));

        long totalSim = votoRepository.countByPautaIdAndEscolha(pautaId, Escolha.SIM);
        long totalNao = votoRepository.countByPautaIdAndEscolha(pautaId, Escolha.NAO);

        String resultadoVotacao = String.valueOf(buscarResultaVotacao(totalSim, totalNao));

        return new ResultadoVotacaoDTO(
                pauta.getTitulo(),
                totalSim,
                totalNao,
                totalSim + totalNao,
                resultadoVotacao
        );
    }

    private static ResultadoVotacao buscarResultaVotacao(long totalSim, long totalNao) {
        if(totalSim > totalNao) {
            return ResultadoVotacao.APROVADA;
        }
        return (totalNao > totalSim) ? ResultadoVotacao.REPROVADA : ResultadoVotacao.EMPATE;

    }

    @Cacheable(value = "pautas-ativas")
    public List<PautaResumoDTO> buscarPautasAtivas() {
        List<Sessao> sessoesAtivas = sessaoRepository.findAllAtivas(LocalDateTime.now());
        return sessoesAtivas.stream()
                .map(sessao -> {
                    Pauta pauta = sessao.getPauta();
                    return new PautaResumoDTO(
                            pauta.getId(),
                            pauta.getTitulo(),
                            sessao.getDataAbertura(),
                            true
                    );
                })
                .toList();
    }

    @Cacheable(value = "pautas-encerradas")
    public List<PautaResumoDTO> buscarPautasEncerradas() {
        List<Sessao> sessoesEncerradas = sessaoRepository.findAllEncerradas(LocalDateTime.now());
        return sessoesEncerradas.stream()
                .map(sessao -> {
                    Pauta pauta = sessao.getPauta();
                    return new PautaResumoDTO(
                            pauta.getId(),
                            pauta.getTitulo(),
                            sessao.getDataAbertura(),
                            true
                    );
                })
                .toList();
    }
}
