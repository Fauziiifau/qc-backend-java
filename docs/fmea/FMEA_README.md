# Fitur FMEA MONIDA

Dokumen ini menjelaskan fitur FMEA (Failure Mode and Effects Analysis) yang ditambahkan ke MONIDA: isi fitur, endpoint, cara menjalankan, langkah menyiapkan database Supabase, dan langkah deploy ulang.

Lokasi berkas di repo backend `qc-backend-java`:

```
docs/fmea/
├── FMEA_README.md          dokumen ini
├── sql/
│   ├── fmea_schema.sql     tabel fitur FMEA (jalankan sekali)
│   └── fmea_seed.sql       data awal: kriteria S/O/D, library rekomendasi, 2 dokumen contoh
└── testing/
    ├── black-box.md        hasil pengujian Black Box (34 skenario)
    ├── black-box.docx      versi Word dari black-box.md
    ├── sus.md              kuesioner SUS + cara hitung
    ├── sus.docx            versi Word kuesioner SUS (siap cetak)
    └── sus_rekap.xlsx      rekap skor SUS (rumus otomatis, kosong)
```

## 1. Fitur baru

| Fitur | Halaman | Keterangan |
|---|---|---|
| Master FMEA | `/fmea`, `/fmea/baru`, `/fmea/:id` | Dokumen FMEA per part dengan header sesuai formulir perusahaan (No. FMEA, Item, Item Number, Process Responsibility, Key Date, Model Years, Customer, Prepared by, Core Team, FMEA Date, Rev) dan tabel item mengikuti kolom formulir. No. FMEA boleh sama, form hanya menampilkan peringatan. |
| Penilaian S/O/D | Form item | Dropdown 1 sampai 10 berisi label kategori dan deskripsi dari tabel peringkat di instruksi kerja pengisian FMEA perusahaan. RPN = S × O × D dihitung di server. |
| Auto-isi rekomendasi | Form item | Saat Process Function dan jenis defect dipilih, Potential Cause dan Recommended Action terisi dari library. Prioritas: cocok part + proses + defect, lalu proses + defect saja. Teks yang sudah diubah user tidak ditimpa. |
| Rekomendasi Perbaikan | Master Data, tab "Rekomendasi Perbaikan" | Library penyebab dan tindakan (709 baris dari file rekomendasi perbaikan). Cari, filter part/proses/defect, paginasi. Tambah/edit: Admin dan QC (Operator). Hapus: Admin. OPERATOR melihat menu Master Data tetapi hanya tab ini. Perubahan library hanya berlaku untuk item FMEA berikutnya. |
| Risk Analysis | `/risk-analysis` | Pareto defect dari data NG digabung dengan item FMEA. Prioritas sesuai panduan perusahaan: S ≥ 7 ditandai dan didahulukan, O > 8 ditandai perlu kontrol ketat, lalu urut RPN tertinggi. Kandidat Pareto: defect dalam 80% kumulatif. Ada daftar defect kandidat yang belum punya item FMEA, grafik Pareto, grafik RPN per failure mode, dan Poka-Yoke yang bisa diedit langsung. |
| Validasi | Tabel item | Draft → Validated, hanya Admin. Item Validated hanya bisa diedit/dihapus Admin; edit oleh Admin mengembalikan status ke Draft. |
| Tindakan perbaikan | Tabel item, tombol "Tindakan" | Riwayat tindakan (Open / In Progress / Done). Action Taken bisa diambil dari Recommended Action atau library. Done wajib S/O/D sesudah; RPN sesudah dihitung dan dibandingkan dengan sebelum. Bila hanya Detection yang turun, tampil catatan bahwa perbaikan di Detection kurang dianjurkan. Tindakan Done dikunci. Kolom Action Results di tabel item berisi tindakan Done terakhir; nilai S/O/D item tidak berubah. |

Ambang aturan ada di satu tempat per sisi:

- Backend: `src/main/java/com/gmp/defect_system/service/FmeaRules.java` (S ≥ 7, O > 8, Pareto 80%).
- Frontend: `src/utils/fmeaRules.js` (S ≥ 7, O > 8, Pareto 80%, level RPN: Rendah < 50, Sedang 50–99, Tinggi ≥ 100).

## 2. Endpoint

Semua endpoint wajib login (header `Authorization: Bearer <token>`).

| Method | Path | Akses | Fungsi |
|---|---|---|---|
| GET | `/api/fmea/criteria` | Login | Tabel peringkat S/O/D |
| GET | `/api/fmea/documents` | Login | Daftar dokumen + ringkasan (jumlah item, S maks, RPN maks) |
| GET | `/api/fmea/documents/check-number?number=&excludeId=` | Login | Cek No. FMEA sudah dipakai |
| GET | `/api/fmea/documents/{id}` | Login | Dokumen + item + Action Results |
| POST | `/api/fmea/documents` | Login | Buat dokumen |
| PUT | `/api/fmea/documents/{id}` | Login | Ubah header dokumen |
| DELETE | `/api/fmea/documents/{id}` | ADMIN | Hapus dokumen beserta item dan riwayat tindakan |
| POST | `/api/fmea/documents/{id}/items` | Login | Tambah item |
| PUT | `/api/fmea/items/{itemId}` | Login (item Validated: ADMIN) | Ubah item |
| DELETE | `/api/fmea/items/{itemId}` | Login (item Validated: ADMIN) | Hapus item |
| POST | `/api/fmea/items/{itemId}/validate` | ADMIN | Validasi item |
| GET | `/api/fmea/items/{itemId}/actions` | Login | Riwayat tindakan |
| POST | `/api/fmea/items/{itemId}/actions` | Login | Tambah tindakan |
| PUT | `/api/fmea/actions/{actionId}` | Login | Perbarui tindakan (Done tidak bisa diubah) |
| GET | `/api/fmea/recommendations?q=&partNumber=&proses=&defect=&page=&size=` | Login | Cari library rekomendasi |
| GET | `/api/fmea/recommendations/options` | Login | Pilihan filter part/proses/defect |
| GET | `/api/fmea/recommendations/suggest?partId=&proses=&defectTypeId=` | Login | Auto-isi (PART / PROSES_DEFECT / NONE) |
| POST | `/api/fmea/recommendations` | Login | Tambah rekomendasi |
| PUT | `/api/fmea/recommendations/{id}` | Login | Ubah rekomendasi |
| DELETE | `/api/fmea/recommendations/{id}` | ADMIN | Hapus rekomendasi |
| GET | `/api/risk-analysis?startDate=&endDate=&partId=` | Login | Pareto + FMEA + aturan prioritas (default periode: 1 Januari tahun berjalan sampai hari ini) |
| PATCH | `/api/risk-analysis/items/{itemId}/poka-yoke` | Login | Simpan Poka-Yoke |

Error validasi endpoint FMEA berbentuk `{"message": "...", "errors": {"field": "pesan"}}`.

## 3. Database

Tabel baru: `fmea_rating_criteria`, `repair_recommendations`, `fmea_documents`, `fmea_items`, `fmea_actions`. Tabel lama tidak diubah. Relasi ke tabel lama: `fmea_documents.part_id` dan `repair_recommendations.part_id` → `parts`, `fmea_items.defect_type_id` dan `repair_recommendations.defect_type_id` → `defect_types`.

Catatan data:

- Library rekomendasi: 616 dari 709 baris tersambung ke `parts` lewat part number yang sama persis (spasi diabaikan). Part number yang tidak ada di master part: `501224-GN5-9000-H200`, `50531-KOJ-N000-26`, `50531-KOJ-N000-27`, `50128-K41A-N000-H1`, `50129-K41-N000-H1`, `52131-K56-N100-H`, dan 4 part bertanda `-`. Baris ini tetap tersimpan dan tetap dipakai lewat pencocokan proses + defect.
- Jenis defect "Kurang Dalam/Terlalu Dalam" (4 baris library) belum ada di master Jenis Defect, sehingga belum tersambung. Bila ditambahkan ke master, baris library bisa disambungkan lewat edit di tab Rekomendasi Perbaikan.
- Dua dokumen contoh (STAY COVER INNER 13 item, STAY RR FENDER B 14 item) disalin apa adanya dari PDF, memakai part number di web. Item contoh belum dihubungkan ke jenis defect; hubungkan lewat Edit Item agar muncul di Risk Analysis.

### Langkah di Supabase

Lakukan di SQL Editor Supabase, **sebelum** backend versi FMEA dideploy. Bila backend dideploy lebih dulu, `ddl-auto=update` membuat tabel tanpa RLS.

1. Backup database (Database → Backups, atau `pg_dump`).
2. Jalankan seluruh isi `sql/fmea_schema.sql`. Skrip memakai satu transaksi; bila ada error, tidak ada tabel yang terbuat.
3. Jalankan seluruh isi `sql/fmea_seed.sql`. Aman dijalankan ulang: kriteria memakai `ON CONFLICT DO NOTHING`, library dan dokumen contoh hanya diisi bila belum ada.
4. Cek hasil:
   ```sql
   select (select count(*) from fmea_rating_criteria) as kriteria,      -- 30
          (select count(*) from repair_recommendations) as library,     -- 709
          (select count(*) from fmea_documents) as dokumen,             -- 2
          (select count(*) from fmea_items) as item;                    -- 27
   ```
5. Lanjut deploy backend lalu frontend (bagian 5).

## 4. Menjalankan lokal

Prasyarat: Java 17 atau lebih baru (target kompilasi Java 17), Node.js, PostgreSQL. **Jangan arahkan backend lokal ke database Supabase produksi**, karena `ddl-auto=update` mengubah skema saat aplikasi start.

Backend (`qc-backend-java`), buat `.env` di root repo (tidak di-commit):

```
DB_URL=jdbc:postgresql://localhost:5432/<nama_db_lokal>
DB_USER=<user>
DB_PASSWORD=<password>
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

Database lokal: buat skema tabel lama dulu (salinan struktur dari Supabase), lalu `sql/fmea_schema.sql` dan `sql/fmea_seed.sql`. Jalankan `./mvnw spring-boot:run` (port 8080).

Frontend (`qc-frontend`), buat `.env.local` (tidak di-commit). Variabel ini wajib saat lokal, karena tanpa itu frontend memanggil backend produksi:

```
VITE_API_BASE_URL=http://localhost:8080/api
```

Jalankan `npm install` lalu `npm run dev` (port 5173).

### Pengujian otomatis backend

`./mvnw test` memakai profil `test` dengan database terpisah (skema dibuat ulang setiap kali). Siapkan database kosong, lalu set `DB_TEST_URL` (default `jdbc:postgresql://localhost:5433/monida_test`); user dan password diambil dari `DB_USER` / `DB_PASSWORD`. Hasil terakhir: 50 test, 0 gagal. Test bawaan `contextLoads` memakai `DB_URL`, jadi pastikan `.env` mengarah ke database lokal.

## 5. Deploy ulang (langkah tertulis, belum dijalankan)

Urutan: Supabase (bagian 3) → backend Render → frontend Vercel.

**Backend (Render, Docker):**

1. Merge branch `feature/fmea` ke branch yang dipakai service Render (cek di dashboard Render: service → Settings → Build & Deploy).
2. Render membangun image dari `Dockerfile` (`mvn clean package -DskipTests`). Environment variable tidak ada yang baru (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `CORS_ALLOWED_ORIGINS` tetap).
3. Bila auto-deploy mati, klik Manual Deploy → Deploy latest commit.
4. Cek log sampai muncul `Started QcDefectMonitoringSystemApplication`, lalu cek `GET /api/fmea/criteria` dengan token login (harus 30 baris).

**Frontend (Vercel):**

1. Merge branch `feature/fmea` di repo `qc-frontend` ke branch production Vercel.
2. Pastikan environment variable `VITE_API_BASE_URL` di Vercel mengarah ke URL backend Render (`https://<backend>/api`).
3. Setelah deploy selesai, login, buka Master FMEA, Risk Analysis, dan Master Data → Rekomendasi Perbaikan.

**Rollback:** Redeploy commit sebelumnya di Render dan Vercel. Tabel FMEA tidak mengganggu fitur lama, jadi boleh dibiarkan; bila harus dihapus, backup dulu lalu `DROP TABLE fmea_actions, fmea_items, fmea_documents, repair_recommendations, fmea_rating_criteria;`.

## 6. Saran untuk pemilik repo (di luar lingkup fitur FMEA)

Temuan saat menelaah kode lama. Tidak diubah di branch ini.

Keamanan:

1. Secret JWT ditulis langsung di `security/JwtUtil.java`. Pindahkan ke environment variable dan ganti nilainya, karena nilai lama sudah tersimpan di riwayat git.
2. Endpoint tulis master data lama tidak dibatasi ADMIN di server: `POST` dan `DELETE` pada `/api/parts`, `/api/defects`, `/api/machines`. Menu Master Data hanya disembunyikan di UI, sehingga OPERATOR tetap bisa memanggil endpoint tersebut langsung. Tambahkan `hasRole("ADMIN")` di `WebSecurityConfig`.
3. `qc-frontend/src/api/axiosConfig.js` jatuh ke URL backend produksi bila `VITE_API_BASE_URL` kosong. Pengembangan lokal tanpa `.env.local` akan menulis data ke produksi.
4. Register dengan password lebih dari 72 byte menghasilkan error 500 (batas BCrypt). Tambahkan validasi panjang password.
5. `npm audit --omit=dev` di frontend: 10 kerentanan (9 high, 1 moderate) pada `axios`, `react-router-dom`, `vite`, `postcss`, `xlsx`, dan beberapa dependensi turunan. Semua bisa diperbarui kecuali `xlsx` (versi npm tidak lagi mendapat perbaikan; pertimbangkan paket SheetJS dari CDN resmi atau alternatif lain).

Lainnya:

6. `npm run lint` frontend: 17 error di kode lama (variabel tidak dipakai, setState di dalam effect, akses variabel sebelum deklarasi) pada Dashboard, MasterData, InputDefect, InputComplaint, InputProduction, Reports, ItemParetoChart, ThemeContext, dan ngDataService. Kode FMEA baru tidak menambah error lint.
7. `package-lock.json` frontend tidak sinkron dengan `package.json` sehingga `npm ci` gagal. Jalankan `npm install` sekali lalu commit lock file.
8. Modal konfirmasi hapus lama di Master Data tertutup navbar (konten Layout memakai stacking context `z-10`). Modal fitur FMEA sudah dirender lewat portal sehingga tidak terdampak.
