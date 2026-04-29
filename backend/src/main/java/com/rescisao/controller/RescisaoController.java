package com.rescisao.controller;

import com.rescisao.dto.RescisaoRequest;
import com.rescisao.dto.RescisaoResponse;
import com.rescisao.service.RescisaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rescisao")
@RequiredArgsConstructor
public class RescisaoController {

    private final RescisaoService rescisaoService;

    /**
     * POST /api/rescisao/calcular
     * Calcula as verbas rescisórias com base nos dados do contrato.
     */
    @PostMapping("/calcular")
    public ResponseEntity<RescisaoResponse> calcular(@Valid @RequestBody RescisaoRequest request) {
        RescisaoResponse response = rescisaoService.calcular(request);
        return ResponseEntity.ok(response);
    }
}
