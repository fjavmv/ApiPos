package com.pos.api.web.controller;

import com.pos.api.application.usecase.ConsultarMetodosPagoUseCase;
import com.pos.api.web.dto.MetodoPagoResponse;
import com.pos.api.web.mapper.MetodoPagoResponseMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST de consulta de métodos de pago bajo {@code /api/metodos-pago}.
 * El catálogo se administra por migración y solo se expone para armar los pagos del POS.
 */
@RestController
@RequestMapping("/api/metodos-pago")
public class MetodoPagoController {

    private final ConsultarMetodosPagoUseCase consultarMetodosPagoUseCase;
    private final MetodoPagoResponseMapper responseMapper;

    public MetodoPagoController(ConsultarMetodosPagoUseCase consultarMetodosPagoUseCase,
                                MetodoPagoResponseMapper responseMapper) {
        this.consultarMetodosPagoUseCase = consultarMetodosPagoUseCase;
        this.responseMapper = responseMapper;
    }

    /** Lista los métodos de pago activos ordenados por nombre. */
    @GetMapping
    public ResponseEntity<List<MetodoPagoResponse>> list() {
        List<MetodoPagoResponse> metodos = consultarMetodosPagoUseCase.listarActivos().stream()
                .map(responseMapper::toResponse)
                .toList();
        return ResponseEntity.ok(metodos);
    }
}
