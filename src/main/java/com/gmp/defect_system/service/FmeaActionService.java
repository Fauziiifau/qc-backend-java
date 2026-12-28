package com.gmp.defect_system.service;

import com.gmp.defect_system.dto.FmeaActionRequest;
import com.gmp.defect_system.dto.FmeaActionResponse;
import com.gmp.defect_system.entity.FmeaAction;
import com.gmp.defect_system.entity.FmeaItem;
import com.gmp.defect_system.repository.FmeaActionRepository;
import com.gmp.defect_system.repository.FmeaItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

/**
 * Riwayat tindakan perbaikan per item FMEA (Action Results).
 * Tindakan DONE dikunci; nilai S/O/D item tidak diubah, hasilnya disimpan di tindakan.
 */
@Service
public class FmeaActionService {

    private static final Set<String> STATUS = Set.of(
            FmeaAction.STATUS_OPEN, FmeaAction.STATUS_IN_PROGRESS, FmeaAction.STATUS_DONE);

    private final FmeaActionRepository actionRepository;
    private final FmeaItemRepository itemRepository;

    public FmeaActionService(FmeaActionRepository actionRepository, FmeaItemRepository itemRepository) {
        this.actionRepository = actionRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public List<FmeaActionResponse> history(Long itemId) {
        findItem(itemId);
        return actionRepository.findHistory(itemId).stream().map(FmeaActionResponse::from).toList();
    }

    @Transactional
    public FmeaActionResponse create(Long itemId, FmeaActionRequest req, String username) {
        FmeaAction action = new FmeaAction();
        action.setItem(findItem(itemId));
        action.setCreatedBy(username);
        apply(action, req);
        return FmeaActionResponse.from(actionRepository.save(action));
    }

    @Transactional
    public FmeaActionResponse update(Long actionId, FmeaActionRequest req, String username) {
        FmeaAction action = actionRepository.findById(actionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tindakan tidak ditemukan"));
        if (FmeaAction.STATUS_DONE.equals(action.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Tindakan yang sudah Done tidak bisa diubah. Buat tindakan baru untuk perbaikan lanjutan.");
        }
        apply(action, req);
        return FmeaActionResponse.from(actionRepository.save(action));
    }

    private void apply(FmeaAction action, FmeaActionRequest req) {
        String status = req.status() == null ? null : req.status().trim().toUpperCase();
        if (status == null || !STATUS.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status harus Open, In Progress, atau Done");
        }
        if (req.actionTaken() == null || req.actionTaken().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Action Taken wajib diisi");
        }
        action.setActionTaken(req.actionTaken().trim());
        action.setPic(req.pic() == null || req.pic().isBlank() ? null : req.pic().trim());
        action.setTargetDate(req.targetDate());
        action.setStatus(status);

        if (FmeaAction.STATUS_DONE.equals(status)) {
            if (req.completedDate() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tanggal selesai wajib diisi untuk tindakan Done");
            }
            if (req.severityAfter() == null || req.occurrenceAfter() == null || req.detectionAfter() == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "S, O, dan D sesudah tindakan wajib diisi");
            }
            int rpnAfter = FmeaRules.hitungRpn(req.severityAfter(), req.occurrenceAfter(), req.detectionAfter());
            FmeaItem item = action.getItem();
            action.setCompletedDate(req.completedDate());
            action.setSeverityAfter(req.severityAfter());
            action.setOccurrenceAfter(req.occurrenceAfter());
            action.setDetectionAfter(req.detectionAfter());
            action.setRpnAfter(rpnAfter);
            action.setSeverityBefore(item.getSeverity());
            action.setOccurrenceBefore(item.getOccurrence());
            action.setDetectionBefore(item.getDetection());
            action.setRpnBefore(item.getRpn());
        } else {
            // Nilai sesudah hanya dicatat saat tindakan selesai.
            action.setCompletedDate(null);
            action.setSeverityAfter(null);
            action.setOccurrenceAfter(null);
            action.setDetectionAfter(null);
            action.setRpnAfter(null);
        }
    }

    private FmeaItem findItem(Long itemId) {
        return itemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item FMEA tidak ditemukan"));
    }
}
