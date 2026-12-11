# Kuesioner System Usability Scale (SUS): Fitur FMEA MONIDA

Kuesioner ini mengukur kemudahan penggunaan fitur baru MONIDA: Master FMEA, Rekomendasi Perbaikan, Risk Analysis, validasi, dan riwayat tindakan. Responden adalah pengguna aplikasi (Admin dan QC/Operator) setelah mencoba fitur tersebut.

## Petunjuk pengisian

Beri tanda pada satu angka untuk setiap pernyataan sesuai pengalaman Anda menggunakan fitur FMEA di MONIDA.

| Skala | Keterangan |
|---|---|
| 1 | Sangat Tidak Setuju |
| 2 | Tidak Setuju |
| 3 | Netral |
| 4 | Setuju |
| 5 | Sangat Setuju |

## Identitas responden

- Nama / kode responden: ............................
- Peran: Admin / QC (Operator)
- Tanggal pengisian: ............................

## Pernyataan

| No | Pernyataan | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|---|
| 1 | Saya berpikir akan menggunakan sistem ini lagi | | | | | |
| 2 | Saya merasa suatu sistem tidak seharusnya dibuat serumit ini | | | | | |
| 3 | Saya merasa sistem ini mudah untuk digunakan | | | | | |
| 4 | Saya membutuhkan bantuan dari orang teknis untuk menggunakan sistem ini | | | | | |
| 5 | Saya merasa fitur-fitur pada sistem ini berjalan dengan semestinya | | | | | |
| 6 | Saya merasa ada ketidaksesuaian alur atau fitur pada sistem ini | | | | | |
| 7 | Saya merasa kebanyakan orang dapat mempelajari sistem ini dengan mudah dan cepat | | | | | |
| 8 | Saya merasa sistem ini membingungkan | | | | | |
| 9 | Saya merasa tidak ada hambatan dan percaya diri saat menggunakan sistem ini | | | | | |
| 10 | Saya perlu belajar terlebih dahulu sebelum menggunakan sistem ini | | | | | |

Pernyataan bernomor ganjil bersifat positif, pernyataan bernomor genap bersifat negatif.

## Cara menghitung skor

Untuk setiap responden:

1. Pernyataan ganjil (1, 3, 5, 7, 9): skor = jawaban − 1.
2. Pernyataan genap (2, 4, 6, 8, 10): skor = 5 − jawaban.
3. Jumlahkan skor kesepuluh pernyataan (rentang 0 sampai 40).
4. Kalikan jumlah tersebut dengan 2,5. Hasilnya skor SUS responden (rentang 0 sampai 100).

Skor SUS akhir adalah rata-rata skor seluruh responden:

```
Skor SUS responden = (Σ(P_ganjil − 1) + Σ(5 − P_genap)) × 2,5
Skor SUS akhir     = jumlah skor SUS responden ÷ jumlah responden
```

Contoh: responden yang menjawab 3 untuk semua pernyataan memperoleh (5 × 2 + 5 × 2) × 2,5 = 50.

Skor 68 umum dipakai sebagai batas rata-rata hasil SUS (Sauro, 2011). Skor di atas 68 berarti kegunaan sistem di atas rata-rata.

## Rekap

Gunakan `sus_rekap.xlsx`. Isi jawaban 1 sampai 5 pada kolom P1 sampai P10 untuk setiap responden (tersedia 30 baris). Skor SUS per responden, jumlah responden, dan rata-rata skor terhitung otomatis. Baris yang belum lengkap 10 jawaban tidak ikut dihitung. Rumus sudah diuji: jawaban 3 semua menghasilkan 50, pola terbaik menghasilkan 100, pola terburuk menghasilkan 0.

## Sumber

- Instrumen asli: Brooke, J. (1996). SUS: A "quick and dirty" usability scale. Dalam *Usability Evaluation in Industry*. Taylor & Francis.
- Redaksi pernyataan Bahasa Indonesia mengikuti Tabel 1 pada: Aini, I. H., Rindri, Y. A., & Zain, M. S. (2026). Evaluasi Usability Sistem Reservasi Ruang Kelas dan Laboratorium Berbasis Web dengan Pendekatan System Usability Scale. *Jurnal Teknologi Terpadu*, 12(1), 165–172.
- Adaptasi Bahasa Indonesia yang tervalidasi: Sharfina, Z., & Santoso, H. B. (2016). An Indonesian adaptation of the System Usability Scale (SUS). Bila pembimbing mensyaratkan redaksi persis dari adaptasi ini, sesuaikan teks pernyataan dengan naskah aslinya.
- Batas rata-rata 68: Sauro, J. (2011). *A Practical Guide to the System Usability Scale*. Measuring Usability LLC.
