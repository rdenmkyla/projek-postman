# PRD: KasirKu API

## Ringkasan
REST API kasir sederhana untuk mengelola produk dan mencatat penjualan tunai, dipakai lewat Postman. Tidak ada web di MVP.

## Pengguna & Masalah
- Pengguna: satu admin toko (pemilik/kasir) yang mengoperasikan API lewat Postman.
- Masalah: pencatatan manual membuat stok tidak sinkron dan total/kembalian rawan salah hitung.
- Sukses: dari Postman, admin bisa login, mengelola produk, mencatat transaksi multi-item, melihat stok berkurang otomatis, total & kembalian benar, dan melihat ringkasan penjualan harian. Semua endpoint selain login menolak permintaan tanpa token dengan `401`.

## Fitur Wajib
- [x] **F1 — Login JWT (satu admin)** — `POST /api/auth/login` dengan kredensial seed benar mengembalikan `200` + token; kredensial salah `401`; `GET /api/auth/me` dengan token mengembalikan `{username, role}`; semua endpoint `/api/products/**` dan `/api/sales/**` tanpa token atau dengan token rusak/kedaluwarsa mengembalikan `401` JSON.
- [x] **F2 — Kelola produk & stok** — CRUD produk berdasarkan `code`: `GET /api/products?search=`, `GET /api/products/{code}`, `POST /api/products`, `PUT /api/products/{code}`, `DELETE /api/products/{code}`. Kriteria: kode unik (duplikat `409`), `price > 0`, `stock >= 0`, `name` dan `category` wajib; kode dinormalisasi ke huruf besar; produk tidak ada `404`; hapus produk yang sudah pernah terjual `409`; hapus produk yang belum terjual `204`; saat aplikasi pertama jalan tersedia admin seed dan 3 produk contoh.
- [x] **F3 — Transaksi tunai, riwayat, laporan harian** — `POST /api/sales` menerima 1+ item `{productCode, qty}` dan `paidAmount`. Kriteria: server memakai harga dari database dan menghitung `subtotal`, `total`, `change`; `paidAmount < total` → `400`; stok kurang → `409` dan seluruh transaksi dibatalkan (tidak ada stok yang berkurang sebagian); produk tidak ada → `404`; kode produk duplikat dalam satu transaksi → `400`; stok berkurang sesuai qty; transaksi tersimpan dengan `receiptNumber` unik; `GET /api/sales?from=&to=`, `GET /api/sales/{receiptNumber}`, dan `GET /api/sales/summary?date=YYYY-MM-DD` (default hari ini) menampilkan data yang benar; transaksi tidak bisa diubah/dihapus.

## Bukan Cakupan
- Web/dashboard, registrasi, multi-user, atau role selain admin.
- Tabel kategori terpisah, varian produk, satuan, gambar produk, barcode scanner.
- Diskon, pajak, pembulatan, pembayaran non-tunai/QRIS/payment gateway.
- Refund/void, edit/hapus transaksi, shift kasir, multi-cabang, cetak struk, export laporan.
- Pagination, deployment cloud, Docker.

## Data & Halaman
- `users`: `id`, `username` (unik), `password_hash`, `role` (seed: `admin` / `123`, role `ADMIN`, password bcrypt).
- `products`: `id`, `code` (unik), `name`, `category`, `price` (`DECIMAL(15,2)`), `stock` (integer).
- `sales`: `id`, `receipt_number` (unik, format `TRX-YYYYMMDD-000001`), `cashier_username`, `total`, `paid_amount`, `change_amount`, `created_at` (waktu lokal Asia/Jakarta).
- `sale_items`: `id`, `sale_id`, `product_id`, `product_code`, `product_name`, `unit_price`, `qty`, `subtotal` (snapshot harga & nama saat transaksi).
- Seed produk: `P001` Kopi Susu (Minuman, 12000, stok 50), `P002` Roti Coklat (Makanan, 8000, stok 30), `P003` Teh Botol (Minuman, 5000, stok 40).
- Tidak ada halaman web. Antarmuka utama: koleksi Postman `postman/KasirKu.postman_collection.json` dengan folder `01 Auth`, `02 Produk`, `03 Transaksi`, `04 Laporan`, `05 Uji Gagal`.

## Stack & Perintah
- Stack: Spring Boot 3.5.16, Java target 21 (dikompilasi dengan JDK 25 yang terpasang), Maven Wrapper, Spring Web, Spring Data JPA, Spring Security, MySQL 8 lokal, JJWT 0.12.5, Bean Validation, H2 (khusus tes otomatis), Postman.
- Metadata proyek: group `com.rmn`, artifact `kasirku-api`, package `com.rmn.kasir`, port `8080`.
- Database: `dbkasir` dibuat otomatis lewat JDBC (`createDatabaseIfNotExist=true`), tabel lewat Hibernate `ddl-auto=update`, seed lewat initializer yang idempoten. Kredensial DB & `JWT_SECRET` dibaca dari `.env`.
- Dev: `.\mvnw.cmd spring-boot:run`
- Test: `.\mvnw.cmd test`
- Build: `.\mvnw.cmd clean package` → `target/kasirku-api-0.0.1-SNAPSHOT.jar`
- Lint: tidak ada linter terpisah; kompilasi dan seluruh tes wajib lolos.
- Postman: impor satu file koleksi, atur `baseUrl` (default `http://localhost:8080`), jalankan folder berurutan. Script Login otomatis menyimpan `{{token}}`.

## Struktur Proyek
- `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` → proyek Maven.
- `src/main/java/com/rmn/kasir/` → `KasirApplication.java`; `config/` (security, JWT, seeder); `controller/`; `dto/`; `model/`; `repository/`; `service/`; `exception/`.
- `src/main/resources/application.properties` → konfigurasi aplikasi.
- `src/test/java/com/rmn/kasir/` → tes integrasi MockMvc; `src/test/resources/application-test.properties` → H2 mode MySQL.
- `postman/` → koleksi Postman siap impor.
- `README.md`, `.env.example`, `.gitignore` → panduan jalan, contoh konfigurasi, dan pengecualian Git.

## Gaya Kode
```java
@PostMapping
public ResponseEntity<SaleResponse> create(@Valid @RequestBody CreateSaleRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
            .body(saleService.create(request, currentUsername()));
}
```
- Java 21, constructor injection, tanpa Lombok. DTO memakai `record`; entity memakai class JPA.
- Penamaan: class `PascalCase`; method/field `camelCase`; tabel & kolom `snake_case`; endpoint resource plural `kebab-case`.
- Bahasa: kode, nama field JSON, dan path berbahasa Inggris; pesan error dan dokumentasi berbahasa Indonesia.
- Uang memakai `BigDecimal`; waktu memakai `LocalDateTime` zona `Asia/Jakarta`; format tanggal `YYYY-MM-DD`, waktu ISO-8601 tanpa offset.

## Strategi Tes
- Framework: JUnit 5 + Spring Boot Test + MockMvc + H2 mode MySQL.
- Tes otomatis minimum: login benar/salah, akses tanpa token `401`, CRUD produk + validasi + duplikat `409`, hapus produk terjual `409`, transaksi sukses (total, kembalian, stok turun, struk tersimpan), bayar kurang `400`, stok kurang `409` + rollback, produk tidak ada `404`, filter tanggal & ringkasan harian.
- Tes manual alur utama (Postman + MySQL lokal): Login → Me → Lihat produk → Tambah produk → Buat transaksi → Detail transaksi → Ringkasan harian → Ubah produk → Hapus produk → kasus gagal (`401`, `400`, `409`).

## Batasan
- Selalu: validasi request, hitung uang di server, satu transaksi database untuk potong stok + simpan penjualan, error JSON konsisten, tes lulus sebelum commit, rahasia hanya di `.env`.
- Tanya dulu: perubahan path, field, status code, aturan bisnis, atau fitur baru di luar PRD.
- Jangan pernah: menerima harga/total dari client, menyimpan password plaintext, commit `.env` atau secret, menambah web/payment gateway tanpa persetujuan.

## Asumsi
- Semua pilihan diambil dari instruksi "paling simpel yang penting Postman jalan": satu admin, tunai saja, kategori berupa teks, laporan harian + rentang tanggal, web tidak dibuat, Postman koleksi disertakan.
- MySQL lokal sudah tersedia (service MySQL terdeteksi berjalan) dan kredensialnya dimasukkan ke `.env` saat implementasi.
- Seed memakai `admin` / `123` agar sama dengan referensi; hanya untuk latihan lokal.
- JDK 25 kompatibel dengan Spring Boot 3.5.x untuk target Java 21. Jika tidak, JDK 21 akan dipasang.

## Pertanyaan Terbuka
- Tidak ada. Semua asumsi di atas boleh dikoreksi sebelum coding dimulai.
