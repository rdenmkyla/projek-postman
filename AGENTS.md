# AGENTS.md

Baca `PRD.md` dan `DESIGN.md` sebelum mengubah apa pun.

## Aturan Kerja
- Satu sesi = satu fitur/irisan. Jangan mengerjakan fitur lain sebelum yang sekarang lulus tes.
- Jangan menambah endpoint, field, status code, atau fitur di luar `PRD.md` tanpa persetujuan user. Perbarui PRD/DESIGN dulu bila scope berubah.
- Rahasia hanya di `.env` (tidak pernah di-commit). `.env.example` hanya berisi placeholder.
- Setelah fitur selesai: centang checkbox di `PRD.md`, jalankan tes otomatis + alur Postman, lalu commit.
- Bahasa: kode, path, dan field JSON berbahasa Inggris; pesan error dan dokumentasi berbahasa Indonesia.
- Tanpa UI di MVP. Checklist anti-slop diterapkan pada kontrak API & Postman: konsisten, tanpa endpoint/field sia-sia, contoh data nyata.

## Urutan Bangun
1. Fondasi proyek + `.env` + koneksi MySQL + F1 (login JWT, `/me`, aturan `401`).
2. Irisan tipis F3 end-to-end: `POST /api/sales` dengan produk seed, total, kembalian, potong stok, rollback.
3. F2 lengkap: CRUD produk, pencarian, validasi, `404`/`409`, hapus produk terjual ditolak.
4. F3 lengkap: riwayat, filter tanggal, detail struk, ringkasan harian, semua kasus gagal.
5. Koleksi Postman final + README; jalankan folder `01 Auth` → `05 Uji Gagal` berurutan di MySQL lokal.

## Perintah (PowerShell, root proyek)
- Dev: `.\mvnw.cmd spring-boot:run` → `http://localhost:8080`
- Test: `.\mvnw.cmd test`
- Build: `.\mvnw.cmd clean package` → `target\kasirku-api-0.0.1-SNAPSHOT.jar`
- Jalankan JAR: `java -jar target\kasirku-api-0.0.1-SNAPSHOT.jar`
- Lint: tidak ada linter terpisah; `.\mvnw.cmd test` wajib hijau.
- Git Bash: ganti `.\mvnw.cmd` dengan `./mvnw`.

## Tes Minimum Sebelum Commit
1. `.\mvnw.cmd test` hijau.
2. Folder Postman `01 Auth` → `05 Uji Gagal` lolos berurutan pada MySQL lokal.
3. `git status` tidak memuat `.env`, `target/`, atau secret lain.
