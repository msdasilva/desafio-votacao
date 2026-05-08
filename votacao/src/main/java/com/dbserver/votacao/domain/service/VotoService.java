package com.dbserver.votacao.domain.service;

import com.dbserver.votacao.api.dto.CpfResponseDTO;
import com.dbserver.votacao.api.dto.VotoDTO;
import com.dbserver.votacao.api.exception.BusinessException;
import com.dbserver.votacao.api.mapper.VotoMapper;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.model.Sessao;
import com.dbserver.votacao.domain.model.Voto;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import com.dbserver.votacao.domain.repository.VotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VotoService {

    private final VotoRepository votoRepository;
    private final PautaRepository pautaRepository;
    private final SessaoRepository sessaoRepository;
    private final VotoMapper votoMapper;
    private final CpfValidatorClient cpfValidatorClient;

    @Transactional
    public VotoDTO registrarVoto(VotoDTO votoDTO) {

        Voto voto = votoMapper.toEntity(votoDTO);

        validarStatusCpf(voto.getCpf());
        Long pautaId = voto.getPauta().getId();
        Pauta pauta = buscarPauta(pautaId);
        Sessao sessao = validarSessaoAbertaParaPauta(pautaId);
        validarSessaoAtiva(sessao);
        validarJaVotou(pautaId, voto);
        voto.setPauta(pauta);

        return votoMapper.toDTO(votoRepository.save(voto));
    }

    private void validarJaVotou(Long pautaId, Voto voto) {
        boolean jaVotou = votoRepository.existsByPautaIdAndCpf(pautaId, voto.getCpf());
        if (jaVotou) {
            throw new BusinessException("O CPF " + voto.getCpf() + " já votou nesta pauta.");
        }
    }

    private static void validarSessaoAtiva(Sessao sessao) {
        if (!sessao.isAtiva()) {
            throw new BusinessException("A sessão de votação para esta pauta já foi encerrada.");
        }
    }

    private Sessao validarSessaoAbertaParaPauta(Long pautaId) {
        return sessaoRepository.findByPautaId(pautaId)
                .orElseThrow(() -> new BusinessException("A votação não está aberta para esta pauta."));
    }

    private Pauta buscarPauta(Long pautaId) {
        return pautaRepository.findById(pautaId)
                .orElseThrow(() -> new BusinessException("Pauta não encontrada com ID: " + pautaId));
    }

    private void validarStatusCpf(String cpf) {
        CpfResponseDTO response = cpfValidatorClient.consultarCpf(cpf);
        if ("UNABLE_TO_VOTE".equals(response.status())) {
            throw new BusinessException("CPF não autorizado para votar nesta sessão.");
        }
    }
}
