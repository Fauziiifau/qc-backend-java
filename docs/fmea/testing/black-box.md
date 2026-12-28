# Pengujian Black Box: Fitur FMEA MONIDA

Tanggal pengujian: 11 Desember 2026. Lingkungan: backend dan frontend lokal, database PostgreSQL 17.6 lokal berisi salinan data part, jenis defect, dan data NG, plus seed FMEA.

Setiap skenario dijalankan, bukan hanya ditulis. Kolom Hasil berisi keluaran nyata dari salah satu cara berikut:

- **API**: skrip curl terhadap endpoint backend (akun ADMIN dan OPERATOR lokal).
- **UI**: pengujian otomatis lewat browser (Playwright, Chromium) yang mengklik dan mengisi halaman seperti pengguna.
- **Unit**: pengujian otomatis backend (JUnit) pada database uji terpisah.

| No | Fitur | Skenario | Input | Hasil yang diharapkan | Hasil | Status |
|---|---|---|---|---|---|---|
| 1 | Master FMEA | Membuka daftar dokumen FMEA | Login sebagai OPERATOR, buka menu Master FMEA | Daftar dokumen tampil dengan No. FMEA, part, S maks, RPN maks | UI: dua dokumen FMEA/CNC/001 (STAY RR FENDER B dan STAY COVER INNER) tampil | Berhasil |
| 2 | Master FMEA | Simpan dokumen dengan field wajib kosong | No. FMEA kosong, part tidak dipilih | Data ditolak, pesan error tampil di bawah field | API: HTTP 400 "No. FMEA wajib diisi, Item (part) wajib dipilih". UI: kedua pesan tampil di bawah field | Berhasil |
| 3 | Master FMEA | No. FMEA sudah dipakai dokumen lain | No. FMEA = FMEA/CNC/001 | Muncul peringatan, dokumen tetap bisa disimpan | API: used = True, count = 2. UI: peringatan "Nomor ini sudah dipakai 2 dokumen lain", dokumen tetap tersimpan | Berhasil |
| 4 | Master FMEA | Simpan dokumen baru dengan data valid | No. FMEA, part STAY BODY SIDE COVER, customer, rev | Dokumen tersimpan, Item Number terisi dari part number | API: HTTP 201, itemNumber = 50217-K59J-A700-H1-ND. UI: diarahkan ke halaman dokumen baru | Berhasil |
| 5 | Item FMEA | Nilai S/O/D di luar 1 sampai 10 | S = 0; S = 11; O = 0 dan D = 12 | Ditolak dengan pesan rentang 1 sampai 10 | API: ketiganya HTTP 400, "Severity harus 1 sampai 10", "Occurrence harus 1 sampai 10; Detection harus 1 sampai 10" | Berhasil |
| 6 | Item FMEA | Simpan item dengan field wajib kosong | Process Function, Failure Mode, dan Severity kosong | Ditolak, error per field | API: HTTP 400, field potentialFailureMode, processFunction, severity. UI: "Process Function wajib diisi", "Severity wajib dipilih" | Berhasil |
| 7 | Item FMEA | Dropdown S/O/D sesuai tabel perusahaan | Buka form tambah item, pilih S = 8 | Pilihan hanya 1 sampai 10 dengan label kategori; deskripsi kriteria tampil | UI: pilihan 10 sampai 1 (+ "Pilih"), S = 8 berlabel SANGAT PARAH dan menampilkan deskripsi dari instruksi kerja | Berhasil |
| 8 | Item FMEA | RPN dihitung otomatis di server | S = 5, O = 4, D = 4, client mengirim rpn = 999 | RPN tersimpan 80, nilai dari client diabaikan | API: rpn tersimpan 80 | Berhasil |
| 9 | Item FMEA | Warna badge RPN sesuai level | S = 8, O = 4, D = 4 (RPN 128) | Badge merah (Tinggi, ≥ 100) | UI: pratinjau "128 · Tinggi", badge di tabel berwarna merah | Berhasil |
| 10 | Item FMEA | Auto-isi rekomendasi cocok part + proses + defect | Part STAY COVER INNER, proses Bending, defect Tidak masuk dimensi | Potential Cause dan Recommended Action terisi dari library, label "Cocok part + proses + defect" | API: matchLevel = PART. UI: kedua field terisi, label tampil | Berhasil |
| 11 | Item FMEA | Auto-isi fallback proses + defect | Part tanpa data di library, proses "bending", defect Tidak masuk dimensi | Terisi dari baris proses + defect | API: matchLevel = PROSES_DEFECT | Berhasil |
| 12 | Item FMEA | Tidak ada rekomendasi | Proses Penerimaan Material, defect Dent | Field tidak diubah, muncul info isi manual | API: matchLevel = NONE. UI: "Tidak ada rekomendasi untuk proses dan jenis defect ini", Potential Cause tetap kosong | Berhasil |
| 13 | Item FMEA | Ketikan user tidak ditimpa auto-isi | Ubah Potential Cause manual, lalu ganti proses | Teks user tetap, muncul tombol "Pakai rekomendasi" | UI: teks "Penyebab dari tim QC" tetap; tombol muncul dan mengisi ulang dari library saat diklik | Berhasil |
| 14 | Master FMEA | OPERATOR menghapus dokumen | Akun OPERATOR | Tombol hapus tidak tampil, API menolak | UI: tombol hapus tidak ada. API: HTTP 403 | Berhasil |
| 15 | Master FMEA | ADMIN menghapus dokumen | Akun ADMIN, konfirmasi hapus | Dokumen dan item terhapus | API: HTTP 200, dokumen dibuka lagi HTTP 404. Unit: item ikut terhapus | Berhasil |
| 16 | Rekomendasi Perbaikan | Cari, filter, dan paginasi | Filter proses Welding Robot, kata kunci "spatter", halaman 2 | Data tersaring di server dan berpindah halaman | UI: 709 rekomendasi, 36 halaman; filter Welding Robot 21 data; halaman 2 tampil | Berhasil |
| 17 | Rekomendasi Perbaikan | OPERATOR menambah rekomendasi | Proses Bending, defect, penyebab, tindakan | Tersimpan | API: HTTP 201 | Berhasil |
| 18 | Rekomendasi Perbaikan | OPERATOR menghapus rekomendasi | Akun OPERATOR | Tombol hapus tidak tampil, API menolak | UI: tombol hapus tidak ada (ADMIN melihatnya). API: HTTP 403 | Berhasil |
| 19 | Rekomendasi Perbaikan | Ubah library tidak mengubah item tersimpan | Item dibuat dari rekomendasi, lalu rekomendasi diubah | Penyebab dan tindakan di item tetap | Unit: item tetap "Punch aus" / "Ganti punch" setelah library diubah | Berhasil |
| 20 | Risk Analysis | Severity flag (S ≥ 7) didahulukan | Part STAY COVER INNER, periode 2026 | Item S = 8 di urutan teratas dengan flag "Prioritas S" walau RPN lebih kecil | API: urutan 1 Storage / Delivery to CNC, S = 8, RPN 96. UI: dua baris teratas berlabel Prioritas S | Berhasil |
| 21 | Risk Analysis | Flag O > 8 | Item S9 O1 D1 (RPN 9), S3 O9 D2 (RPN 54), S6 O8 D6 (RPN 288) | O = 9 ditandai kontrol ketat, O = 8 tidak; urutan flag S, lalu flag O, lalu RPN | Unit: urutan RPN 9 (flag S), RPN 54 (flag O), RPN 288; flag O hanya pada O = 9 | Berhasil |
| 22 | Risk Analysis | Kandidat Pareto 80% dan defect tanpa FMEA | Part STAY COVER INNER, periode 2026 | Defect di 80% kumulatif ditandai; defect kandidat tanpa item FMEA terdaftar | API: kandidat Dent 48,36%, Nut miring 75,82%, Penyok/Tidak Rata 100%; tanpa FMEA: Nut miring | Berhasil |
| 23 | Risk Analysis | Periode tanpa data dan tanggal terbalik | Periode 2020; mulai 2021 > akhir 2020 | Pareto kosong, item tetap tampil; tanggal terbalik ditolak | UI: total 0 pcs, "Tidak ada data defect pada periode ini", pesan tanggal tampil. API: HTTP 400 | Berhasil |
| 24 | Risk Analysis | Edit Poka-Yoke | Isi Poka-Yoke pada item Final Inspection, klik Simpan | Tersimpan dan tetap ada setelah halaman dimuat ulang | UI: toast "Poka-Yoke disimpan.", nilai tetap setelah reload | Berhasil |
| 25 | Validasi | OPERATOR memvalidasi item | Akun OPERATOR | Ditolak, tombol Validasi tidak tampil | UI: tombol tidak ada. API: HTTP 403 | Berhasil |
| 26 | Validasi | ADMIN memvalidasi item | Akun ADMIN, konfirmasi | Status Validated, nama validator tercatat | API: VALIDATED oleh admin_lokal. UI: badge Validated "oleh admin_lokal" | Berhasil |
| 27 | Validasi | Edit item yang sudah Validated | OPERATOR lalu ADMIN mengubah S menjadi 6 | OPERATOR ditolak; edit ADMIN mengembalikan status ke Draft | API: OPERATOR HTTP 403; ADMIN status DRAFT, RPN 96. UI: tombol edit/hapus tidak tampil untuk OPERATOR | Berhasil |
| 28 | Tindakan Perbaikan | Action Taken kosong | Action Taken kosong, status Open | Ditolak dengan pesan | API: HTTP 400 "Action Taken wajib diisi". UI: pesan tampil di bawah field | Berhasil |
| 29 | Tindakan Perbaikan | Done tanpa S/O/D sesudah | Status Done, tanggal selesai, S/O/D kosong | Ditolak | API: HTTP 400 "S, O, dan D sesudah tindakan wajib diisi". UI: "Severity sesudah wajib dipilih" | Berhasil |
| 30 | Tindakan Perbaikan | Perbandingan RPN sebelum dan sesudah | Item S5 O4 D4, tindakan Done S5 O2 D3 | RPN sesudah dihitung, perbandingan tampil | UI: 80 → 30 "turun 63%", kolom Action Results RPN 30, RPN item tetap 80. API: 96 → 36 | Berhasil |
| 31 | Tindakan Perbaikan | Perbaikan hanya menurunkan Detection | S dan O tetap, D 4 → 2 | Catatan "perbaikan di Detection kurang dianjurkan" tampil | API: detectionOnly = True. UI: catatan tampil di form dan di riwayat | Berhasil |
| 32 | Tindakan Perbaikan | Tindakan Done dikunci | Ubah tindakan yang sudah Done | Ditolak | API: HTTP 409 "Tindakan yang sudah Done tidak bisa diubah". UI: tombol "Tandai Done" hilang | Berhasil |
| 33 | Keamanan | Akses tanpa login | GET /api/fmea/documents dan /api/risk-analysis tanpa token | Ditolak | API: keduanya HTTP 403 | Berhasil |
| 34 | Tampilan | Tema gelap dan layar HP | Lebar 390 px, tema gelap, halaman dokumen, Risk Analysis, panel tindakan | Tampilan gelap, tidak ada geser halaman ke samping | UI: kelas dark aktif, lebar halaman tidak melebihi layar pada ketiga halaman | Berhasil |

## Ringkasan

- Total skenario: 34. Berhasil: 34. Gagal: 0.
- Rincian run: skrip API 29 pemeriksaan lolos, pengujian UI 17 skenario lolos, pengujian unit backend 50 test lolos.
- Selama pengembangan, pengujian menemukan dan sudah memperbaiki: tampilan kosong saat pindah dari dokumen baru ke dokumen tersimpan, modal tertutup navbar, serta penghapusan item/dokumen yang gagal ketika riwayat tindakan sudah dimuat.
