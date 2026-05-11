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
    public VotoDTO registrar(VotoDTO dto) {

        validarElegibilidadeEleitor(dto.getCpf());
        Pauta pauta = consultarPauta(dto.getPautaId());
        validarSessao(pauta.getId());
        validarUnicidadeVoto(pauta.getId(), dto.getCpf());

        Voto voto = votoMapper.toEntity(dto);
        voto.setPauta(pauta);

        return votoMapper.toDTO(votoRepository.save(voto));
    }

    private void validarUnicidadeVoto(Long pautaId, String cpf) {
        boolean jaVotou = votoRepository.existsByPautaIdAndCpf(pautaId, cpf);
        if (jaVotou) {
            throw new BusinessException("O CPF " + cpf + " já votou nesta pauta.");
        }
    }

    private void validarSessao(Long pautaId) {
        Sessao sessao = sessaoRepository.findByPautaId(pautaId)
                .orElseThrow(() -> new BusinessException("A votação não está aberta para esta pauta."));

        if (!sessao.isAtiva()) {
            throw new BusinessException("A sessão de votação para esta pauta já foi encerrada.");
        }
    }

    private Pauta consultarPauta(Long pautaId) {
        return pautaRepository.findById(pautaId)
                .orElseThrow(() -> new BusinessException("Pauta não encontrada com ID: " + pautaId));
    }

    private void validarElegibilidadeEleitor(String cpf) {
        CpfResponseDTO response = cpfValidatorClient.consultarCpf(cpf);
        if ("UNABLE_TO_VOTE".equals(response.status())) {
            throw new BusinessException("CPF não autorizado para votar nesta sessão.");
        }
    }
}
