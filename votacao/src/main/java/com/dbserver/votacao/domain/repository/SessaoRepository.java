package com.dbserver.votacao.domain.repository;

import com.dbserver.votacao.domain.model.Sessao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessaoRepository extends JpaRepository<Sessao, Long> {
    boolean existsByPautaId(Long id);
}