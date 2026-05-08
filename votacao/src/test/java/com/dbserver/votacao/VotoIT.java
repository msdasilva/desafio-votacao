package com.dbserver.votacao;

import com.dbserver.votacao.api.dto.*;
import com.dbserver.votacao.api.exception.ResourceNotFoundException;
import com.dbserver.votacao.domain.enums.Escolha;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import com.dbserver.votacao.domain.repository.VotoRepository;
import com.dbserver.votacao.domain.service.CpfValidatorClient;
import com.dbserver.votacao.domain.service.PautaService;
import com.dbserver.votacao.domain.service.SessaoService;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.anyString;

class VotoIT extends BaseIT {

    @Autowired
    private PautaRepository pautaRepository;

    @Autowired
    private VotoRepository votoRepository;

    @Autowired
    private SessaoRepository sessaoRepository;

    @Autowired
    private SessaoService sessaoService;

    @MockitoBean
    private PautaService pautaService;

    @MockitoBean
    private CpfValidatorClient cpfValidatorClient;

    private Pauta pautaAberta;

    @Override
    protected void limparBanco() {
        votoRepository.deleteAll();
        sessaoRepository.deleteAll();
        pautaRepository.deleteAll();
    }

    @BeforeEach
    void setup() {
        Pauta pauta = new Pauta();
        pauta.setTitulo("Pauta de Teste");
        pauta.setDescricao("Descrição da pauta");
        pautaAberta = pautaRepository.save(pauta);

        SessaoDTO sessaoDTO = new SessaoDTO();
        sessaoDTO.setPautaId(pautaAberta.getId());
        sessaoDTO.setId(1L);

        sessaoService.abrirSessao(sessaoDTO);
    }

    @Test
    void deveVotarSimComSucesso() {

        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenReturn(new CpfResponseDTO("ABLE_TO_VOTE"));

        VotoDTO voto = new VotoDTO(pautaAberta.getId(), "67890123456", Escolha.SIM);

        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(201);
    }

    @Test
    void deveVotarNaoComSucesso() {

        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenReturn(new CpfResponseDTO("ABLE_TO_VOTE"));

        VotoDTO voto = new VotoDTO(pautaAberta.getId(), "78901234567", Escolha.NAO);

        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(201);
    }

    @Test
    void deveRetornarErroAoVotarDuasVezes() {

        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenReturn(new CpfResponseDTO("ABLE_TO_VOTE"));

        VotoDTO voto = new VotoDTO(pautaAberta.getId(), "89012345678", Escolha.SIM);

        given().contentType(ContentType.JSON).body(voto).post("/v1/votos");

        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(anyOf(is(400), is(409)))
                .body("message", containsString("O CPF 89012345678 já votou nesta pauta."));
    }

    @Test
    void deveRetornarErroParaSessaoExpirada() {

        Pauta pauta = new Pauta();
        pauta.setTitulo("Expirada");
        pauta.setDescricao("Desc");
        Pauta pautaExpirada = pautaRepository.save(pauta);

        SessaoDTO sessaoDTO = new SessaoDTO();
        sessaoDTO.setPautaId(pautaExpirada.getId());
        sessaoDTO.setMinutosValidade(-1);

        sessaoService.abrirSessao(sessaoDTO);

        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenReturn(new CpfResponseDTO("ABLE_TO_VOTE"));

        VotoDTO voto = new VotoDTO(pautaExpirada.getId(), "90123456789", Escolha.SIM);

        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(400)
                .body("message", containsString("A sessão de votação para esta pauta já foi encerrada."));
    }

    @Test
    void deveRetornar404ParaPautaInexistente() {

        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenReturn(new CpfResponseDTO("ABLE_TO_VOTE"));

        VotoDTO voto = new VotoDTO(999L, "01234567890", Escolha.SIM);

        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(400);
    }

    @Test
    void deveRetornarErroParaCpfInvalido() {

        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenThrow(new ResourceNotFoundException("CPF inválido ou não encontrado"));

        VotoDTO voto = new VotoDTO(pautaAberta.getId(), "00000000000", Escolha.SIM);

        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(404)
                .body("message", containsString("CPF inválido ou não encontrado"));
    }

    @Test
    void deveVotarComSucessoCpfValido() {

        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenReturn(new CpfResponseDTO("ABLE_TO_VOTE"));

        VotoDTO voto = new VotoDTO(pautaAberta.getId(), "12345678901", Escolha.SIM);

        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(201);
    }

    @Test
    void deveListarPautasAtivasComSucesso() {
        PautaResumoDTO pautaAtiva = new PautaResumoDTO(1L, "Pauta Ativa", LocalDateTime.now(), true);
        Mockito.when(pautaService.buscarPautasAtivas()).thenReturn(List.of(pautaAtiva));

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/v1/pautas/ativas")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].id", is(1))
                .body("[0].titulo", is("Pauta Ativa"))
                .body("[0].aberta", is(true));
    }

    @Test
    void deveListarPautasEncerradasComSucesso() {
        PautaResumoDTO pautaEncerrada = new PautaResumoDTO(2L, "Pauta Velha", LocalDateTime.now().minusDays(1), false);
        Mockito.when(pautaService.buscarPautasEncerradas()).thenReturn(List.of(pautaEncerrada));

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/v1/pautas/encerradas")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].aberta", is(false));
    }

    @Test
    void deveObterResultadoDaVotacaoComSucesso() {
        Long pautaId = 1L;
        ResultadoVotacaoDTO resultadoMock = new ResultadoVotacaoDTO(
                "Reforma da Sede", 10L, 5L, 15L, "APROVADA"
        );

        Mockito.when(pautaService.contabilizarVotacao(pautaId)).thenReturn(resultadoMock);

        given()
                .contentType(ContentType.JSON)
                .pathParam("id", pautaId)
                .when()
                .get("/v1/pautas/{id}/resultado")
                .then()
                .statusCode(200)
                .body("titulo", is("Reforma da Sede"))
                .body("votosSim", is(10))
                .body("votosNao", is(5))
                .body("totalVotos", is(15))
                .body("statusFinal", is("APROVADA"));
    }
}
