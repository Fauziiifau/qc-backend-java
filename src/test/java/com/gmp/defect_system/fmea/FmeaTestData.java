package com.gmp.defect_system.fmea;

import com.gmp.defect_system.dto.FmeaDocumentRequest;
import com.gmp.defect_system.dto.FmeaItemRequest;
import com.gmp.defect_system.entity.DefectType;
import com.gmp.defect_system.entity.Part;
import com.gmp.defect_system.repository.DefectTypeRepository;
import com.gmp.defect_system.repository.PartRepository;

/** Pembuat data uji bersama untuk test FMEA. */
final class FmeaTestData {

    private FmeaTestData() {
    }

    static Part part(PartRepository repo, String number, String name) {
        Part part = new Part();
        part.setPartNumber(number);
        part.setPartName(name);
        part.setStatus("Active");
        return repo.save(part);
    }

    static DefectType defect(DefectTypeRepository repo, String name) {
        DefectType defect = new DefectType();
        defect.setName(name);
        defect.setCategory("Visual");
        return repo.save(defect);
    }

    static FmeaDocumentRequest documentRequest(Long partId, String number) {
        return new FmeaDocumentRequest(number, partId, "PT Contoh", null, "K59", "PT CNC",
                "Team FMEA", "Engineering, Quality Assurance", null, "0");
    }

    static FmeaItemRequest itemRequest(int s, int o, int d) {
        return new FmeaItemRequest(null, "Bending", "Tinggi bending sesuai standar",
                "Tinggi bending out standar", "Part bermasalah saat next proses", s, "~",
                "Stopper dies tidak pas", "Repair dies bending", o, "Inspeksi dies periodik", d,
                "Dilakukan inspeksi dies", "Engineering", null, null, null);
    }
}
