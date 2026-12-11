package com.gmp.defect_system.fmea;

import com.gmp.defect_system.dto.FmeaDocumentResponse;
import com.gmp.defect_system.dto.FmeaItemRequest;
import com.gmp.defect_system.dto.FmeaItemResponse;
import com.gmp.defect_system.dto.FmeaNumberCheck;
import com.gmp.defect_system.dto.RepairRecommendationRequest;
import com.gmp.defect_system.entity.Part;
import com.gmp.defect_system.repository.DefectTypeRepository;
import com.gmp.defect_system.repository.FmeaItemRepository;
import com.gmp.defect_system.repository.PartRepository;
import com.gmp.defect_system.service.FmeaService;
import com.gmp.defect_system.service.RepairRecommendationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FmeaServiceTest {

    @Autowired
    private FmeaService fmeaService;
    @Autowired
    private RepairRecommendationService recommendationService;
    @Autowired
    private PartRepository partRepository;
    @Autowired
    private DefectTypeRepository defectTypeRepository;
    @Autowired
    private FmeaItemRepository fmeaItemRepository;

    @Test
    void rpnDihitungDariSeverityOccurrenceDetection() {
        Part part = FmeaTestData.part(partRepository, "TEST-RPN-1", "STAY UJI");
        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/001"), "tester");

        FmeaItemResponse item = fmeaService.createItem(doc.id(), FmeaTestData.itemRequest(5, 4, 3), "tester");

        assertEquals(60, item.rpn());
    }

    @Test
    void rpnDihitungUlangSaatItemDiubah() {
        Part part = FmeaTestData.part(partRepository, "TEST-RPN-2", "STAY UJI");
        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/002"), "tester");
        FmeaItemResponse item = fmeaService.createItem(doc.id(), FmeaTestData.itemRequest(5, 4, 3), "tester");

        FmeaItemResponse updated = fmeaService.updateItem(item.id(), FmeaTestData.itemRequest(8, 2, 6), "tester", false);

        assertEquals(96, updated.rpn());
    }

    @Test
    void nilaiDiLuarSatuSampaiSepuluhDitolakDiService() {
        Part part = FmeaTestData.part(partRepository, "TEST-RPN-3", "STAY UJI");
        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/003"), "tester");
        FmeaItemRequest invalid = FmeaTestData.itemRequest(11, 4, 3);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> fmeaService.createItem(doc.id(), invalid, "tester"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void partTidakDitemukanDitolak() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> fmeaService.createDocument(FmeaTestData.documentRequest(999999L, "FMEA/UJI/004"), "tester"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void itemNumberDiisiDariPartNumber() {
        Part part = FmeaTestData.part(partRepository, "50128-UJI-001", "STAY UJI");

        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/005"), "tester");

        assertEquals("50128-UJI-001", doc.itemNumber());
    }

    @Test
    void nomorFmeaGandaBolehDanTerdeteksi() {
        Part a = FmeaTestData.part(partRepository, "TEST-NO-A", "STAY A");
        Part b = FmeaTestData.part(partRepository, "TEST-NO-B", "STAY B");
        FmeaDocumentResponse first = fmeaService.createDocument(
                FmeaTestData.documentRequest(a.getId(), "FMEA/CNC/UJI"), "tester");
        fmeaService.createDocument(FmeaTestData.documentRequest(b.getId(), "fmea/cnc/uji "), "tester");

        FmeaNumberCheck semua = fmeaService.checkNumber("FMEA/CNC/UJI", null);
        FmeaNumberCheck selainPertama = fmeaService.checkNumber("FMEA/CNC/UJI", first.id());
        FmeaNumberCheck baru = fmeaService.checkNumber("FMEA/CNC/BARU", null);

        assertTrue(semua.used());
        assertEquals(2, semua.count());
        assertEquals(1, selainPertama.count());
        assertFalse(baru.used());
    }

    @Test
    void ubahLibraryTidakMengubahItemTersimpan() {
        Part part = FmeaTestData.part(partRepository, "TEST-LIB-1", "STAY UJI");
        var defect = FmeaTestData.defect(defectTypeRepository, "Burry Uji");
        var rec = recommendationService.create(new RepairRecommendationRequest(part.getId(), null, null,
                "Blank", defect.getId(), null, "Punch aus", "Ganti punch"), "tester");
        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/006"), "tester");
        FmeaItemRequest base = FmeaTestData.itemRequest(5, 4, 3);
        FmeaItemRequest withRec = new FmeaItemRequest(base.sortOrder(), "Blank", base.requirement(),
                base.potentialFailureMode(), base.potentialEffect(), 5, base.classification(), rec.penyebab(),
                base.controlPreventive(), 4, base.controlDetection(), 3, rec.tindakanPerbaikan(),
                base.responsibility(), null, null, defect.getId());
        FmeaItemResponse item = fmeaService.createItem(doc.id(), withRec, "tester");

        recommendationService.update(rec.id(), new RepairRecommendationRequest(part.getId(), null, null,
                "Blank", defect.getId(), null, "Penyebab baru", "Tindakan baru"), "tester");

        FmeaItemResponse reloaded = fmeaService.getDocument(doc.id()).items().stream()
                .filter(i -> i.id().equals(item.id())).findFirst().orElseThrow();
        assertEquals("Punch aus", reloaded.potentialCause());
        assertEquals("Ganti punch", reloaded.recommendedAction());
    }

    @Test
    void hapusItemValidatedOlehOperatorDitolak() {
        Part part = FmeaTestData.part(partRepository, "TEST-DEL-1", "STAY UJI");
        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/007"), "tester");
        FmeaItemResponse item = fmeaService.createItem(doc.id(), FmeaTestData.itemRequest(5, 4, 3), "tester");
        var entity = fmeaItemRepository.findById(item.id()).orElseThrow();
        entity.setValidationStatus("VALIDATED");
        fmeaItemRepository.saveAndFlush(entity);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> fmeaService.deleteItem(item.id(), false));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());

        fmeaService.deleteItem(item.id(), true);
        assertTrue(fmeaService.getDocument(doc.id()).items().isEmpty());
    }

    @Test
    void adminMemvalidasiItem() {
        Part part = FmeaTestData.part(partRepository, "TEST-VAL-1", "STAY UJI");
        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/009"), "tester");
        FmeaItemResponse item = fmeaService.createItem(doc.id(), FmeaTestData.itemRequest(5, 4, 3), "tester");

        FmeaItemResponse valid = fmeaService.validateItem(item.id(), "admin_qc");
        FmeaItemResponse lagi = fmeaService.validateItem(item.id(), "admin_lain");

        assertEquals("VALIDATED", valid.validationStatus());
        assertEquals("admin_qc", valid.validatedBy());
        assertTrue(valid.validatedAt() != null);
        // Validasi ulang tidak mengubah pelaku dan waktu validasi pertama.
        assertEquals("admin_qc", lagi.validatedBy());
        assertEquals(valid.validatedAt(), lagi.validatedAt());
    }

    @Test
    void itemValidatedHanyaBisaDieditAdminLaluKembaliDraft() {
        Part part = FmeaTestData.part(partRepository, "TEST-VAL-2", "STAY UJI");
        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/010"), "tester");
        FmeaItemResponse item = fmeaService.createItem(doc.id(), FmeaTestData.itemRequest(5, 4, 3), "tester");
        fmeaService.validateItem(item.id(), "admin_qc");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> fmeaService.updateItem(item.id(), FmeaTestData.itemRequest(6, 4, 3), "operator", false));
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());

        FmeaItemResponse edited = fmeaService.updateItem(item.id(), FmeaTestData.itemRequest(6, 4, 3), "admin_qc", true);
        assertEquals("DRAFT", edited.validationStatus());
        assertNull(edited.validatedBy());
        assertEquals(72, edited.rpn());
    }

    @Test
    void itemDraftBisaDieditOperator() {
        Part part = FmeaTestData.part(partRepository, "TEST-VAL-3", "STAY UJI");
        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/011"), "tester");
        FmeaItemResponse item = fmeaService.createItem(doc.id(), FmeaTestData.itemRequest(5, 4, 3), "tester");

        assertEquals(40, fmeaService.updateItem(item.id(), FmeaTestData.itemRequest(5, 4, 2), "operator", false).rpn());
    }

    @Test
    void hapusItemDraftOlehOperatorBoleh() {
        Part part = FmeaTestData.part(partRepository, "TEST-DEL-2", "STAY UJI");
        FmeaDocumentResponse doc = fmeaService.createDocument(
                FmeaTestData.documentRequest(part.getId(), "FMEA/UJI/008"), "tester");
        FmeaItemResponse item = fmeaService.createItem(doc.id(), FmeaTestData.itemRequest(5, 4, 3), "tester");

        fmeaService.deleteItem(item.id(), false);

        assertTrue(fmeaService.getDocument(doc.id()).items().isEmpty());
    }
}
