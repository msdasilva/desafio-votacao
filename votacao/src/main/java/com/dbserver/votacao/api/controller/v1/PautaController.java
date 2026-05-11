package com.dbserver.votacao.api.controller.v1;

import com.dbserver.votacao.api.controller.v1.docs.PautaControllerDocs;
import com.dbserver.votacao.api.dto.PautaDTO;
import com.dbserver.votacao.api.dto.PautaResumoDTO;
import com.dbserver.votacao.api.dto.ResultadoVotacaoDTO;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.service.PautaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/pautas")
@RequiredArgsConstructor
public class PautaController implements PautaControllerDocs {

    private final PautaService pautaService;

    @PostMapping
    public ResponseEntity<Pauta> cadastrar(@Valid @RequestBody PautaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(this.pautaService.cadastrar(dto));
    }

    @GetMapping("/{id}/buscar")
    public ResponseEntity<PautaDTO> buscarPorId(@Valid @PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(this.pautaService.buscarPorId(id));
    }

    @GetMapping("/ativas")
    public ResponseEntity<List<PautaResumoDTO>> listarAtivas() {
        return ResponseEntity.status(HttpStatus.OK).body(this.pautaService.listarAtivas());
    }

    @GetMapping("/encerradas")
    public ResponseEntity<List<PautaResumoDTO>> listarEncerradas() {
        return ResponseEntity.status(HttpStatus.OK).body(this.pautaService.listarEncerradas());
    }

    @GetMapping("/{id}/resultado")
    public ResponseEntity<ResultadoVotacaoDTO> obterResultado(@PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(this.pautaService.contabilizarVotacao(id));
    }
}
