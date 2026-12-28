package com.gmp.defect_system.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Aturan FMEA: rentang peringkat S, O, D, perhitungan RPN, dan ambang prioritas. */
public final class FmeaRules {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 10;

    // Aturan prioritas sesuai panduan pengisian FMEA perusahaan.
    /** S sama dengan atau di atas nilai ini ditandai prioritas (diperiksa sebelum RPN). */
    public static final int SEVERITY_PRIORITY = 7;
    /** O di atas nilai ini perlu kontrol ketat (SPC / inspeksi 100%). */
    public static final int OCCURRENCE_STRICT = 8;
    /** Defect dipilih sebagai kandidat Pareto selama kumulatif sebelumnya di bawah persen ini. */
    public static final double PARETO_CUTOFF = 80.0;

    private FmeaRules() {
    }

    /** RPN = Severity x Occurrence x Detection. Nilai di luar 1-10 ditolak. */
    public static int hitungRpn(Integer severity, Integer occurrence, Integer detection) {
        cekRating("Severity", severity);
        cekRating("Occurrence", occurrence);
        cekRating("Detection", detection);
        return severity * occurrence * detection;
    }

    public static boolean isSeverityPriority(Integer severity) {
        return severity != null && severity >= SEVERITY_PRIORITY;
    }

    public static boolean isOccurrenceStrict(Integer occurrence) {
        return occurrence != null && occurrence > OCCURRENCE_STRICT;
    }

    private static void cekRating(String nama, Integer nilai) {
        if (nilai == null || nilai < MIN_RATING || nilai > MAX_RATING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    nama + " harus " + MIN_RATING + " sampai " + MAX_RATING);
        }
    }
}
