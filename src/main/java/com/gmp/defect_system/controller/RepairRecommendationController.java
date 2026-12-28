package com.gmp.defect_system.controller;

import com.gmp.defect_system.dto.PageResponse;
import com.gmp.defect_system.dto.RecommendationOptions;
import com.gmp.defect_system.dto.RecommendationSuggestion;
import com.gmp.defect_system.dto.RepairRecommendationRequest;
import com.gmp.defect_system.dto.RepairRecommendationResponse;
import com.gmp.defect_system.service.RepairRecommendationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fmea/recommendations")
public class RepairRecommendationController {

    private final RepairRecommendationService service;

    public RepairRecommendationController(RepairRecommendationService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<PageResponse<RepairRecommendationResponse>> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String partNumber,
            @RequestParam(required = false) String proses,
            @RequestParam(required = false) String defect,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(service.search(q, partNumber, proses, defect, page, size));
    }

    @GetMapping("/options")
    public ResponseEntity<RecommendationOptions> getOptions() {
        return ResponseEntity.ok(service.getOptions());
    }

    @GetMapping("/suggest")
    public ResponseEntity<RecommendationSuggestion> suggest(@RequestParam(required = false) Long partId,
                                                            @RequestParam(required = false) String proses,
                                                            @RequestParam(required = false) Long defectTypeId) {
        return ResponseEntity.ok(service.suggest(partId, proses, defectTypeId));
    }

    @PostMapping
    public ResponseEntity<RepairRecommendationResponse> create(@Valid @RequestBody RepairRecommendationRequest request,
                                                               Authentication auth) {
        return new ResponseEntity<>(service.create(request, auth.getName()), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RepairRecommendationResponse> update(@PathVariable Long id,
                                                               @Valid @RequestBody RepairRecommendationRequest request,
                                                               Authentication auth) {
        return ResponseEntity.ok(service.update(id, request, auth.getName()));
    }

    // Khusus ADMIN, dibatasi di WebSecurityConfig.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }
}
