package com.dbserver.votacao.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "sessao")
public class Sessao {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "pauta_id", unique = true)
    @JsonIgnore
    private Pauta pauta;

    private LocalDateTime dataAbertura = LocalDateTime.now();

    private LocalDateTime dataEncerramento;

    public boolean isAtiva() {
        return LocalDateTime.now().isBefore(this.dataEncerramento);
    }
}
