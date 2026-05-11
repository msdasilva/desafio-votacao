package com.dbserver.votacao;

import com.dbserver.votacao.api.dto.SessaoDTO;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import com.dbserver.votacao.domain.service.SessaoService;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class SessaoIT extends BaseIT {

    @Autowired
    private PautaRepository pautaRepository;

    @Autowired
    private SessaoRepository sessaoRepository;

    @Autowired
    private SessaoService sessaoService;

    private Pauta pautaExistente;

    @Override
    protected void limparBanco() {
        sessaoRepository.deleteAll();
        pautaRepository.deleteAll();
    }

    @BeforeEach
    void setup() {
        Pauta pauta = new Pauta();
        pauta.setTitulo("Pauta de Teste");
        pauta.setDescricao("Descrição da pauta");
        pautaExistente = pautaRepository.save(pauta);
    }

    @Test
    @DisplayName("Deve abrir sessão com tempo padrão (1 min) e retornar 201")
    void deveAbrirSessaoComTempoPadrao() {
        SessaoDTO sessaoDTO = new SessaoDTO();
        sessaoDTO.setPautaId(pautaExistente.getId());

        given()
                .contentType(ContentType.JSON)
                .body(sessaoDTO)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(201) // Alinhado com SessaoControllerDocs
                .body("pautaId", equalTo(pautaExistente.getId().intValue()))
                .body("dataEncerramento", notNullValue());
    }

    @Test
    @DisplayName("Deve abrir sessão com tempo customizado e validar data de encerramento")
    void deveAbrirSessaoComTempoCustomizado() {
        int minutos = 10;
        SessaoDTO dto = new SessaoDTO();
        dto.setPautaId(pautaExistente.getId());
        dto.setMinutosValidade(minutos);

        // Ajustado para evitar erro de milissegundos na comparação de String
        String minutoEsperado = LocalDateTime.now().plusMinutes(minutos)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));

        given()
                .contentType(ContentType.JSON)
                .body(dto)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(201)
                .body("dataEncerramento", containsString(minutoEsperado));
    }

    @Test
    @DisplayName("Deve retornar 404 ao tentar abrir sessão para pauta inexistente")
    void deveRetornar404AoAbrirSessaoParaPautaInexistente() {
        SessaoDTO sessaoDTO = new SessaoDTO();
        sessaoDTO.setPautaId(999L);

        given()
                .contentType(ContentType.JSON)
                .body(sessaoDTO)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(404) // Conforme SessaoControllerDocs
                .body("message", equalTo("Pauta não encontrada"));
    }

    @Test
    @DisplayName("Deve retornar 400 ao tentar abrir segunda sessão para a mesma pauta")
    void deveRetornarErroAoAbrirDuasSessoesParaMesmaPauta() {
        SessaoDTO dto = new SessaoDTO();
        dto.setPautaId(pautaExistente.getId());

        // Abre a primeira vez via Service
        sessaoService.abrir(dto);

        // Tenta abrir a segunda vez via API
        given()
                .contentType(ContentType.JSON)
                .body(dto)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(400) // Conforme sua regra de IllegalArgumentException
                .body("message", equalTo("Esta pauta já possui uma sessão de votação."));
    }

    @Test
    @DisplayName("Deve retornar 404 ao buscar sessão inexistente")
    void deveRetornar404AoBuscarSessaoInexistente() {
        given()
                .pathParam("id", 888)
                .when()
                .get("/v1/sessoes/{id}/buscar")
                .then()
                .statusCode(404)
                .body("message", containsString("Pauta não encontrada com ID: 888"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando o ID da pauta for nulo")
    void deveRetornarErroAoAbrirSessaoComPautaIdNulo() {
        SessaoDTO sessaoDto = new SessaoDTO();
        sessaoDto.setPautaId(null); // @NotNull violado
        sessaoDto.setMinutosValidade(5);

        given()
                .contentType(ContentType.JSON)
                .body(sessaoDto)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("details.pautaId", containsString("O ID da pauta é obrigatório para abrir uma sessão"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando os minutos de validade forem zero ou negativos")
    void deveRetornarErroAoAbrirSessaoComMinutosInvalidos() {
        SessaoDTO sessaoDto = new SessaoDTO();
        sessaoDto.setPautaId(1L);
        sessaoDto.setMinutosValidade(0); // @Positive violado (deve ser > 0)

        given()
                .contentType(ContentType.JSON)
                .body(sessaoDto)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("details.minutosValidade", containsString("O tempo de validade deve ser maior que zero"));
    }

    @Test
    @DisplayName("Deve aceitar a requisição quando minutosValidade for nulo (assumindo valor padrão no Service)")
    void deveAceitarSessaoComMinutosValidadeNulo() {
        // Como não há @NotNull em minutosValidade, o Bean Validation deve passar
        // e o seu Service deve aplicar o default de 1 minuto.

        SessaoDTO sessaoDto = new SessaoDTO();
        sessaoDto.setPautaId(1L);
        sessaoDto.setMinutosValidade(null);

        // Nota: Este teste pode retornar 404 se a pauta 1 não existir,
        // mas o foco aqui é que ele NÃO retorne 400 (Validation Error).
        given()
                .contentType(ContentType.JSON)
                .body(sessaoDto)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(not(HttpStatus.BAD_REQUEST.value()));
    }
}
