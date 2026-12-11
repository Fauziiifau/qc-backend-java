package com.gmp.defect_system.service;

import com.gmp.defect_system.dto.DefectParetoRow;
import com.gmp.defect_system.dto.ItemDefectRow;
import com.gmp.defect_system.dto.ItemParetoDto;
import com.gmp.defect_system.dto.PartDefectRow;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Layanan agregasi NG berdasarkan ID item, tanpa mengubah DashboardService lama. */
@Service
public class ItemParetoService {
    private static final String JPQL =
            "SELECT new com.gmp.defect_system.dto.ItemDefectRow(" +
                    "p.id, p.partName, p.partNumber, d.name, SUM(n.quantity)) " +
                    "FROM NgData n " +
                    "JOIN n.part p " +
                    "JOIN n.defectType d " +
                    "WHERE n.defectDate BETWEEN :startDate AND :endDate " +
                    "GROUP BY p.id, p.partName, p.partNumber, d.name";

    // Pareto per part + jenis defect (dengan ID) untuk Risk Analysis, dengan filter part opsional.
    private static final String JPQL_PART_DEFECT =
            "SELECT new com.gmp.defect_system.dto.PartDefectRow(" +
                    "p.id, p.partName, p.partNumber, d.id, d.name, SUM(n.quantity)) " +
                    "FROM NgData n " +
                    "JOIN n.part p " +
                    "JOIN n.defectType d " +
                    "WHERE n.defectDate BETWEEN :startDate AND :endDate " +
                    "AND (:partId IS NULL OR p.id = :partId) " +
                    "GROUP BY p.id, p.partName, p.partNumber, d.id, d.name";

    private final EntityManager entityManager;

    public ItemParetoService(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    /**
     * Pareto per item: total NG setiap item dihitung dari seluruh jenis defect.
     * ID item digunakan sebagai key untuk menghindari penggabungan dua part
     * yang memiliki nama sama. Tidak mengubah endpoint Pareto lama.
     */
    public List<ItemParetoDto> getParetoByItem(LocalDate start, LocalDate end) {
        List<ItemDefectRow> rows = entityManager.createQuery(JPQL, ItemDefectRow.class)
                .setParameter("startDate", start)
                .setParameter("endDate", end)
                .getResultList();
        Map<Long, List<ItemDefectRow>> byItem = new LinkedHashMap<>();
        for (ItemDefectRow row : rows) {
            byItem.computeIfAbsent(row.itemId(), id -> new ArrayList<>()).add(row);
        }

        List<ItemParetoDto> items = new ArrayList<>();
        for (List<ItemDefectRow> group : byItem.values()) {
            ItemDefectRow first = group.get(0);
            long total = 0;
            List<ItemParetoDto.DefectDetailDto> details = new ArrayList<>();
            for (ItemDefectRow row : group) {
                long qty = row.quantity() == null ? 0L : row.quantity();
                total += qty;
                details.add(new ItemParetoDto.DefectDetailDto(row.defectName(), qty));
            }
            details.sort(Comparator.comparingLong(ItemParetoDto.DefectDetailDto::quantity).reversed());
            items.add(new ItemParetoDto(first.itemId(), first.itemName(), first.partNumber(),
                    total, details.size(), 0.0, details));
        }

        // Pareto: nilai terbesar lebih dahulu, bukan urutan alfabet.
        items.sort(Comparator.comparingLong(ItemParetoDto::totalQuantity).reversed()
                .thenComparing(ItemParetoDto::itemName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(ItemParetoDto::itemId));
        double[] cumulative = cumulativePercentages(items.stream().mapToLong(ItemParetoDto::totalQuantity).toArray());
        List<ItemParetoDto> result = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            ItemParetoDto item = items.get(i);
            result.add(new ItemParetoDto(item.itemId(), item.itemName(), item.partNumber(),
                    item.totalQuantity(), item.totalDefectTypes(), cumulative[i], item.defects()));
        }
        return result;
    }

    /**
     * Pareto kombinasi part + jenis defect, terbesar lebih dahulu.
     * Kandidat Pareto: baris yang kumulatif sebelumnya masih di bawah FmeaRules.PARETO_CUTOFF.
     */
    @Transactional(readOnly = true)
    public List<DefectParetoRow> getParetoByPartDefect(LocalDate start, LocalDate end, Long partId) {
        List<PartDefectRow> rows = new ArrayList<>(entityManager.createQuery(JPQL_PART_DEFECT, PartDefectRow.class)
                .setParameter("startDate", start)
                .setParameter("endDate", end)
                .setParameter("partId", partId)
                .getResultList());
        rows.sort(Comparator.comparingLong((PartDefectRow r) -> r.quantity() == null ? 0L : r.quantity()).reversed()
                .thenComparing(PartDefectRow::partName, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(PartDefectRow::defectName, String.CASE_INSENSITIVE_ORDER));

        long[] quantities = rows.stream().mapToLong(r -> r.quantity() == null ? 0L : r.quantity()).toArray();
        long grandTotal = Arrays.stream(quantities).sum();
        double[] cumulative = cumulativePercentages(quantities);
        List<DefectParetoRow> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            PartDefectRow r = rows.get(i);
            double sebelumnya = i == 0 ? 0.0 : cumulative[i - 1];
            double persen = grandTotal == 0 ? 0.0 : Math.round((quantities[i] * 10000.0) / grandTotal) / 100.0;
            result.add(new DefectParetoRow(r.partId(), r.partName(), r.partNumber(), r.defectTypeId(), r.defectName(),
                    quantities[i], persen, cumulative[i], sebelumnya < FmeaRules.PARETO_CUTOFF));
        }
        return result;
    }

    /** Persen kumulatif (2 desimal) dari daftar jumlah yang sudah diurutkan terbesar lebih dahulu. */
    static double[] cumulativePercentages(long[] quantities) {
        long grandTotal = Arrays.stream(quantities).sum();
        double[] result = new double[quantities.length];
        long runningTotal = 0;
        for (int i = 0; i < quantities.length; i++) {
            runningTotal += quantities[i];
            result[i] = grandTotal == 0 ? 0.0 : Math.round((runningTotal * 10000.0) / grandTotal) / 100.0;
        }
        return result;
    }

}