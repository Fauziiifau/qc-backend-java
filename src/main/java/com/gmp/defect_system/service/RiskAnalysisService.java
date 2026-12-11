package com.gmp.defect_system.service;

import com.gmp.defect_system.dto.DefectParetoRow;
import com.gmp.defect_system.dto.FmeaItemResponse;
import com.gmp.defect_system.dto.RiskAnalysisResponse;
import com.gmp.defect_system.dto.RiskItemRow;
import com.gmp.defect_system.entity.FmeaItem;
import com.gmp.defect_system.repository.FmeaItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Risk Analysis: Pareto defect dari ng_data digabung dengan item FMEA.
 * Urutan prioritas mengikuti panduan perusahaan: Severity dulu, lalu Occurrence, baru RPN.
 */
@Service
public class RiskAnalysisService {

    private static final Comparator<RiskItemRow> PRIORITAS = Comparator
            .comparing(RiskItemRow::severityFlag).reversed()
            .thenComparing(Comparator.comparing(RiskItemRow::occurrenceFlag).reversed())
            .thenComparing(Comparator.comparing(RiskItemRow::rpn).reversed())
            .thenComparing(Comparator.comparingLong(RiskItemRow::ngQuantity).reversed())
            .thenComparing(RiskItemRow::itemId);

    private final ItemParetoService itemParetoService;
    private final FmeaItemRepository itemRepository;

    public RiskAnalysisService(ItemParetoService itemParetoService, FmeaItemRepository itemRepository) {
        this.itemParetoService = itemParetoService;
        this.itemRepository = itemRepository;
    }

    @Transactional(readOnly = true)
    public RiskAnalysisResponse analyze(LocalDate start, LocalDate end, Long partId) {
        List<DefectParetoRow> pareto = itemParetoService.getParetoByPartDefect(start, end, partId);
        Map<String, DefectParetoRow> paretoByKey = new HashMap<>();
        pareto.forEach(p -> paretoByKey.put(key(p.partId(), p.defectTypeId()), p));

        List<RiskItemRow> rows = new ArrayList<>();
        Set<String> tercakup = new HashSet<>();
        for (FmeaItem i : itemRepository.findForRiskAnalysis(partId)) {
            Long itemPartId = i.getDocument().getPart().getId();
            Long defectId = i.getDefectType() == null ? null : i.getDefectType().getId();
            DefectParetoRow p = defectId == null ? null : paretoByKey.get(key(itemPartId, defectId));
            if (defectId != null) {
                tercakup.add(key(itemPartId, defectId));
            }
            rows.add(new RiskItemRow(0, i.getId(), i.getDocument().getId(), i.getDocument().getFmeaNumber(),
                    itemPartId, i.getDocument().getPart().getPartName(), i.getProcessFunction(),
                    i.getPotentialFailureMode(), defectId, i.getDefectType() == null ? null : i.getDefectType().getName(),
                    p == null ? 0L : p.quantity(), p == null ? null : p.cumulativePercentage(),
                    p != null && p.paretoCandidate(), i.getSeverity(), i.getOccurrence(), i.getDetection(), i.getRpn(),
                    FmeaRules.isSeverityPriority(i.getSeverity()), FmeaRules.isOccurrenceStrict(i.getOccurrence()),
                    i.getRecommendedAction(), i.getPokaYoke(), i.getValidationStatus()));
        }
        rows.sort(PRIORITAS);
        List<RiskItemRow> ranked = new ArrayList<>();
        for (int n = 0; n < rows.size(); n++) {
            RiskItemRow r = rows.get(n);
            ranked.add(new RiskItemRow(n + 1, r.itemId(), r.documentId(), r.fmeaNumber(), r.partId(), r.partName(),
                    r.processFunction(), r.potentialFailureMode(), r.defectTypeId(), r.defectName(), r.ngQuantity(),
                    r.cumulativePercentage(), r.paretoCandidate(), r.severity(), r.occurrence(), r.detection(), r.rpn(),
                    r.severityFlag(), r.occurrenceFlag(), r.recommendedAction(), r.pokaYoke(), r.validationStatus()));
        }

        // Defect kandidat Pareto yang belum punya item FMEA pada part tersebut.
        List<DefectParetoRow> belumAdaFmea = pareto.stream()
                .filter(DefectParetoRow::paretoCandidate)
                .filter(p -> !tercakup.contains(key(p.partId(), p.defectTypeId())))
                .toList();

        long totalNg = pareto.stream().mapToLong(DefectParetoRow::quantity).sum();
        return new RiskAnalysisResponse(start, end, partId, totalNg,
                new RiskAnalysisResponse.Rules(FmeaRules.SEVERITY_PRIORITY, FmeaRules.OCCURRENCE_STRICT,
                        FmeaRules.PARETO_CUTOFF),
                pareto, ranked, belumAdaFmea);
    }

    /** Poka-Yoke boleh diisi ADMIN dan OPERATOR di semua status item. */
    @Transactional
    public FmeaItemResponse updatePokaYoke(Long itemId, String pokaYoke, String username) {
        FmeaItem item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item FMEA tidak ditemukan"));
        String isi = pokaYoke == null ? null : pokaYoke.trim();
        item.setPokaYoke(isi == null || isi.isEmpty() ? null : isi);
        item.setUpdatedBy(username);
        item.setUpdatedAt(LocalDateTime.now());
        return FmeaItemResponse.from(itemRepository.save(item));
    }

    private static String key(Long partId, Long defectTypeId) {
        return partId + ":" + defectTypeId;
    }
}
