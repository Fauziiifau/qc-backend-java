package com.gmp.defect_system.fmea;

import com.gmp.defect_system.entity.Part;
import com.gmp.defect_system.entity.User;
import com.gmp.defect_system.repository.DefectTypeRepository;
import com.gmp.defect_system.repository.FmeaDocumentRepository;
import com.gmp.defect_system.repository.FmeaItemRepository;
import com.gmp.defect_system.repository.PartRepository;
import com.gmp.defect_system.repository.UserRepository;
import com.gmp.defect_system.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FmeaControllerTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PartRepository partRepository;
    @Autowired
    private DefectTypeRepository defectTypeRepository;
    @Autowired
    private FmeaDocumentRepository documentRepository;
    @Autowired
    private FmeaItemRepository itemRepository;

    private String adminToken;
    private String operatorToken;
    private Part part;

    @BeforeEach
    void setUp() {
        adminToken = "Bearer " + token("uji_admin", "ADMIN");
        operatorToken = "Bearer " + token("uji_operator", "OPERATOR");
        part = FmeaTestData.part(partRepository, "CTRL-001", "STAY CONTROLLER");
    }

    private String token(String username, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("tidak-dipakai");
        user.setFullName(username);
        user.setEmail(username + "@contoh.local");
        user.setRole(role);
        userRepository.save(user);
        return jwtUtil.generateToken(username, role);
    }

    private String documentJson(String number, Object partId) {
        return """
                {"fmeaNumber": %s, "partId": %s, "modelYears": "K59", "customer": "PT CNC", "revision": "0"}
                """.formatted(number == null ? "null" : "\"" + number + "\"", partId);
    }

    private String itemJson(Object s, Object o, Object d, String failureMode) {
        return """
                {"processFunction": "Bending", "requirement": "Tinggi sesuai", "potentialFailureMode": %s,
                 "potentialEffect": "NG", "severity": %s, "occurrence": %s, "detection": %s, "rpn": 999}
                """.formatted(failureMode == null ? "null" : "\"" + failureMode + "\"", s, o, d);
    }

    private long createDocument() throws Exception {
        MvcResult res = mvc.perform(post("/api/fmea/documents").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(documentJson("FMEA/CTRL/001", part.getId())))
                .andExpect(status().isCreated()).andReturn();
        String body = res.getResponse().getContentAsString();
        return Long.parseLong(body.replaceAll("^\\{\"id\":(\\d+).*$", "$1"));
    }

    @Test
    void tanpaTokenDitolak() throws Exception {
        mvc.perform(get("/api/fmea/documents")).andExpect(status().isForbidden());
        mvc.perform(get("/api/fmea/criteria")).andExpect(status().isForbidden());
        mvc.perform(get("/api/fmea/recommendations")).andExpect(status().isForbidden());
    }

    @Test
    void severityDiLuarRentangDitolak() throws Exception {
        long docId = createDocument();
        for (String[] sod : new String[][]{{"0", "4", "3"}, {"11", "4", "3"}, {"5", "-1", "3"}, {"5", "4", "12"}}) {
            mvc.perform(post("/api/fmea/documents/" + docId + "/items").header("Authorization", operatorToken)
                            .contentType(MediaType.APPLICATION_JSON).content(itemJson(sod[0], sod[1], sod[2], "Out standar")))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void severityKosongDitolak() throws Exception {
        long docId = createDocument();
        mvc.perform(post("/api/fmea/documents/" + docId + "/items").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(itemJson("null", "4", "3", "Out standar")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.severity").exists());
    }

    @Test
    void fieldWajibKosongDitolak() throws Exception {
        mvc.perform(post("/api/fmea/documents").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(documentJson(null, "null")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fmeaNumber").exists())
                .andExpect(jsonPath("$.errors.partId").exists());

        long docId = createDocument();
        mvc.perform(post("/api/fmea/documents/" + docId + "/items").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(itemJson("5", "4", "3", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.potentialFailureMode").exists());
    }

    @Test
    void rpnDariClientDiabaikan() throws Exception {
        long docId = createDocument();
        mvc.perform(post("/api/fmea/documents/" + docId + "/items").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(itemJson("5", "4", "3", "Out standar")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rpn").value(60));
    }

    @Test
    void hapusDokumenHanyaAdminDanItemIkutTerhapus() throws Exception {
        long docId = createDocument();
        mvc.perform(post("/api/fmea/documents/" + docId + "/items").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(itemJson("5", "4", "3", "Out standar")))
                .andExpect(status().isCreated());

        mvc.perform(delete("/api/fmea/documents/" + docId).header("Authorization", operatorToken))
                .andExpect(status().isForbidden());
        assertTrue(documentRepository.existsById(docId));

        mvc.perform(delete("/api/fmea/documents/" + docId).header("Authorization", adminToken))
                .andExpect(status().isOk());
        assertTrue(documentRepository.findById(docId).isEmpty());
        assertEquals(0, itemRepository.countByDocumentId(docId));
    }

    @Test
    void hapusRekomendasiHanyaAdmin() throws Exception {
        var defect = FmeaTestData.defect(defectTypeRepository, "Dent Uji");
        String body = """
                {"proses": "Blank", "defectTypeId": %d, "penyebab": "Scrap tersangkut", "tindakanPerbaikan": "Bersihkan scrap"}
                """.formatted(defect.getId());
        MvcResult res = mvc.perform(post("/api/fmea/recommendations").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn();
        String id = res.getResponse().getContentAsString().replaceAll("^\\{\"id\":(\\d+).*$", "$1");

        mvc.perform(delete("/api/fmea/recommendations/" + id).header("Authorization", operatorToken))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/fmea/recommendations/" + id).header("Authorization", adminToken))
                .andExpect(status().isOk());
    }

    @Test
    void riskAnalysisWajibLoginDanTanggalTerbalikDitolak() throws Exception {
        mvc.perform(get("/api/risk-analysis")).andExpect(status().isForbidden());
        mvc.perform(get("/api/risk-analysis").header("Authorization", operatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rules.severityPriority").value(7))
                .andExpect(jsonPath("$.rules.occurrenceStrict").value(8));
        mvc.perform(get("/api/risk-analysis").header("Authorization", operatorToken)
                        .param("startDate", "2026-12-31").param("endDate", "2026-01-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    private long createItem(long docId) throws Exception {
        MvcResult res = mvc.perform(post("/api/fmea/documents/" + docId + "/items").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(itemJson("5", "4", "3", "Out standar")))
                .andExpect(status().isCreated()).andReturn();
        return Long.parseLong(res.getResponse().getContentAsString().replaceAll("^\\{\"id\":(\\d+).*$", "$1"));
    }

    @Test
    void validasiHanyaAdmin() throws Exception {
        long itemId = createItem(createDocument());

        mvc.perform(post("/api/fmea/items/" + itemId + "/validate").header("Authorization", operatorToken))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/fmea/items/" + itemId + "/validate").header("Authorization", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.validationStatus").value("VALIDATED"))
                .andExpect(jsonPath("$.validatedBy").value("uji_admin"));
        // E4 lewat API: OPERATOR tidak bisa mengedit item Validated.
        mvc.perform(put("/api/fmea/items/" + itemId).header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(itemJson("6", "4", "3", "Diubah")))
                .andExpect(status().isForbidden());
    }

    @Test
    void tindakanWajibIsiDanStatusDikenal() throws Exception {
        long itemId = createItem(createDocument());

        mvc.perform(post("/api/fmea/items/" + itemId + "/actions").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"actionTaken\": \"  \", \"status\": \"OPEN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.actionTaken").exists());
        mvc.perform(post("/api/fmea/items/" + itemId + "/actions").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"actionTaken\": \"Repair\", \"status\": \"SELESAI\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").exists());
        mvc.perform(post("/api/fmea/items/" + itemId + "/actions").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"actionTaken\": \"Repair jig\", \"status\": \"OPEN\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/fmea/items/" + itemId + "/actions").header("Authorization", operatorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].actionTaken").value("Repair jig"));
    }

    @Test
    void hapusItemValidatedOlehOperatorDitolakLewatApi() throws Exception {
        long docId = createDocument();
        MvcResult res = mvc.perform(post("/api/fmea/documents/" + docId + "/items").header("Authorization", operatorToken)
                        .contentType(MediaType.APPLICATION_JSON).content(itemJson("5", "4", "3", "Out standar")))
                .andExpect(status().isCreated()).andReturn();
        long itemId = Long.parseLong(res.getResponse().getContentAsString().replaceAll("^\\{\"id\":(\\d+).*$", "$1"));
        var item = itemRepository.findById(itemId).orElseThrow();
        item.setValidationStatus("VALIDATED");
        itemRepository.saveAndFlush(item);

        mvc.perform(delete("/api/fmea/items/" + itemId).header("Authorization", operatorToken))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/fmea/items/" + itemId).header("Authorization", adminToken))
                .andExpect(status().isOk());
    }
}
