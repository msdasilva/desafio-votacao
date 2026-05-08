package com.dbserver.votacao.domain.repository;

import com.dbserver.votacao.domain.model.Sessao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SessaoRepository extends JpaRepository<Sessao, Long> {

    boolean existsByPautaId(Long id);

    Optional<Sessao> findByPautaId(Long id);

    @Query("SELECT s FROM Sessao s WHERE s.dataEncerramento > :agora")
    List<Sessao> findAllAtivas(LocalDateTime agora);

    @Query("SELECT s FROM Sessao s WHERE s.dataEncerramento <= :agora")
    List<Sessao> findAllEncerradas(LocalDateTime agora);

}