package com.dbserver.votacao;

import com.dbserver.votacao.api.dto.SessaoDTO;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import com.dbserver.votacao.domain.service.CpfValidatorClient;
import com.dbserver.votacao.domain.service.SessaoService;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class SessaoIT extends BaseIT {

    @Autowired
    private PautaRepository pautaRepository;

    @Autowired
    private SessaoRepository sessaoRepository;

    @Autowired
    private SessaoService sessaoService;

    @MockitoBean
    private CpfValidatorClient cpfValidatorClient;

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
    void deveAbrirSessaoComTempoPadrao() {

        Pauta pauta = new Pauta();
        pauta.setTitulo("Pauta para Sessao");
        pauta.setDescricao("Descricao");
        pauta = pautaRepository.save(pauta);

        SessaoDTO sessaoDTO = new SessaoDTO();
        sessaoDTO.setPautaId(pauta.getId());

        given()
                .contentType(ContentType.JSON)
                .body(sessaoDTO)
                .when()
                    .post("/v1/sessoes")
                .then()
                    .statusCode(201)
                    .body("pautaId", equalTo(pauta.getId().intValue()))
                    .body("dataEncerramento", notNullValue());
    }

    @Test
    void deveRetornarErroAoAbrirSessaoParaPautaInexistente() {

        SessaoDTO sessaoDTO = new SessaoDTO();
        sessaoDTO.setPautaId(999L);

        given()
                .contentType(ContentType.JSON)
                .body(sessaoDTO)
                .when()
                    .post("/v1/sessoes")
                .then()
                    .statusCode(404)
                    .body("message", containsString("Pauta não encontrada"));
    }

    @Test
    void deveAbrirSessaoComTempoCustomizado() {
        SessaoDTO dto = new SessaoDTO();
        dto.setPautaId(pautaExistente.getId());
        dto.setMinutosValidade(10);

        given()
                .contentType(ContentType.JSON)
                .body(dto)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(201)
                .body("dataEncerramento", containsString(LocalDateTime.now().plusMinutes(10).toString().substring(0, 16)));
    }

    @Test
    void deveRetornar404AoAbrirSessaoParaPautaInexistente() {
        SessaoDTO dto = new SessaoDTO();
        dto.setPautaId(999L);

        given()
                .contentType(ContentType.JSON)
                .body(dto)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(404);
    }

    @Test
    void deveRetornarErroAoAbrirDuasSessoesParaMesmaPauta() {
        SessaoDTO dto = new SessaoDTO();
        dto.setPautaId(pautaExistente.getId());

        // Abre a primeira vez
        sessaoService.abrirSessao(dto);

        // Tenta abrir a segunda vez
        given()
                .contentType(ContentType.JSON)
                .body(dto)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(anyOf(is(400), is(409)));
    }

    @Test
    void deveRetornar400QuandoMinutosValidadeForNegativo() {
        SessaoDTO dto = new SessaoDTO();
        dto.setPautaId(pautaExistente.getId());
        dto.setMinutosValidade(-5);

        given()
                .contentType(ContentType.JSON)
                .body(dto)
                .when()
                .post("/v1/sessoes")
                .then()
                .statusCode(400)
                .body("details.minutosValidade", containsString("O tempo de validade deve ser maior que zero"));
    }

    @Test
    void deveRetornar404AoBuscarSessaoInexistente() {

        // Act & Assert
        given()
                .pathParam("id", 999)
                .when()
                .get("/v1/sessoes/{id}/buscar")
                .then()
                .statusCode(404)
                .body("error", equalTo("Not Found"));
    }
}
