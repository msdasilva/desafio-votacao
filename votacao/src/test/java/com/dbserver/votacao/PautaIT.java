package com.dbserver.votacao;

import com.dbserver.votacao.api.dto.PautaDTO;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import com.dbserver.votacao.domain.service.CpfValidatorClient;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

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
    void mustRegisterPautaWithSuccess() {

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

}
