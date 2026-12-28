package com.gmp.defect_system.fmea;

import com.gmp.defect_system.dto.FmeaActionRequest;
import com.gmp.defect_system.dto.FmeaActionResponse;
import com.gmp.defect_system.dto.FmeaDocumentResponse;
import com.gmp.defect_system.dto.FmeaItemResponse;
import com.gmp.defect_system.entity.Part;
import com.gmp.defect_system.repository.FmeaActionRepository;
import com.gmp.defect_system.repository.PartRepository;
import com.gmp.defect_system.service.FmeaActionService;
import com.gmp.defect_system.service.FmeaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FmeaActionServiceTest {

    private static final LocalDate SELESAI = LocalDate.of(2026, 12, 10);

    @Autowired
    private FmeaActionService actionService;
    @Autowired
    private FmeaService fmeaService;
    @Autowired
    private PartRepository partRepository;
    @Autowired
    private FmeaActionRepository actionRepository;

    private FmeaDocumentResponse doc;
    private FmeaItemResponse item; // S=5, O=4, D=4 -> RPN 80

    @BeforeEach
    void setUp() {
        Part part = FmeaTestData.part(partRepository, "ACT-001", "STAY ACTION");
        doc = fmeaService.createDocument(FmeaTestData.documentRequest(part.getId(), "FMEA/ACT/001"), "tester");
        item = fmeaService.createItem(doc.id(), FmeaTestData.itemRequest(5, 4, 4), "tester");
    }

    private static FmeaActionRequest open(String text) {
        return new FmeaActionRequest(text, "Engineering", LocalDate.of(2026, 12, 20), "OPEN", null, null, null, null);
    }

    private static FmeaActionRequest done(String text, Integer s, Integer o, Integer d, LocalDate tgl) {
        return new FmeaActionRequest(text, "Engineering", LocalDate.of(2026, 12, 20), "DONE", tgl, s, o, d);
    }

    @Test
    void doneMenghitungRpnSesudahDanMenyimpanNilaiSebelum() {
        FmeaActionResponse a = actionService.create(item.id(), done("Pasang stopper baru", 5, 2, 3, SELESAI), "qc");

        assertEquals("DONE", a.status());
        assertEquals(30, a.rpnAfter());
        assertEquals(80, a.rpnBefore());
        assertEquals(5, a.severityBefore());
        assertEquals(4, a.occurrenceBefore());
        assertEquals(4, a.detectionBefore());
        assertFalse(a.detectionOnly());
    }

    @Test
    void doneTanpaTanggalAtauNilaiSesudahDitolak() {
        for (FmeaActionRequest req : List.of(done("x", 5, 2, 3, null), done("x", null, 2, 3, SELESAI),
                done("x", 5, null, 3, SELESAI), done("x", 5, 2, null, SELESAI))) {
            ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                    () -> actionService.create(item.id(), req, "qc"));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        }
    }

    @Test
    void nilaiSesudahDiLuarRentangDitolak() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> actionService.create(item.id(), done("x", 11, 2, 3, SELESAI), "qc"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void flagHanyaDetection() {
        FmeaActionResponse hanyaD = actionService.create(item.id(), done("Tambah inspeksi", 5, 4, 2, SELESAI), "qc");
        FmeaActionResponse oTurun = actionService.create(item.id(), done("Perbaiki dies", 5, 3, 2, SELESAI), "qc");
        FmeaActionResponse tidakBerubah = actionService.create(item.id(), done("Cek ulang", 5, 4, 4, SELESAI), "qc");

        assertTrue(hanyaD.detectionOnly());
        assertFalse(oTurun.detectionOnly());
        assertFalse(tidakBerubah.detectionOnly());
    }

    @Test
    void openTidakMenyimpanNilaiSesudah() {
        FmeaActionResponse a = actionService.create(item.id(), open("Rencana repair jig"), "qc");

        assertEquals("OPEN", a.status());
        assertNull(a.rpnAfter());
        assertNull(a.rpnBefore());
        assertFalse(a.detectionOnly());
    }

    @Test
    void tindakanOpenBisaDiselesaikan() {
        FmeaActionResponse a = actionService.create(item.id(), open("Repair jig"), "qc");

        FmeaActionResponse selesai = actionService.update(a.id(), done("Repair jig", 5, 2, 4, SELESAI), "qc");

        assertEquals("DONE", selesai.status());
        assertEquals(40, selesai.rpnAfter());
    }

    @Test
    void tindakanDoneDikunci() {
        FmeaActionResponse a = actionService.create(item.id(), done("Selesai", 5, 2, 3, SELESAI), "qc");

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> actionService.update(a.id(), open("Ubah"), "qc"));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }

    @Test
    void riwayatTerurutDariYangPertama() {
        actionService.create(item.id(), open("Pertama"), "qc");
        actionService.create(item.id(), open("Kedua"), "qc");
        actionService.create(item.id(), done("Ketiga", 5, 2, 3, SELESAI), "qc");

        assertEquals(List.of("Pertama", "Kedua", "Ketiga"),
                actionService.history(item.id()).stream().map(FmeaActionResponse::actionTaken).toList());
    }

    @Test
    void actionResultsBerisiTindakanDoneTerakhir() {
        actionService.create(item.id(), done("Lama", 5, 3, 4, LocalDate.of(2026, 11, 1)), "qc");
        actionService.create(item.id(), done("Terbaru", 5, 2, 3, SELESAI), "qc");
        actionService.create(item.id(), open("Masih berjalan"), "qc");

        FmeaItemResponse reloaded = fmeaService.getDocument(doc.id()).items().get(0);

        assertEquals("Terbaru", reloaded.actionResult().actionTaken());
        assertEquals(30, reloaded.actionResult().rpnAfter());
        assertEquals(80, reloaded.rpn()); // nilai item tidak berubah
    }

    @Test
    void hapusItemMenghapusRiwayat() {
        actionService.create(item.id(), open("Akan terhapus"), "qc");

        fmeaService.deleteItem(item.id(), true);

        assertEquals(0, actionRepository.count());
    }

    @Test
    void statusTidakDikenalDitolak() {
        FmeaActionRequest req = new FmeaActionRequest("x", null, null, "SELESAI", null, null, null, null);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> actionService.create(item.id(), req, "qc"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}
