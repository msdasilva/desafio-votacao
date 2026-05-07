package com.dbserver.votacao.domain.model;

import com.dbserver.votacao.domain.enums.Escolha;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(columnNames = {"pauta_id", "cpf"})
})
public class Voto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 11)
    private String cpf;

    private Escolha escolha;

    @ManyToOne
    @JoinColumn(name = "pauta_id")
    @JsonIgnore
    private Pauta pauta;

}
