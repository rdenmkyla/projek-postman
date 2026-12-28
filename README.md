# KasirKu API

REST API kasir sederhana yang dipakai lewat **Postman**: login JWT, kelola produk & stok, catat transaksi tunai multi-item, lihat riwayat, dan ringkasan penjualan harian. Tidak ada web di MVP.

Dokumen lengkap ada di [PRD.md](PRD.md), [DESIGN.md](DESIGN.md), dan [AGENTS.md](AGENTS.md). Untuk panduan latihan langkah demi langkah dari nol, lihat [PANDUAN-LATIHAN.md](PANDUAN-LATIHAN.md).

## Fitur

- Login admin dengan JWT (Bearer token), semua endpoint selain login wajib token.
- CRUD produk berdasarkan `code`, pencarian kode/nama, validasi, dan stok tidak boleh minus.
- Transaksi tunai multi-item: server menghitung total & kembalian, memotong stok dalam satu transaksi database, dan menyimpan snapshot harga.
- Struk digital dengan nomor unik `TRX-YYYYMMDD-000001`, riwayat, filter tanggal, detail struk, dan ringkasan harian.
- Koleksi Postman siap impor (`postman/KasirKu.postman_collection.json`) berisi 17 request dengan tes otomatis dan rantai variabel (`token`, `productCode`, `receiptNumber`).

## Teknologi

- Spring Boot 3.5.16 (Java target 21, dikompilasi dengan JDK 25)
- Spring Web, Spring Data JPA, Spring Security, Bean Validation
- MySQL / MariaDB (driver MySQL Connector/J)
- JJWT 0.12.5
- H2 in-memory untuk tes otomatis
- Maven Wrapper (tidak perlu install Maven)

## Prasyarat

- JDK 21 atau lebih baru (proyek diuji dengan JDK 25)
- MySQL 8 atau MariaDB 10.4+ yang berjalan (XAMPP/Laragon juga bisa)
- Postman (opsional: Newman untuk menjalankan koleksi dari terminal)

## Menjalankan

```powershell
git clone https://github.com/rdenmkyla/projek-postman.git
cd projek-postman
Copy-Item .env.example .env
# edit .env sesuai MySQL lokalmu
.\mvnw.cmd spring-boot:run
```

Git Bash / macOS / Linux:

```bash
cp .env.example .env
# edit .env
./mvnw spring-boot:run
```

Aplikasi berjalan di `http://localhost:8080`. Saat pertama kali start, aplikasi otomatis:

1. Membuat database `dbkasir` (lewat `createDatabaseIfNotExist=true`).
2. Membuat tabel `users`, `products`, `sales`, `sale_items`.
3. Mengisi data seed: admin `admin` / `123`, serta produk `P001` Kopi Susu (12000, stok 50), `P002` Roti Coklat (8000, stok 30), `P003` Teh Botol (5000, stok 40).

> Jika MySQL-mu memakai port lain (misalnya XAMPP/MariaDB di `3307`), ganti angka port di `DB_URL` pada `.env`. Jika password root tidak kosong, isi `DB_PASSWORD`.

### Konfigurasi `.env`

| Variabel | Wajib | Keterangan |
| --- | --- | --- |
| `DB_URL` | Ya | JDBC URL, default di `.env.example`: `jdbc:mysql://localhost:3306/dbkasir?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=utf8` |
| `DB_USERNAME` | Ya | Default `root` |
| `DB_PASSWORD` | Tidak | Kosongkan jika root tanpa password |
| `JWT_SECRET` | Ya | Base64, minimal 32 byte |
| `JWT_EXPIRATION_MS` | Tidak | Default `3600000` (1 jam) |

Membuat `JWT_SECRET` baru di PowerShell:

```powershell
$b = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
[Convert]::ToBase64String($b)
```

`.env` sudah masuk `.gitignore`; jangan pernah di-commit.

## Menjalankan lewat Postman

1. Buka Postman â†’ **Import** â†’ pilih `postman/KasirKu.postman_collection.json`.
2. Pastikan variabel koleksi `baseUrl` = `http://localhost:8080` (bisa diubah di tab **Variables** koleksi).
3. Jalankan folder berurutan dengan **Collection Runner**, atau cukup klik **Send** mulai dari request paling atas:
   - `01 Auth` â†’ **Login**, lalu **Me**
   - `02 Produk` â†’ **Tambah Produk Uji**, **Detail Produk Uji**, **Ubah Produk Uji**, **Cari Produk**, **Daftar Produk**, **Hapus Produk Uji**
   - `03 Transaksi` â†’ **Buat Transaksi**, **Detail Transaksi**, **Riwayat Transaksi**
   - `04 Laporan` â†’ **Ringkasan Harian**
   - `05 Uji Gagal` â†’ **Tanpa Token**, **Password Salah**, **Bayar Kurang**, **Stok Kurang**, **Kode Duplikat**

**Login** otomatis menyimpan `token` ke variabel koleksi `{{token}}`, sehingga request lain langsung memakai Bearer token. Tidak perlu menyalin token manual.

### Menjalankan dari terminal (opsional)

```powershell
npx.cmd --yes newman run postman\KasirKu.postman_collection.json --color off
```

Di Git Bash / macOS / Linux: `npx --yes newman run postman/KasirKu.postman_collection.json --color off`.

Hasil yang diharapkan: **17 requests, 34 assertions, 0 failed**.

> Catatan: `03 Transaksi` memakai stok produk seed. Jika koleksi dijalankan berulang kali, stok `P001`/`P003` akan berkurang. Untuk mengulang dari kondisi bersih, hapus database `dbkasir` lalu restart aplikasi.

## Endpoint

Base URL: `http://localhost:8080/api`. Semua endpoint selain `POST /auth/login` membutuhkan header `Authorization: Bearer <token>`.

| Method | Path | Fungsi | Sukses |
| --- | --- | --- | --- |
| POST | `/auth/login` | Login `{username, password}` â†’ `{token}` | 200 |
| GET | `/auth/me` | Info pemilik token `{username, role}` | 200 |
| GET | `/products?search=` | Daftar produk / cari kode atau nama | 200 |
| GET | `/products/{code}` | Detail produk | 200 |
| POST | `/products` | Tambah produk | 201 |
| PUT | `/products/{code}` | Ubah `name`, `category`, `price`, `stock` | 200 |
| DELETE | `/products/{code}` | Hapus produk yang belum pernah terjual | 204 |
| POST | `/sales` | Buat transaksi tunai | 201 |
| GET | `/sales?from=&to=` | Riwayat transaksi (`from` & `to` diisi berdua atau tidak sama sekali) | 200 |
| GET | `/sales/{receiptNumber}` | Detail struk | 200 |
| GET | `/sales/summary?date=YYYY-MM-DD` | Ringkasan harian (default hari ini, Asia/Jakarta) | 200 |

### Contoh transaksi

`POST /api/sales`

```json
{
  "items": [
    { "productCode": "P001", "qty": 2 },
    { "productCode": "P003", "qty": 1 }
  ],
  "paidAmount": 50000
}
```

Respons `201 Created`:

```json
{
  "receiptNumber": "TRX-20261228-000001",
  "createdAt": "2026-12-28T14:05:00",
  "cashier": "admin",
  "items": [
    { "productCode": "P001", "productName": "Kopi Susu", "unitPrice": 12000.00, "qty": 2, "subtotal": 24000.00 },
    { "productCode": "P003", "productName": "Teh Botol", "unitPrice": 5000.00, "qty": 1, "subtotal": 5000.00 }
  ],
  "total": 29000.00,
  "paidAmount": 50000.00,
  "change": 21000.00
}
```

### Format error

Semua error memakai bentuk yang sama:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Stok tidak cukup untuk P001 (tersedia 2, diminta 5)",
  "path": "/api/sales"
}
```

Status yang mungkin: `400` validasi/uang kurang, `401` kredensial/token, `404` produk/transaksi tidak ada, `405` method tidak didukung (transaksi tidak bisa diubah/dihapus), `409` duplikat/stok kurang/produk sudah terjual, `500` kesalahan server.

## Tes & Build

```powershell
.\mvnw.cmd test                 # 27 tes integrasi (H2 in-memory)
.\mvnw.cmd clean package        # build JAR + jalankan tes
java -jar target\kasirku-api-0.0.1-SNAPSHOT.jar
```

Tes otomatis mencakup login & token (termasuk kedaluwarsa), `401` tanpa token, CRUD produk, validasi, duplikat `409`, hapus produk terjual `409`, transaksi sukses, uang pas, kembalian, stok berkurang, rollback saat stok kurang/produk tidak ada, bayar kurang, duplikat item, filter tanggal, ringkasan harian, dan transaksi yang tidak bisa diubah/dihapus.

## Struktur Proyek

```
.
â”œâ”€â”€ PRD.md, DESIGN.md, AGENTS.md
â”œâ”€â”€ postman/KasirKu.postman_collection.json
â”œâ”€â”€ src/main/java/com/rmn/kasir/
â”‚   â”œâ”€â”€ KasirApplication.java
â”‚   â”œâ”€â”€ config/        # security, JWT, seeder, clock
â”‚   â”œâ”€â”€ controller/    # Auth, Product, Sale
â”‚   â”œâ”€â”€ dto/           # request/response record + ApiError
â”‚   â”œâ”€â”€ exception/     # ApiException, GlobalExceptionHandler
â”‚   â”œâ”€â”€ model/         # AppUser, Product, Sale, SaleItem
â”‚   â”œâ”€â”€ repository/    # Spring Data JPA
â”‚   â””â”€â”€ service/       # AuthService, ProductService, SaleService, MyUserDetailsService
â”œâ”€â”€ src/main/resources/application.properties
â”œâ”€â”€ src/test/java/com/rmn/kasir/   # tes integrasi MockMvc
â””â”€â”€ src/test/resources/application-test.properties
```

## Troubleshooting

| Gejala | Penyebab & solusi |
| --- | --- |
| `Communications link failure` | MySQL/MariaDB tidak berjalan atau port salah. Cek `DB_URL` di `.env` (XAMPP umumnya `3307`). |
| `Access denied for user` | `DB_USERNAME`/`DB_PASSWORD` tidak cocok. |
| `Could not resolve placeholder 'JWT_SECRET'` | `.env` belum dibuat atau `JWT_SECRET` kosong. Salin dari `.env.example`. |
| `WeakKeyException` / `Illegal base64 character` | `JWT_SECRET` bukan Base64 atau kurang dari 32 byte. Buat ulang dengan perintah di atas. |
| `Port 8080 was already in use` | Hentikan aplikasi lain di port 8080, atau set `SERVER_PORT=8081` di `.env` lalu ubah `baseUrl` di Postman. |
| Warning `HHH000511 ... MySQLDialect` saat memakai XAMPP/MariaDB | Hanya peringatan dialek. Jika ingin log bersih, jalankan JAR dengan `java -Dspring.jpa.database-platform=org.hibernate.dialect.MariaDBDialect -jar target\kasirku-api-0.0.1-SNAPSHOT.jar`. |
| Postman `Could not send request` | Aplikasi belum berjalan di `http://localhost:8080` atau `baseUrl` koleksi salah. |

Untuk mereset data: hentikan aplikasi, hapus database `dbkasir` (mis. `DROP DATABASE dbkasir;`), lalu jalankan ulang aplikasi.

## Catatan

- Akun `admin` / `123` hanya untuk latihan lokal; ganti untuk pemakaian nyata.
- Web/dashboard tidak termasuk MVP. Backend sudah REST API sehingga web bisa ditambahkan nanti tanpa membongkar kontrak.
- Lihat [DESIGN.md](DESIGN.md) untuk kontrak lengkap dan [PRD.md](PRD.md) untuk daftar yang sengaja tidak dikerjakan (diskon, pajak, QRIS, refund, multi-user, dll.).
