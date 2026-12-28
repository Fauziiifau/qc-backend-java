package com.gmp.defect_system.fmea;

import com.gmp.defect_system.dto.RecommendationSuggestion;
import com.gmp.defect_system.dto.RepairRecommendationRequest;
import com.gmp.defect_system.entity.DefectType;
import com.gmp.defect_system.entity.Part;
import com.gmp.defect_system.repository.DefectTypeRepository;
import com.gmp.defect_system.repository.PartRepository;
import com.gmp.defect_system.service.RepairRecommendationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RepairRecommendationServiceTest {

    @Autowired
    private RepairRecommendationService service;
    @Autowired
    private PartRepository partRepository;
    @Autowired
    private DefectTypeRepository defectTypeRepository;

    private Part partA;
    private Part partB;
    private DefectType burry;

    @BeforeEach
    void setUp() {
        partA = FmeaTestData.part(partRepository, "SUG-A", "STAY A");
        partB = FmeaTestData.part(partRepository, "SUG-B", "STAY B");
        burry = FmeaTestData.defect(defectTypeRepository, "Tidak masuk JIG");
        service.create(new RepairRecommendationRequest(null, null, null, "Blank", burry.getId(), null,
                "Penyebab umum", "Tindakan umum"), "tester");
        service.create(new RepairRecommendationRequest(partA.getId(), null, null, "Blank", burry.getId(), null,
                "Penyebab khusus part A", "Tindakan khusus part A"), "tester");
    }

    @Test
    void matchPartProsesDefectDidahulukan() {
        RecommendationSuggestion s = service.suggest(partA.getId(), "Blank", burry.getId());

        assertEquals("PART", s.matchLevel());
        assertEquals("Penyebab khusus part A", s.penyebab());
        assertEquals("Tindakan khusus part A", s.tindakanPerbaikan());
    }

    @Test
    void fallbackKeProsesDanDefect() {
        RecommendationSuggestion s = service.suggest(partB.getId(), "Blank", burry.getId());

        assertEquals("PROSES_DEFECT", s.matchLevel());
        assertEquals("Penyebab umum", s.penyebab());
    }

    @Test
    void tanpaMatchMengembalikanNone() {
        RecommendationSuggestion s = service.suggest(partA.getId(), "Welding Robot", burry.getId());

        assertEquals("NONE", s.matchLevel());
        assertNull(s.penyebab());
        assertNull(s.tindakanPerbaikan());
    }

    @Test
    void pencarianDanFilterDiServer() {
        var semua = service.search(null, null, null, null, 0, 20);
        var cariKata = service.search("KHUSUS part a", null, null, null, 0, 20);
        var filterPart = service.search(null, "sug-a", "blank", "tidak masuk jig", 0, 20);
        var halamanKecil = service.search(null, null, null, null, 0, 1);

        assertEquals(2, semua.totalElements());
        assertEquals(1, cariKata.totalElements());
        assertEquals(1, filterPart.totalElements());
        assertEquals(1, halamanKecil.content().size());
        assertEquals(2, halamanKecil.totalPages());
    }

    @Test
    void matchMengabaikanHurufBesarKecilDanSpasi() {
        DefectType lain = FmeaTestData.defect(defectTypeRepository, "Spatter Uji");
        service.create(new RepairRecommendationRequest(null, null, null, "Welding Spot", null, "  SPATTER uji ",
                "Arus terlalu tinggi", "Setel ulang arus"), "tester");

        RecommendationSuggestion s = service.suggest(partB.getId(), "  welding   spot ", lain.getId());

        assertEquals("PROSES_DEFECT", s.matchLevel());
        assertEquals("Arus terlalu tinggi", s.penyebab());
    }
}
