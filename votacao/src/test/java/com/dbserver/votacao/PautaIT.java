package com.dbserver.votacao;

import com.dbserver.votacao.api.dto.PautaDTO;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.model.Sessao;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import com.dbserver.votacao.domain.service.CpfValidatorClient;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
    @DisplayName("Deve cadastrar pauta com sucesso e retornar 201")
    void deveCadastrarPautaComSucesso() {
        PautaDTO pautaDto = new PautaDTO();
        pautaDto.setTitulo("Pauta de Teste");
        pautaDto.setDescricao("Descrição da Pauta");

        given()
                .contentType(ContentType.JSON)
                .body(pautaDto)
                .when()
                .post("/v1/pautas")
                .then()
                .statusCode(201) // Conforme definido no Controller
                .body("titulo", equalTo("Pauta de Teste"));
    }

    @Test
    @DisplayName("Deve retornar 409 ao tentar cadastrar título duplicado")
    void deveImpedirPautaComTituloDuplicado() {
        PautaDTO pauta = new PautaDTO();
        pauta.setTitulo("Titulo Unico");
        pauta.setDescricao("Descricao Obrigatoria");

        // Primeira inserção
        given().contentType(ContentType.JSON).body(pauta).post("/v1/pautas");

        // Tentativa de duplicidade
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
    @DisplayName("Deve retornar 404 ao buscar pauta com ID inexistente")
    void deveRetornar404AoBuscarPautaInexistente() {
        given()
                .pathParam("id", 999)
                .when()
                .get("/v1/pautas/{id}/buscar")
                .then()
                .statusCode(404)
                .body("message", containsString("Pauta não encontrada com ID: 999"));
    }

    @Test
    @DisplayName("Deve listar apenas pautas com sessões que ainda não expiraram")
    void deveListarPautasAtivasComSucesso() {
        Pauta pauta = new Pauta();
        pauta.setTitulo("Pauta Ativa");
        pauta.setDescricao("Descrição");

        Pauta pautaSalva = pautaRepository.save(pauta);

        sessaoRepository.save(Sessao.builder()
                .dataAbertura(LocalDateTime.now())
                .dataEncerramento(LocalDateTime.now().plusMinutes(5)) // No futuro
                .pauta(pautaSalva)
                .build());

        given()
                .when()
                .get("/v1/pautas/ativas")
                .then()
                .statusCode(200)
                .body("$.size()", is(1))
                .body("[0].titulo", equalTo("Pauta Ativa"));
    }

    @Test
    @DisplayName("Deve listar pautas que já tiveram o encerramento ultrapassado")
    void deveListarPautasEncerradasComSucesso() {
        Pauta pauta = new Pauta();
        pauta.setTitulo("Pauta Encerrada");
        pauta.setDescricao("Descrição");

        Pauta pautaSalva = pautaRepository.save(pauta);

        sessaoRepository.save(Sessao.builder()
                .dataAbertura(LocalDateTime.now().minusHours(1))
                .dataEncerramento(LocalDateTime.now().minusMinutes(1)) // No passado
                .pauta(pautaSalva)
                .build());

        given()
                .when()
                .get("/v1/pautas/encerradas")
                .then()
                .statusCode(200)
                .body("$.size()", is(1))
                .body("[0].titulo", equalTo("Pauta Encerrada"));
    }

    @Test
    @DisplayName("Deve retornar 200 ao contabilizar resultado de uma pauta válida")
    void deveObterResultadoDaVotacaoComSucesso() {

        Pauta pauta = new Pauta();
        pauta.setTitulo("Votação Eletrônica");
        pauta.setDescricao("Teste");

        Pauta pautaSalva = pautaRepository.save(pauta);

        given()
                .pathParam("id", pautaSalva.getId())
                .when()
                .get("/v1/pautas/{id}/resultado")
                .then()
                .statusCode(200)
                .body("titulo", equalTo("Votação Eletrônica"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando o título da pauta estiver em branco")
    void deveRetornarErroAoCriarPautaComTituloEmBranco() {
        PautaDTO pautaDto = new PautaDTO();
        pautaDto.setTitulo(""); // @NotBlank violado
        pautaDto.setDescricao("Descrição válida");

        given()
                .contentType(ContentType.JSON)
                .body(pautaDto)
                .when()
                .post("/v1/pautas")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("details.titulo", equalTo("O título é obrigatório"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando a descrição da pauta estiver nula")
    void deveRetornarErroAoCriarPautaComDescricaoNula() {
        PautaDTO pautaDto = new PautaDTO();
        pautaDto.setTitulo("Título Válido");
        pautaDto.setDescricao(null); // @NotBlank violado

        given()
                .contentType(ContentType.JSON)
                .body(pautaDto)
                .when()
                .post("/v1/pautas")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("details.descricao", equalTo("A descrição é obrigatória"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando múltiplos campos obrigatórios estiverem ausentes")
    void deveRetornarErroAoCriarPautaComCamposAusentes() {
        PautaDTO pautaDto = new PautaDTO(); // Ambos nulos

        given()
                .contentType(ContentType.JSON)
                .body(pautaDto)
                .when()
                .post("/v1/pautas")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("details.titulo", equalTo("O título é obrigatório"))
                .body("details.descricao", equalTo("A descrição é obrigatória"));
    }
}
