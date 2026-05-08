package com.dbserver.votacao.domain.repository;

import com.dbserver.votacao.domain.enums.Escolha;
import com.dbserver.votacao.domain.model.Voto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VotoRepository extends JpaRepository<Voto, Long> {
    boolean existsByPautaIdAndCpf(Long pautaId, String cpf);
    long countByPautaIdAndEscolha(Long pautaId, Escolha escolha);
}
