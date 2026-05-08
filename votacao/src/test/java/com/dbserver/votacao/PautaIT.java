package com.dbserver.votacao;

import com.dbserver.votacao.api.dto.PautaDTO;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.model.Sessao;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import com.dbserver.votacao.domain.service.CpfValidatorClient;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class PautaIT extends BaseIT {

    @Autowired
    private PautaRepository pautaRepository;

    @Autowired
    private SessaoRepository sessaoRepository;

    @MockitoBean
    private CpfValidatorClient cpfValidatorClient;

    @Override
    protected void limparBanco() {
        sessaoRepository.deleteAll();
        pautaRepository.deleteAll();
    }

    @Test
    void deveCadastrarPautaComSucesso() {

        // Arrange
        PautaDTO pautaDto = new PautaDTO();
        pautaDto.setTitulo("Pauta de Teste");
        pautaDto.setDescricao("Descrição da Pauta");

        // Act & Assert
        given()
                .contentType(ContentType.JSON)
                .body(pautaDto)
                .when()
                .post("/v1/pautas")
                .then()
                .statusCode(201)
                .body("titulo", equalTo("Pauta de Teste"))
                .body("descricao", equalTo("Descrição da Pauta"));
    }

    @Test
    void deveRetornarErroAoCriarPautaSemTitulo() {

        // Arrange
        PautaDTO pautaDto = new PautaDTO();
        pautaDto.setDescricao("Descrição da Pauta");

        // Act & Assert
        given()
                .contentType(ContentType.JSON)
                .body(pautaDto)
                .when()
                .post("/v1/pautas")
                .then()
                .statusCode(400)
                .body("error", equalTo("Validation Error"))
                .body("details.titulo", equalTo("O título é obrigatório"));
    }

    @Test
    void deveRetornar404AoBuscarPautaInexistente() {

        // Act & Assert
        given()
                .pathParam("id", 999)
                .when()
                .get("/v1/pautas/{id}/buscar")
                .then()
                .statusCode(404)
                .body("error", equalTo("Not Found"));
    }

    @Test
    void deveImpedirPautaComTituloDuplicado() {

        // Arrange
        PautaDTO pauta = new PautaDTO();
        pauta.setTitulo("Titulo Unico");
        pauta.setDescricao("Descricao Obrigatoria");

        // Act
        given().contentType(ContentType.JSON).body(pauta).post("/v1/pautas");

        // Act & Assert
        given()
                .contentType(ContentType.JSON)
                .body(pauta)
                .when()
                .post("/v1/pautas")
                .then()
                .statusCode(400)
                .body("message", equalTo("Já existe uma pauta cadastrada com este título."));
    }

    @Test
    void deveListarPautasAtivasComSucesso() {
        // ARRANGE - Criação da massa
        Pauta pautaAtiva = new Pauta();
        pautaAtiva.setTitulo("Pauta Ativa");
        pautaAtiva.setDescricao("Descrição Ativa");

        Pauta pautaSalva = pautaRepository.save(pautaAtiva);

        Sessao sessaoAtiva = new Sessao();
        sessaoAtiva.setDataAbertura(LocalDateTime.now());
        sessaoAtiva.setDataEncerramento(LocalDateTime.now().plusMinutes(3));
        sessaoAtiva.setPauta(pautaSalva);

        sessaoRepository.save(sessaoAtiva);

        // ACT & ASSERT
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/v1/pautas/ativas")
                .then()
                .statusCode(200)
                .body("$.size()", is(1))
                .body("[0].titulo", equalTo("Pauta Ativa"));
    }

    @Test
    void deveListarPautasEncerradasComSucesso() {
        // ARRANGE
        Pauta pautaInativa = new Pauta();
        pautaInativa.setTitulo("Pauta Encerrada");
        pautaInativa.setDescricao("Descrição Encerrada");

        Pauta pautaSalvaInativa = pautaRepository.save(pautaInativa);

        Sessao sessaoInativa = new Sessao();
        sessaoInativa.setDataAbertura(LocalDateTime.now());
        sessaoInativa.setDataEncerramento(LocalDateTime.now());
        sessaoInativa.setPauta(pautaSalvaInativa);

        sessaoRepository.save(sessaoInativa);

        // ACT & ASSERT
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/v1/pautas/encerradas")
                .then()
                .statusCode(200)
                .body("$.size()", is(1))
                .body("[0].titulo", equalTo("Pauta Encerrada"));
    }

    @Test
    void deveObterResultadoDaVotacaoComSucesso() {
        // ARRANGE - Criando pauta com votos simulados
        Pauta pauta = new Pauta();
        pauta.setTitulo("Votação Eletrônica");
        pauta.setDescricao("Teste de Resultado");
        pauta = pautaRepository.save(pauta);

        // ACT & ASSERT
        given()
                .pathParam("id", pauta.getId())
                .contentType(ContentType.JSON)
                .when()
                .get("/v1/pautas/{id}/resultado")
                .then()
                .statusCode(200);
    }
}
