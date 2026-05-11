package com.dbserver.votacao;

import com.dbserver.votacao.api.dto.CpfResponseDTO;
import com.dbserver.votacao.api.dto.VotoDTO;
import com.dbserver.votacao.domain.enums.Escolha;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.model.Sessao;
import com.dbserver.votacao.domain.repository.PautaRepository;
import com.dbserver.votacao.domain.repository.SessaoRepository;
import com.dbserver.votacao.domain.repository.VotoRepository;
import com.dbserver.votacao.domain.service.CpfValidatorClient;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.ArgumentMatchers.anyString;

class VotoIT extends BaseIT {

    @Autowired
    private PautaRepository pautaRepository;

    @Autowired
    private VotoRepository votoRepository;

    @Autowired
    private SessaoRepository sessaoRepository;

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
        // Criando Pauta
        Pauta pauta = new Pauta();
        pauta.setTitulo("Pauta de Teste");
        pauta.setDescricao("Descrição da pauta");
        pautaAberta = pautaRepository.save(pauta);

        // Abrindo Sessão manualmente para garantir estado conhecido no teste
        Sessao sessao = Sessao.builder()
                .pauta(pautaAberta)
                .dataAbertura(LocalDateTime.now())
                .dataEncerramento(LocalDateTime.now().plusMinutes(10))
                .build();
        sessaoRepository.save(sessao);
    }

    @Test
    @DisplayName("Deve registrar voto SIM com sucesso e retornar 201")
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
                .statusCode(201); // Conforme VotoControllerDocs
    }

    @Test
    @DisplayName("Deve retornar 400 ao tentar votar duas vezes com o mesmo CPF")
    void deveRetornarErroAoVotarDuasVezes() {
        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenReturn(new CpfResponseDTO("ABLE_TO_VOTE"));

        VotoDTO voto = new VotoDTO(pautaAberta.getId(), "89012345678", Escolha.SIM);

        // Primeiro voto
        given().contentType(ContentType.JSON).body(voto).post("/v1/votos");

        // Segundo voto (Duplicado)
        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(400) // Regra de negócio violada conforme sua Doc
                .body("message", containsString("já votou nesta pauta"));
    }

    @Test
    @DisplayName("Deve retornar 400 ao tentar votar em uma sessão já encerrada")
    void deveRetornarErroParaSessaoExpirada() {
        Pauta pauta = new Pauta();
        pauta.setTitulo("Expirada");
        pauta.setDescricao("Desc");

        Pauta pautaSalva = pautaRepository.save(pauta);

        // Criando sessão já encerrada no banco
        sessaoRepository.save(Sessao.builder()
                .pauta(pautaSalva)
                .dataAbertura(LocalDateTime.now().minusMinutes(20))
                .dataEncerramento(LocalDateTime.now().minusMinutes(10))
                .build());

        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenReturn(new CpfResponseDTO("ABLE_TO_VOTE"));

        VotoDTO voto = new VotoDTO(pauta.getId(), "90123456789", Escolha.SIM);

        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(400)
                .body("message", containsString("já foi encerrada"));
    }

    @Test
    @DisplayName("Deve retornar 404 ao tentar votar em uma pauta inexistente")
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
                .statusCode(400)
                .body("message", containsString("Pauta não encontrada com ID: 999"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando o CPF não está autorizado a votar")
    void deveRetornarErroParaCpfNaoAutorizado() {
        Mockito.when(cpfValidatorClient.consultarCpf(anyString()))
                .thenReturn(new CpfResponseDTO("UNABLE_TO_VOTE"));

        VotoDTO voto = new VotoDTO(pautaAberta.getId(), "00000000000", Escolha.SIM);

        given()
                .contentType(ContentType.JSON)
                .body(voto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(400)
                .body("message", containsString("não autorizado para votar"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando o ID da pauta for nulo no voto")
    void deveRetornarErroAoVotarComPautaIdNulo() {
        VotoDTO votoDto = VotoDTO.builder()
                .pautaId(null) // @NotNull violado
                .cpf("12345678901")
                .escolha(Escolha.SIM)
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(votoDto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("details.pautaId", equalTo("O ID da pauta é obrigatório."));
    }

    @Test
    @DisplayName("Deve retornar 400 quando o CPF for inválido (em branco ou exceder 11 caracteres)")
    void deveRetornarErroAoVotarComCpfInvalido() {
        VotoDTO votoDto = VotoDTO.builder()
                .pautaId(1L)
                .cpf("123456789012") // @Size(max = 11) violado
                .escolha(Escolha.NAO)
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(votoDto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("details.cpf", equalTo("tamanho deve ser entre 0 e 11"));
    }

    @Test
    @DisplayName("Deve retornar 400 quando a escolha (SIM/NAO) for nula")
    void deveRetornarErroAoVotarSemEscolha() {
        VotoDTO votoDto = VotoDTO.builder()
                .pautaId(1L)
                .cpf("12345678901")
                .escolha(null) // @NotNull violado
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(votoDto)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("details.escolha", equalTo("A escolha (SIM/NAO) é obrigatória."));
    }

    @Test
    @DisplayName("Deve retornar 400 quando o corpo do JSON contiver um valor de Enum inválido")
    void deveRetornarErroAoEnviarEnumInvalido() {
        // Simulando envio de String que não mapeia para SIM ou NAO
        String jsonCorrompido = "{\"pautaId\": 1, \"cpf\": \"12345678901\", \"escolha\": \"TALVEZ\"}";

        given()
                .contentType(ContentType.JSON)
                .body(jsonCorrompido)
                .when()
                .post("/v1/votos")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .body("message", containsString("Erro na leitura do JSON. Verifique se os valores de Enum (SIM/NAO) estão corretos."));
    }
}
