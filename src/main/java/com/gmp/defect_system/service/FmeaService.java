package com.gmp.defect_system.service;

import com.gmp.defect_system.dto.FmeaActionResponse;
import com.gmp.defect_system.dto.FmeaDocumentRequest;
import com.gmp.defect_system.dto.FmeaDocumentResponse;
import com.gmp.defect_system.dto.FmeaDocumentSummary;
import com.gmp.defect_system.dto.FmeaItemRequest;
import com.gmp.defect_system.dto.FmeaItemResponse;
import com.gmp.defect_system.dto.FmeaNumberCheck;
import com.gmp.defect_system.entity.DefectType;
import com.gmp.defect_system.entity.FmeaAction;
import com.gmp.defect_system.entity.FmeaDocument;
import com.gmp.defect_system.entity.FmeaItem;
import com.gmp.defect_system.entity.FmeaRatingCriteria;
import com.gmp.defect_system.entity.Part;
import com.gmp.defect_system.repository.DefectTypeRepository;
import com.gmp.defect_system.repository.FmeaActionRepository;
import com.gmp.defect_system.repository.FmeaDocumentRepository;
import com.gmp.defect_system.repository.FmeaItemRepository;
import com.gmp.defect_system.repository.FmeaRatingCriteriaRepository;
import com.gmp.defect_system.repository.PartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Dokumen FMEA beserta item-itemnya. */
@Service
public class FmeaService {

    private final FmeaDocumentRepository documentRepository;
    private final FmeaItemRepository itemRepository;
    private final FmeaActionRepository actionRepository;
    private final FmeaRatingCriteriaRepository criteriaRepository;
    private final PartRepository partRepository;
    private final DefectTypeRepository defectTypeRepository;

    public FmeaService(FmeaDocumentRepository documentRepository, FmeaItemRepository itemRepository,
                       FmeaActionRepository actionRepository, FmeaRatingCriteriaRepository criteriaRepository,
                       PartRepository partRepository, DefectTypeRepository defectTypeRepository) {
        this.documentRepository = documentRepository;
        this.itemRepository = itemRepository;
        this.actionRepository = actionRepository;
        this.criteriaRepository = criteriaRepository;
        this.partRepository = partRepository;
        this.defectTypeRepository = defectTypeRepository;
    }

    @Transactional(readOnly = true)
    public List<FmeaRatingCriteria> getCriteria() {
        return criteriaRepository.findAllByOrderByTypeAscRatingDesc();
    }

    // ---------- Dokumen ----------

    @Transactional(readOnly = true)
    public List<FmeaDocumentSummary> getDocuments() {
        Map<Long, Object[]> ringkasan = new HashMap<>();
        for (Object[] row : itemRepository.summarizeByDocument()) {
            ringkasan.put((Long) row[0], row);
        }
        return documentRepository.findAllWithPart().stream().map(d -> {
            Object[] r = ringkasan.get(d.getId());
            return new FmeaDocumentSummary(d.getId(), d.getFmeaNumber(), d.getPart().getId(),
                    d.getPart().getPartName(), d.getItemNumber(), d.getCustomer(), d.getFmeaDate(), d.getRevision(),
                    r == null ? 0L : (Long) r[1], r == null ? null : (Integer) r[2],
                    r == null ? null : (Integer) r[3], d.getCreatedAt());
        }).toList();
    }

    @Transactional(readOnly = true)
    public FmeaDocumentResponse getDocument(Long id) {
        FmeaDocument doc = findDocument(id);
        // Kolom Action Results: tindakan DONE terakhir per item (satu query untuk seluruh dokumen).
        Map<Long, FmeaActionResponse> hasilTerakhir = new HashMap<>();
        for (FmeaAction a : actionRepository.findDoneByDocument(id)) {
            hasilTerakhir.putIfAbsent(a.getItem().getId(), FmeaActionResponse.from(a));
        }
        List<FmeaItemResponse> items = itemRepository.findByDocumentIdOrdered(id).stream()
                .map(i -> FmeaItemResponse.from(i, hasilTerakhir.get(i.getId()))).toList();
        return FmeaDocumentResponse.from(doc, items);
    }

    @Transactional
    public FmeaDocumentResponse createDocument(FmeaDocumentRequest req, String username) {
        FmeaDocument doc = new FmeaDocument();
        applyDocument(doc, req);
        doc.setCreatedBy(username);
        return FmeaDocumentResponse.from(documentRepository.save(doc), List.of());
    }

    @Transactional
    public FmeaDocumentResponse updateDocument(Long id, FmeaDocumentRequest req, String username) {
        FmeaDocument doc = findDocument(id);
        applyDocument(doc, req);
        doc.setUpdatedBy(username);
        doc.setUpdatedAt(LocalDateTime.now());
        documentRepository.save(doc);
        return getDocument(id);
    }

    /** Hapus dokumen beserta item dan riwayat tindakannya. Hak akses ADMIN dicek di WebSecurityConfig. */
    @Transactional
    public void deleteDocument(Long id) {
        FmeaDocument doc = findDocument(id);
        // Dihapus lewat entity (bukan bulk JPQL) supaya data yang sudah dimuat ikut terhapus dari persistence context.
        actionRepository.deleteAll(actionRepository.findByDocument(doc.getId()));
        itemRepository.deleteAll(itemRepository.findByDocumentIdOrdered(doc.getId()));
        documentRepository.delete(doc);
    }

    /** No. FMEA boleh sama (contoh dokumen perusahaan memakai nomor sama); hasil ini untuk peringatan di form. */
    @Transactional(readOnly = true)
    public FmeaNumberCheck checkNumber(String number, Long excludeId) {
        if (number == null || number.isBlank()) {
            return new FmeaNumberCheck(false, 0, List.of());
        }
        List<FmeaDocument> sama = documentRepository.findSameNumber(number.trim().toLowerCase(), excludeId);
        List<String> dipakaiOleh = sama.stream().map(d -> d.getPart().getPartName()).toList();
        return new FmeaNumberCheck(!sama.isEmpty(), sama.size(), dipakaiOleh);
    }

    private void applyDocument(FmeaDocument doc, FmeaDocumentRequest req) {
        Part part = partRepository.findById(req.partId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Part tidak ditemukan"));
        doc.setFmeaNumber(req.fmeaNumber().trim());
        doc.setPart(part);
        doc.setItemNumber(part.getPartNumber() == null ? null : part.getPartNumber().trim());
        doc.setProcessResponsibility(trim(req.processResponsibility()));
        doc.setKeyDate(req.keyDate());
        doc.setModelYears(trim(req.modelYears()));
        doc.setCustomer(trim(req.customer()));
        doc.setPreparedBy(trim(req.preparedBy()));
        doc.setCoreTeam(trim(req.coreTeam()));
        doc.setFmeaDate(req.fmeaDate());
        doc.setRevision(trim(req.revision()));
    }

    private FmeaDocument findDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Dokumen FMEA tidak ditemukan"));
    }

    // ---------- Item ----------

    @Transactional
    public FmeaItemResponse createItem(Long documentId, FmeaItemRequest req, String username) {
        FmeaItem item = new FmeaItem();
        item.setDocument(findDocument(documentId));
        applyItem(item, req);
        if (item.getSortOrder() == null) {
            item.setSortOrder((int) itemRepository.countByDocumentId(documentId) + 1);
        }
        item.setCreatedBy(username);
        return FmeaItemResponse.from(itemRepository.save(item));
    }

    /**
     * Item Validated hanya bisa diedit ADMIN, dan setelah diedit kembali ke Draft (perlu validasi ulang).
     * Poka-Yoke diubah lewat Risk Analysis dan tidak terkena aturan ini.
     */
    @Transactional
    public FmeaItemResponse updateItem(Long itemId, FmeaItemRequest req, String username, boolean isAdmin) {
        FmeaItem item = findItem(itemId);
        if (FmeaItem.STATUS_VALIDATED.equals(item.getValidationStatus())) {
            if (!isAdmin) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Item yang sudah divalidasi hanya bisa diedit Admin");
            }
            item.setValidationStatus(FmeaItem.STATUS_DRAFT);
            item.setValidatedBy(null);
            item.setValidatedAt(null);
        }
        applyItem(item, req);
        item.setUpdatedBy(username);
        item.setUpdatedAt(LocalDateTime.now());
        return FmeaItemResponse.from(itemRepository.save(item));
    }

    /** Draft -> Validated. Hak akses ADMIN dicek di WebSecurityConfig. Validasi ulang tidak mengubah apa pun. */
    @Transactional
    public FmeaItemResponse validateItem(Long itemId, String username) {
        FmeaItem item = findItem(itemId);
        if (!FmeaItem.STATUS_VALIDATED.equals(item.getValidationStatus())) {
            item.setValidationStatus(FmeaItem.STATUS_VALIDATED);
            item.setValidatedBy(username);
            item.setValidatedAt(LocalDateTime.now());
            itemRepository.save(item);
        }
        return FmeaItemResponse.from(item);
    }

    /** Item Draft boleh dihapus semua user login; item Validated hanya ADMIN. */
    @Transactional
    public void deleteItem(Long itemId, boolean isAdmin) {
        FmeaItem item = findItem(itemId);
        if (FmeaItem.STATUS_VALIDATED.equals(item.getValidationStatus()) && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Item yang sudah divalidasi hanya bisa dihapus Admin");
        }
        actionRepository.deleteAll(actionRepository.findHistory(itemId));
        itemRepository.delete(item);
    }

    private void applyItem(FmeaItem item, FmeaItemRequest req) {
        item.setRpn(FmeaRules.hitungRpn(req.severity(), req.occurrence(), req.detection()));
        if (req.sortOrder() != null) {
            item.setSortOrder(req.sortOrder());
        }
        item.setProcessFunction(req.processFunction().trim());
        item.setRequirement(trim(req.requirement()));
        item.setPotentialFailureMode(req.potentialFailureMode().trim());
        item.setPotentialEffect(trim(req.potentialEffect()));
        item.setSeverity(req.severity());
        item.setClassification(trim(req.classification()));
        item.setPotentialCause(trim(req.potentialCause()));
        item.setControlPreventive(trim(req.controlPreventive()));
        item.setOccurrence(req.occurrence());
        item.setControlDetection(trim(req.controlDetection()));
        item.setDetection(req.detection());
        item.setRecommendedAction(trim(req.recommendedAction()));
        item.setResponsibility(trim(req.responsibility()));
        item.setTargetDate(req.targetDate());
        item.setPokaYoke(trim(req.pokaYoke()));
        item.setDefectType(findDefectType(req.defectTypeId()));
    }

    private DefectType findDefectType(Long id) {
        if (id == null) {
            return null;
        }
        return defectTypeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jenis defect tidak ditemukan"));
    }

    private FmeaItem findItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item FMEA tidak ditemukan"));
    }

    private static String trim(String value) {
        if (value == null) {
            return null;
        }
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
