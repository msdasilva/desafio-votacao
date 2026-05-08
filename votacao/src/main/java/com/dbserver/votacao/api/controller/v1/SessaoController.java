package com.dbserver.votacao.api.controller.v1;

import com.dbserver.votacao.api.controller.v1.docs.SessaoControllerDocs;
import com.dbserver.votacao.api.dto.SessaoDTO;
import com.dbserver.votacao.domain.service.SessaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/sessoes")
@RequiredArgsConstructor
public class SessaoController implements SessaoControllerDocs {

    private final SessaoService sessaoService;

    @PostMapping
    public ResponseEntity<SessaoDTO> abrirSessao(@Valid @RequestBody SessaoDTO sessaoDTO) {
        SessaoDTO sessaoAberta = this.sessaoService.abrirSessao(sessaoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(sessaoAberta);
    }

    @GetMapping("/{id}/buscar")
    public ResponseEntity<SessaoDTO> buscarSessao(@Valid @PathVariable Long id) {
        return ResponseEntity.status(HttpStatus.OK).body(this.sessaoService.buscarPorId(id));
    }
}
