package com.dbserver.votacao;

import com.dbserver.votacao.api.dto.CpfResponseDTO;
import com.dbserver.votacao.api.exception.ResourceNotFoundException;
import com.dbserver.votacao.domain.service.CpfValidatorFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class CpfValidatorFacadeTest {

    @InjectMocks
    private CpfValidatorFacade cpfValidatorFacade;

    @Mock
    private Random randomMock;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Injetando o mock do Random via Reflection para garantir o controle total do sorteio
        ReflectionTestUtils.setField(cpfValidatorFacade, "random", randomMock);
    }

    @Test
    @DisplayName("Deve retornar ABLE_TO_VOTE quando o sorteio for 0")
    void deveRetornarAbleToVote() {
        when(randomMock.nextInt(3)).thenReturn(0);

        CpfResponseDTO response = cpfValidatorFacade.consultarCpf("12345678901");

        assertNotNull(response);
        assertEquals("ABLE_TO_VOTE", response.status());
    }

    @Test
    @DisplayName("Deve retornar UNABLE_TO_VOTE quando o sorteio for 1")
    void deveRetornarUnableToVote() {
        when(randomMock.nextInt(3)).thenReturn(1);

        CpfResponseDTO response = cpfValidatorFacade.consultarCpf("12345678901");

        assertNotNull(response);
        assertEquals("UNABLE_TO_VOTE", response.status());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando o sorteio for 2 (default)")
    void deveLancarExceptionQuandoCpfInvalido() {
        when(randomMock.nextInt(3)).thenReturn(2);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            cpfValidatorFacade.consultarCpf("12345678901");
        });

        assertEquals("CPF inválido ou não encontrado", exception.getMessage());
    }
}
