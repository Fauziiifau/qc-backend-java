package com.gmp.defect_system.dto;

import java.util.List;

/** Hasil cek No. FMEA: nomor boleh ganda, tapi form menampilkan peringatan bila sudah dipakai. */
public record FmeaNumberCheck(boolean used, int count, List<String> usedBy) {}
