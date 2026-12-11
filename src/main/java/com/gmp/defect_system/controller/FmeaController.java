package com.gmp.defect_system.controller;

import com.gmp.defect_system.dto.FmeaDocumentRequest;
import com.gmp.defect_system.dto.FmeaDocumentResponse;
import com.gmp.defect_system.dto.FmeaDocumentSummary;
import com.gmp.defect_system.dto.FmeaItemRequest;
import com.gmp.defect_system.dto.FmeaItemResponse;
import com.gmp.defect_system.dto.FmeaNumberCheck;
import com.gmp.defect_system.entity.FmeaRatingCriteria;
import com.gmp.defect_system.service.FmeaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fmea")
public class FmeaController {

    private final FmeaService fmeaService;

    public FmeaController(FmeaService fmeaService) {
        this.fmeaService = fmeaService;
    }

    @GetMapping("/criteria")
    public ResponseEntity<List<FmeaRatingCriteria>> getCriteria() {
        return ResponseEntity.ok(fmeaService.getCriteria());
    }

    @GetMapping("/documents")
    public ResponseEntity<List<FmeaDocumentSummary>> getDocuments() {
        return ResponseEntity.ok(fmeaService.getDocuments());
    }

    @GetMapping("/documents/check-number")
    public ResponseEntity<FmeaNumberCheck> checkNumber(@RequestParam String number,
                                                       @RequestParam(required = false) Long excludeId) {
        return ResponseEntity.ok(fmeaService.checkNumber(number, excludeId));
    }

    @GetMapping("/documents/{id}")
    public ResponseEntity<FmeaDocumentResponse> getDocument(@PathVariable Long id) {
        return ResponseEntity.ok(fmeaService.getDocument(id));
    }

    @PostMapping("/documents")
    public ResponseEntity<FmeaDocumentResponse> createDocument(@Valid @RequestBody FmeaDocumentRequest request,
                                                               Authentication auth) {
        return new ResponseEntity<>(fmeaService.createDocument(request, auth.getName()), HttpStatus.CREATED);
    }

    @PutMapping("/documents/{id}")
    public ResponseEntity<FmeaDocumentResponse> updateDocument(@PathVariable Long id,
                                                               @Valid @RequestBody FmeaDocumentRequest request,
                                                               Authentication auth) {
        return ResponseEntity.ok(fmeaService.updateDocument(id, request, auth.getName()));
    }

    // Khusus ADMIN, dibatasi di WebSecurityConfig.
    @DeleteMapping("/documents/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        fmeaService.deleteDocument(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/documents/{id}/items")
    public ResponseEntity<FmeaItemResponse> createItem(@PathVariable Long id,
                                                       @Valid @RequestBody FmeaItemRequest request,
                                                       Authentication auth) {
        return new ResponseEntity<>(fmeaService.createItem(id, request, auth.getName()), HttpStatus.CREATED);
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<FmeaItemResponse> updateItem(@PathVariable Long itemId,
                                                       @Valid @RequestBody FmeaItemRequest request,
                                                       Authentication auth) {
        return ResponseEntity.ok(fmeaService.updateItem(itemId, request, auth.getName()));
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteItem(@PathVariable Long itemId, Authentication auth) {
        fmeaService.deleteItem(itemId, isAdmin(auth));
        return ResponseEntity.ok().build();
    }

    static boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }
}
