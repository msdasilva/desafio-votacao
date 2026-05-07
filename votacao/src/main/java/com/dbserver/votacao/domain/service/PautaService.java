package com.dbserver.votacao.domain.service;

import com.dbserver.votacao.api.dto.PautaDTO;
import com.dbserver.votacao.api.mapper.GenericMapper;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.api.exception.ResourceNotFoundException;
import com.dbserver.votacao.domain.repository.PautaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PautaService {

    private final PautaRepository pautaRepository;
    private final GenericMapper mapper;

    public Pauta criarPauta(PautaDTO pautaDTO) {

        if (pautaRepository.existsByTitulo(pautaDTO.getTitulo())) {
            throw new IllegalArgumentException("Já existe uma pauta cadastrada com este título.");
        }

        Pauta pauta = this.mapper.map(pautaDTO, Pauta.class);

        try {
            Pauta pautaSalva = pautaRepository.saveAndFlush(pauta); // O Flush força a ida ao banco na hora
            return this.pautaRepository.save(pautaSalva);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Erro de consistência: este título acabou de ser ocupado.");
        }

    }

    public PautaDTO buscarPorId(Long id) {
        return pautaRepository.findById(id)
                .map(pauta -> mapper.map(pauta, PautaDTO.class))
                .orElseThrow(() -> new ResourceNotFoundException("Pauta não encontrada com ID: " + id));
    }
}
