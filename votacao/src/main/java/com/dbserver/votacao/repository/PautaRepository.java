package com.dbserver.votacao.repository;

import com.dbserver.votacao.domain.Pauta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PautaRepository extends JpaRepository<Pauta, Long> {
    boolean existsByTitulo(String titulo);
}
