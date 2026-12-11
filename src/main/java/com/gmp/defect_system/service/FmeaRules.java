package com.gmp.defect_system.service;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Aturan dasar FMEA: rentang peringkat S, O, D dan perhitungan RPN. */
public final class FmeaRules {

    public static final int MIN_RATING = 1;
    public static final int MAX_RATING = 10;

    private FmeaRules() {
    }

    /** RPN = Severity x Occurrence x Detection. Nilai di luar 1-10 ditolak. */
    public static int hitungRpn(Integer severity, Integer occurrence, Integer detection) {
        cekRating("Severity", severity);
        cekRating("Occurrence", occurrence);
        cekRating("Detection", detection);
        return severity * occurrence * detection;
    }

    private static void cekRating(String nama, Integer nilai) {
        if (nilai == null || nilai < MIN_RATING || nilai > MAX_RATING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    nama + " harus " + MIN_RATING + " sampai " + MAX_RATING);
        }
    }
}
