package com.gmp.defect_system.service;

import com.gmp.defect_system.dto.PageResponse;
import com.gmp.defect_system.dto.RecommendationOptions;
import com.gmp.defect_system.dto.RecommendationSuggestion;
import com.gmp.defect_system.dto.RepairRecommendationRequest;
import com.gmp.defect_system.dto.RepairRecommendationResponse;
import com.gmp.defect_system.entity.DefectType;
import com.gmp.defect_system.entity.Part;
import com.gmp.defect_system.entity.RepairRecommendation;
import com.gmp.defect_system.repository.DefectTypeRepository;
import com.gmp.defect_system.repository.PartRepository;
import com.gmp.defect_system.repository.RepairRecommendationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Library rekomendasi perbaikan. Perubahan di sini hanya berlaku untuk item FMEA berikutnya,
 * karena item menyimpan salinan teks penyebab dan tindakan.
 */
@Service
public class RepairRecommendationService {

    private static final int MAX_PAGE_SIZE = 100;

    private final RepairRecommendationRepository repository;
    private final PartRepository partRepository;
    private final DefectTypeRepository defectTypeRepository;

    public RepairRecommendationService(RepairRecommendationRepository repository, PartRepository partRepository,
                                       DefectTypeRepository defectTypeRepository) {
        this.repository = repository;
        this.partRepository = partRepository;
        this.defectTypeRepository = defectTypeRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<RepairRecommendationResponse> search(String q, String partNumber, String proses,
                                                              String defect, int page, int size) {
        int ukuran = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        PageRequest pageable = PageRequest.of(Math.max(page, 0), ukuran, Sort.by("id"));
        String kata = blankToNull(q) == null ? null : "%" + q.trim().toLowerCase() + "%";
        return PageResponse.of(repository.search(kata, lower(partNumber), lower(proses), lower(defect), pageable),
                RepairRecommendationResponse::from);
    }

    @Transactional(readOnly = true)
    public RecommendationOptions getOptions() {
        List<RecommendationOptions.PartOption> parts = repository.findDistinctParts().stream()
                .map(r -> new RecommendationOptions.PartOption((String) r[0], (String) r[1])).toList();
        return new RecommendationOptions(parts, repository.findDistinctProses(), repository.findDistinctDefectNames());
    }

    @Transactional
    public RepairRecommendationResponse create(RepairRecommendationRequest req, String username) {
        RepairRecommendation r = new RepairRecommendation();
        apply(r, req);
        r.setCreatedBy(username);
        return RepairRecommendationResponse.from(repository.save(r));
    }

    @Transactional
    public RepairRecommendationResponse update(Long id, RepairRecommendationRequest req, String username) {
        RepairRecommendation r = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Rekomendasi tidak ditemukan"));
        apply(r, req);
        r.setUpdatedBy(username);
        r.setUpdatedAt(LocalDateTime.now());
        return RepairRecommendationResponse.from(repository.save(r));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Rekomendasi tidak ditemukan");
        }
        repository.deleteById(id);
    }

    /**
     * Auto-isi Potential Cause dan Recommended Action.
     * Prioritas: cocok part + proses + defect, bila tidak ada pakai proses + defect saja.
     * Proses dan nama defect dibandingkan tanpa beda huruf besar/kecil dan spasi berlebih.
     */
    @Transactional(readOnly = true)
    public RecommendationSuggestion suggest(Long partId, String proses, Long defectTypeId) {
        String prosesKey = normalize(proses);
        if (prosesKey == null || defectTypeId == null) {
            return RecommendationSuggestion.none();
        }
        DefectType defect = defectTypeRepository.findById(defectTypeId).orElse(null);
        if (defect == null) {
            return RecommendationSuggestion.none();
        }
        String defectKey = normalize(defect.getName());

        RepairRecommendation umum = null;
        for (RepairRecommendation r : repository.findCandidates(defectTypeId)) {
            boolean defectCocok = r.getDefectType() != null || defectKey.equals(normalize(r.getDefectName()));
            if (!defectCocok || !prosesKey.equals(normalize(r.getProses()))) {
                continue;
            }
            if (partId != null && r.getPart() != null && partId.equals(r.getPart().getId())) {
                return toSuggestion("PART", r);
            }
            if (umum == null) {
                umum = r;
            }
        }
        return umum == null ? RecommendationSuggestion.none() : toSuggestion("PROSES_DEFECT", umum);
    }

    private RecommendationSuggestion toSuggestion(String level, RepairRecommendation r) {
        return new RecommendationSuggestion(level, r.getId(), r.getPenyebab(), r.getTindakanPerbaikan());
    }

    private void apply(RepairRecommendation r, RepairRecommendationRequest req) {
        if (req.partId() != null) {
            Part part = partRepository.findById(req.partId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Part tidak ditemukan"));
            r.setPart(part);
            r.setPartNumber(part.getPartNumber() == null ? null : part.getPartNumber().trim());
            r.setPartName(part.getPartName() == null ? null : part.getPartName().trim());
        } else {
            r.setPart(null);
            r.setPartNumber(blankToNull(req.partNumber()));
            r.setPartName(blankToNull(req.partName()));
        }

        if (req.defectTypeId() != null) {
            DefectType defect = defectTypeRepository.findById(req.defectTypeId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jenis defect tidak ditemukan"));
            r.setDefectType(defect);
            r.setDefectName(defect.getName().trim());
        } else if (blankToNull(req.defectName()) != null) {
            r.setDefectType(null);
            r.setDefectName(req.defectName().trim());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Jenis defect wajib diisi");
        }

        r.setProses(req.proses().trim());
        r.setPenyebab(req.penyebab().trim());
        r.setTindakanPerbaikan(req.tindakanPerbaikan().trim());
    }

    /** Huruf kecil, spasi di ujung dibuang, spasi ganda dijadikan satu. */
    static String normalize(String value) {
        String v = blankToNull(value);
        return v == null ? null : v.replaceAll("\\s+", " ").toLowerCase();
    }

    private static String lower(String value) {
        String v = blankToNull(value);
        return v == null ? null : v.toLowerCase();
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String t = value.trim();
        return t.isEmpty() ? null : t;
    }
}
