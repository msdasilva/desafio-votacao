package com.dbserver.votacao.api.controller.v1;

import com.dbserver.votacao.api.dto.PautaDTO;
import com.dbserver.votacao.domain.model.Pauta;
import com.dbserver.votacao.domain.service.PautaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/pautas")
@RequiredArgsConstructor
public class PautaController {

    private final PautaService pautaService;

    @PostMapping
    public ResponseEntity<Pauta> criarPauta(@Valid @RequestBody PautaDTO pautaDto) {
        Pauta pauta = this.pautaService.criarPauta(pautaDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(pauta);
    }

    @GetMapping("/{id}/buscar")
    public ResponseEntity<PautaDTO> buscarPauta(@Valid @PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(this.pautaService.buscarPorId(id));
    }
}
