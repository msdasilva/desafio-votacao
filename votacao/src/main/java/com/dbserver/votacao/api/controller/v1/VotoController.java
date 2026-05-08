package com.dbserver.votacao.api.controller.v1;

import com.dbserver.votacao.api.controller.v1.docs.VotoControllerDocs;
import com.dbserver.votacao.api.dto.VotoDTO;
import com.dbserver.votacao.domain.service.VotoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/votos")
@RequiredArgsConstructor
public class VotoController implements VotoControllerDocs {

    private final VotoService votoService;

    @PostMapping
    public ResponseEntity<VotoDTO> registrarVoto(@Valid @RequestBody VotoDTO votoDTO) {
        VotoDTO voteRegistration = this.votoService.registrarVoto(votoDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(voteRegistration);
    }
}
