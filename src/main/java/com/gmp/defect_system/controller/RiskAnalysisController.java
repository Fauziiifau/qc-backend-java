package com.gmp.defect_system.controller;

import com.gmp.defect_system.dto.FmeaItemResponse;
import com.gmp.defect_system.dto.PokaYokeRequest;
import com.gmp.defect_system.dto.RiskAnalysisResponse;
import com.gmp.defect_system.service.RiskAnalysisService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/risk-analysis")
public class RiskAnalysisController {

    private final RiskAnalysisService riskAnalysisService;

    public RiskAnalysisController(RiskAnalysisService riskAnalysisService) {
        this.riskAnalysisService = riskAnalysisService;
    }

    /** Default periode: 1 Januari tahun berjalan sampai hari ini. */
    @GetMapping
    public ResponseEntity<RiskAnalysisResponse> analyze(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Long partId) {
        LocalDate end = endDate == null ? LocalDate.now() : endDate;
        LocalDate start = startDate == null ? end.withDayOfYear(1) : startDate;
        if (start.isAfter(end)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tanggal mulai tidak boleh setelah tanggal akhir");
        }
        return ResponseEntity.ok(riskAnalysisService.analyze(start, end, partId));
    }

    @PatchMapping("/items/{itemId}/poka-yoke")
    public ResponseEntity<FmeaItemResponse> updatePokaYoke(@PathVariable Long itemId,
                                                           @RequestBody PokaYokeRequest request,
                                                           Authentication auth) {
        return ResponseEntity.ok(riskAnalysisService.updatePokaYoke(itemId, request.pokaYoke(), auth.getName()));
    }
}
