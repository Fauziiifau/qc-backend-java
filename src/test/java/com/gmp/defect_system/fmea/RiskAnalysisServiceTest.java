package com.gmp.defect_system.fmea;

import com.gmp.defect_system.dto.FmeaDocumentResponse;
import com.gmp.defect_system.dto.FmeaItemRequest;
import com.gmp.defect_system.dto.FmeaItemResponse;
import com.gmp.defect_system.dto.RiskAnalysisResponse;
import com.gmp.defect_system.dto.RiskItemRow;
import com.gmp.defect_system.entity.DefectType;
import com.gmp.defect_system.entity.Part;
import com.gmp.defect_system.repository.DefectTypeRepository;
import com.gmp.defect_system.repository.NgDataRepository;
import com.gmp.defect_system.repository.PartRepository;
import com.gmp.defect_system.service.FmeaService;
import com.gmp.defect_system.service.RiskAnalysisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static com.gmp.defect_system.fmea.ItemParetoServiceRegressionTest.ng;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RiskAnalysisServiceTest {

    private static final LocalDate START = LocalDate.of(2026, 1, 1);
    private static final LocalDate END = LocalDate.of(2026, 12, 31);

    @Autowired
    private RiskAnalysisService service;
    @Autowired
    private FmeaService fmeaService;
    @Autowired
    private PartRepository partRepository;
    @Autowired
    private DefectTypeRepository defectTypeRepository;
    @Autowired
    private NgDataRepository ngDataRepository;

    private Part partA;
    private Part partB;
    private DefectType dent;
    private DefectType burry;
    private DefectType spatter;
    private FmeaDocumentResponse docA;

    @BeforeEach
    void setUp() {
        partA = FmeaTestData.part(partRepository, "RISK-A", "Part Risk A");
        partB = FmeaTestData.part(partRepository, "RISK-B", "Part Risk B");
        dent = FmeaTestData.defect(defectTypeRepository, "Dent Risk");
        burry = FmeaTestData.defect(defectTypeRepository, "Burry Risk");
        spatter = FmeaTestData.defect(defectTypeRepository, "Spatter Risk");
        LocalDate d = LocalDate.of(2026, 6, 1);
        // Pareto: A-Dent 50 (50%), A-Burry 30 (80%), B-Dent 15 (95%), A-Spatter 5 (100%)
        ng(ngDataRepository, partA, dent, 50, d);
        ng(ngDataRepository, partA, burry, 30, d);
        ng(ngDataRepository, partB, dent, 15, d);
        ng(ngDataRepository, partA, spatter, 5, d);
        ng(ngDataRepository, partA, dent, 999, LocalDate.of(2025, 6, 1)); // di luar periode
        docA = fmeaService.createDocument(FmeaTestData.documentRequest(partA.getId(), "FMEA/RISK/A"), "tester");
    }

    private FmeaItemResponse item(FmeaDocumentResponse doc, String fm, int s, int o, int d, DefectType defect) {
        FmeaItemRequest base = FmeaTestData.itemRequest(s, o, d);
        return fmeaService.createItem(doc.id(), new FmeaItemRequest(null, base.processFunction(), base.requirement(), fm,
                base.potentialEffect(), s, base.classification(), base.potentialCause(), base.controlPreventive(), o,
                base.controlDetection(), d, base.recommendedAction(), base.responsibility(), null, null,
                defect == null ? null : defect.getId()), "tester");
    }

    private RiskItemRow row(RiskAnalysisResponse res, String fm) {
        return res.items().stream().filter(r -> r.potentialFailureMode().equals(fm)).findFirst().orElseThrow();
    }

    @Test
    void severityTinggiDidahulukanWalauRpnLebihKecil() {
        item(docA, "RPN besar", 6, 6, 6, burry);     // 216
        item(docA, "Severity tinggi", 7, 2, 2, null); // 28

        List<RiskItemRow> items = service.analyze(START, END, partA.getId()).items();

        assertEquals("Severity tinggi", items.get(0).potentialFailureMode());
        assertTrue(items.get(0).severityFlag());
        assertFalse(items.get(1).severityFlag());
        assertEquals(1, items.get(0).priorityRank());
    }

    @Test
    void occurrenceTinggiDitandaiSesudahFlagSeverity() {
        item(docA, "Biasa RPN 300", 6, 8, 6, null);  // O=8 belum > 8
        item(docA, "Occurrence 9", 3, 9, 2, null);    // 54
        item(docA, "Severity 9", 9, 1, 1, null);      // 9

        List<RiskItemRow> items = service.analyze(START, END, partA.getId()).items();

        assertEquals(List.of("Severity 9", "Occurrence 9", "Biasa RPN 300"),
                items.stream().map(RiskItemRow::potentialFailureMode).toList());
        assertTrue(items.get(1).occurrenceFlag());
        assertFalse(items.get(2).occurrenceFlag());
    }

    @Test
    void sisanyaDiurutkanRpnTertinggi() {
        item(docA, "RPN 60", 5, 4, 3, null);
        item(docA, "RPN 96", 6, 4, 4, null);
        item(docA, "RPN 45", 5, 3, 3, null);

        List<RiskItemRow> items = service.analyze(START, END, partA.getId()).items();

        assertEquals(List.of(96, 60, 45), items.stream().map(RiskItemRow::rpn).toList());
    }

    @Test
    void paretoKumulatifDanKandidatDelapanPuluhPersen() {
        RiskAnalysisResponse res = service.analyze(START, END, null);

        assertEquals(100, res.totalNg());
        var p = res.pareto();
        assertEquals(List.of(50L, 30L, 15L, 5L), p.stream().map(r -> r.quantity()).toList());
        assertEquals(List.of(50.0, 80.0, 95.0, 100.0), p.stream().map(r -> r.cumulativePercentage()).toList());
        // Kandidat bila kumulatif sebelum baris < 80%: baris 1 dan 2 saja.
        assertEquals(List.of(true, true, false, false), p.stream().map(r -> r.paretoCandidate()).toList());
    }

    @Test
    void filterPart() {
        RiskAnalysisResponse res = service.analyze(START, END, partB.getId());

        assertEquals(15, res.totalNg());
        assertEquals(1, res.pareto().size());
        assertEquals("Part Risk B", res.pareto().get(0).partName());
    }

    @Test
    void filterPeriode() {
        RiskAnalysisResponse res = service.analyze(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31), partA.getId());

        assertEquals(999, res.totalNg());
        assertEquals(1, res.pareto().size());
    }

    @Test
    void itemDigabungDenganDataNgDanItemTanpaNg() {
        item(docA, "Terhubung dent", 5, 4, 3, dent);
        item(docA, "Tanpa defect", 5, 4, 3, null);

        RiskAnalysisResponse res = service.analyze(START, END, partA.getId());

        RiskItemRow linked = row(res, "Terhubung dent");
        assertEquals(50, linked.ngQuantity());
        assertEquals(58.82, linked.cumulativePercentage());
        assertTrue(linked.paretoCandidate());
        RiskItemRow lepas = row(res, "Tanpa defect");
        assertEquals(0, lepas.ngQuantity());
        assertNull(lepas.cumulativePercentage());
        assertFalse(lepas.paretoCandidate());
    }

    @Test
    void defectKandidatTanpaItemFmeaDidaftar() {
        item(docA, "Terhubung dent", 5, 4, 3, dent);

        RiskAnalysisResponse res = service.analyze(START, END, partA.getId());

        // Part A: Dent 50 (58.82%), Burry 30 (94.12%), Spatter 5. Kandidat: Dent, Burry. Dent sudah punya FMEA.
        assertEquals(List.of("Burry Risk"), res.uncoveredDefects().stream().map(r -> r.defectName()).toList());
    }

    @Test
    void simpanPokaYoke() {
        FmeaItemResponse it = item(docA, "Poka", 5, 4, 3, null);

        assertEquals("Sensor nut", service.updatePokaYoke(it.id(), "  Sensor nut  ", "tester").pokaYoke());
        assertNull(service.updatePokaYoke(it.id(), "   ", "tester").pokaYoke());
    }
}
