package com.gmp.defect_system.fmea;

import com.gmp.defect_system.dto.ItemParetoDto;
import com.gmp.defect_system.entity.DefectType;
import com.gmp.defect_system.entity.NgData;
import com.gmp.defect_system.entity.Part;
import com.gmp.defect_system.repository.DefectTypeRepository;
import com.gmp.defect_system.repository.NgDataRepository;
import com.gmp.defect_system.repository.PartRepository;
import com.gmp.defect_system.service.ItemParetoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Memastikan Pareto per item yang sudah dipakai Dashboard tidak berubah setelah service di-extend. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ItemParetoServiceRegressionTest {

    @Autowired
    private ItemParetoService service;
    @Autowired
    private PartRepository partRepository;
    @Autowired
    private DefectTypeRepository defectTypeRepository;
    @Autowired
    private NgDataRepository ngDataRepository;

    static NgData ng(NgDataRepository repo, Part part, DefectType defect, int qty, LocalDate date) {
        NgData n = new NgData();
        n.setPart(part);
        n.setDefectType(defect);
        n.setQuantity(qty);
        n.setDefectDate(date);
        return repo.save(n);
    }

    @Test
    void paretoPerItemTetapSama() {
        Part a = FmeaTestData.part(partRepository, "REG-A", "Part A");
        Part b = FmeaTestData.part(partRepository, "REG-B", "Part B");
        DefectType dent = FmeaTestData.defect(defectTypeRepository, "Dent Reg");
        DefectType burry = FmeaTestData.defect(defectTypeRepository, "Burry Reg");
        LocalDate d = LocalDate.of(2026, 3, 10);
        ng(ngDataRepository, a, dent, 30, d);
        ng(ngDataRepository, a, burry, 10, d);
        ng(ngDataRepository, b, dent, 60, d);
        ng(ngDataRepository, b, dent, 1, LocalDate.of(2025, 1, 1)); // di luar periode

        List<ItemParetoDto> hasil = service.getParetoByItem(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));

        assertEquals(2, hasil.size());
        assertEquals("Part B", hasil.get(0).itemName());
        assertEquals(60, hasil.get(0).totalQuantity());
        assertEquals(60.0, hasil.get(0).cumulativePercentage());
        assertEquals("Part A", hasil.get(1).itemName());
        assertEquals(40, hasil.get(1).totalQuantity());
        assertEquals(2, hasil.get(1).totalDefectTypes());
        assertEquals(100.0, hasil.get(1).cumulativePercentage());
        assertEquals("Dent Reg", hasil.get(1).defects().get(0).defectName());
    }
}
