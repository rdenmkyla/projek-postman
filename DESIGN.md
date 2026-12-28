# DESIGN: KasirKu API

## Arah & Kesan
API-first utilitarian: Postman adalah "layar" utama. Urutan request mengikuti alur kasir di warung, dan respons penjualan berbentuk struk digital yang ringkas, mudah dibaca manusia, dan mudah diuji otomatis. Tidak ada UI web di MVP.

## Referensi
1. [Postman Blog — Document your API like a pro: Postman Collection best practices](https://blog.postman.com/document-your-api-like-a-pro-postman-collection-best-practices) — ambil: folder per alur, contoh respons sukses dan error, auth diwariskan di level koleksi; buang: materi dokumentasi publik/marketing.
2. [GitHub — ilramdhan/pos-api](https://github.com/ilramdhan/pos-api) — ambil: pemisahan resource produk vs transaksi dan pola endpoint list/detail/create; buang: Go, role kompleks, Docker, fitur di luar cakupan.
3. [Plansmith — POS database design](https://plansmith.io/blog/pos-database-design) — ambil: pemisahan `sales` dan `sale_items` serta snapshot harga saat transaksi; buang: refund, shift, pajak, multi-payment.
4. Referensi tugas (lokal): `Tutorial Hello World Spring Boot di VS Code`, `Latihan_CRUD_Dilindungi_JWT`, `Implement of Spring Boot` — ambil: struktur controller–service–repository, `JwtAuthFilter` + `SecurityConfig` stateless, pola laporan relasional; buang: CRUD employee, Movie Tracker, `permitAll`.

## Arah yang Dipertimbangkan
- **A. Kontrak API ala struk + koleksi Postman tertata (dipilih)** — trade-off: tidak ada tampilan visual, tetapi paling cepat dan paling sesuai dengan tujuan "cukup Postman".
- **B. Swagger UI sebagai "web"** — trade-off: menambah dependency dan halaman yang tidak diminta.
- **C. Web kasir minimal (React/Thymeleaf)** — trade-off: lingkup dan waktu berlipat; ditunda sampai diminta.

## Signature
**Struk digital**: setiap respons penjualan selalu berbentuk `receiptNumber`, `createdAt`, `cashier`, `items[]`, `total`, `paidAmount`, `change`. Di Postman, folder `01 Auth` → `04 Laporan` tersusun seperti urutan kerja kasir, dan Login otomatis mengisi `{{token}}`.

## Tipografi, Warna, Spacing, Radius, Shadow, Ikon, Breakpoint
Tidak berlaku karena MVP tidak punya halaman web. Jika web opsional diminta nanti, bagian ini wajib diisi dan disetujui dulu sebelum coding.

## Kontrak API
- Base URL: `http://localhost:8080/api`; JSON UTF-8; field `camelCase`.
- Auth: `Authorization: Bearer {{token}}` di level koleksi; Login memakai No Auth. Token berlaku 1 jam.
- Uang: JSON number 2 desimal (`29000.00`); stok & qty: integer.
- Waktu: ISO-8601 waktu lokal Asia/Jakarta, contoh `2026-12-28T14:05:00`; parameter tanggal `YYYY-MM-DD`.
- Sukses: `POST` login → `200`; `POST` buat resource → `201`; `GET`/`PUT` → `200`; `DELETE` → `204` tanpa body.
- Urutan: daftar produk berdasarkan `code` menaik; riwayat penjualan terbaru dulu (`createdAt` turun, lalu `id` turun).

| Method | Path | Auth | Fungsi |
| --- | --- | --- | --- |
| POST | `/auth/login` | Tidak | `{username, password}` → `{token}` |
| GET | `/auth/me` | Ya | `{username, role}` |
| GET | `/products?search=` | Ya | Daftar produk; cari di `code` atau `name` (case-insensitive) |
| GET | `/products/{code}` | Ya | Detail produk |
| POST | `/products` | Ya | Tambah produk |
| PUT | `/products/{code}` | Ya | Ubah `name`, `category`, `price`, `stock` (kode tetap) |
| DELETE | `/products/{code}` | Ya | Hapus produk yang belum pernah terjual |
| POST | `/sales` | Ya | Buat transaksi tunai |
| GET | `/sales?from=&to=` | Ya | Riwayat; `from` & `to` harus diisi berdua atau tidak sama sekali |
| GET | `/sales/{receiptNumber}` | Ya | Detail struk |
| GET | `/sales/summary?date=` | Ya | Ringkasan harian; default hari ini |

## Bentuk Request & Respons

**Produk** — request `POST`/`PUT`:
```json
{ "code": "P004", "name": "Es Teh Manis", "category": "Minuman", "price": 6000.00, "stock": 25 }
```
(`code` hanya dikirim saat `POST`.) Respons produk: `{code, name, category, price, stock}`.

**Buat transaksi** — `POST /sales`:
```json
{ "items": [ { "productCode": "P001", "qty": 2 }, { "productCode": "P003", "qty": 1 } ], "paidAmount": 50000.00 }
```
**Struk digital** — `201 Created`:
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
**Ringkasan harian** — `GET /sales/summary?date=2026-12-28`:
```json
{ "date": "2026-12-28", "totalTransactions": 1, "totalItemsSold": 3, "totalRevenue": 29000.00 }
```
`totalTransactions` = jumlah transaksi, `totalItemsSold` = Σ `qty`, `totalRevenue` = Σ `total`. Tanpa transaksi: semua angka `0`.

## Error & Status
Semua error memakai bentuk yang sama:
```json
{ "status": 409, "error": "Conflict", "message": "Stok tidak cukup untuk P001 (tersedia 2, diminta 5)", "path": "/api/sales" }
```
- `400 Bad Request` — validasi gagal, JSON rusak, qty < 1, daftar item kosong, kode duplikat dalam satu transaksi, `paidAmount` kosong, `paidAmount < total`, hanya salah satu `from`/`to`, `from > to`, format tanggal salah.
- `401 Unauthorized` — kredensial salah, token tidak ada, rusak, atau kedaluwarsa. Pesan: `Username atau password salah`, `Belum login atau token tidak ada`, `Token tidak valid atau kedaluwarsa`.
- `404 Not Found` — produk atau struk tidak ada. Contoh: `Produk tidak ditemukan: P999`, `Transaksi tidak ditemukan: TRX-20261228-999999`.
- `405 Method Not Allowed` — method tidak didukung untuk path tersebut, misalnya `DELETE` atau `PUT` pada `/api/sales/{receiptNumber}`. Pesan: `Method DELETE tidak didukung untuk /api/sales/{receiptNumber}`.
- `409 Conflict` — kode produk sudah dipakai, produk sudah dipakai transaksi, stok kurang.
- `500 Internal Server Error` — kesalahan tak terduga; pesan generik, detail hanya di log server.

## Aturan Transaksi
1. Urutkan item berdasarkan `productCode`, kunci baris produk (`PESSIMISTIC_WRITE`), lalu validasi keberadaan produk, duplikat, qty, dan stok.
2. Harga diambil dari database; `subtotal = unitPrice × qty`; `total = Σ subtotal`; `change = paidAmount − total`; `paidAmount` wajib `>= total`.
3. Kurangi stok, simpan `Sale`, lalu `SaleItem` dengan snapshot `productCode`, `productName`, `unitPrice`.
4. `receiptNumber = TRX-YYYYMMDD-` + `id` penjualan 6 digit; dibuat di dalam transaksi yang sama.
5. Semua langkah dalam satu `@Transactional`; error apa pun membatalkan seluruh perubahan.
6. `GET /sales` dan `/sales/summary` memakai rentang waktu `[awal hari, hari berikutnya)` zona `Asia/Jakarta`; `from`/`to` inklusif.

## Koleksi Postman
- Satu file: `postman/KasirKu.postman_collection.json`; variabel koleksi: `baseUrl` (default `http://localhost:8080`), `token`, `productCode`, `receiptNumber`.
- Folder & urutan request: `01 Auth` (Login, Me), `02 Produk` (Tambah, Detail, Ubah, List/Cari, Hapus), `03 Transaksi` (Buat, Detail, Riwayat), `04 Laporan` (Ringkasan Harian), `05 Uji Gagal` (Tanpa Token, Password Salah, Bayar Kurang, Stok Kurang, Kode Duplikat).
- Script Post-response Login menyimpan `pm.response.json().token` ke `token`; request Tambah Produk & Buat Transaksi menyimpan kode/nomor struk untuk dipakai request berikutnya (produk uji memakai kode dinamis agar koleksi bisa dijalankan ulang). Setiap request punya tes status + field penting.
- Contoh data memakai produk nyata warung (Kopi Susu, Roti Coklat, Teh Botol) dan pesan error berbahasa Indonesia yang spesifik; tidak ada teks placeholder.

## Larangan
- Jangan menambah endpoint, field, atau status code di luar dokumen ini tanpa memperbarui PRD/DESIGN.
- Jangan mengembalikan entity JPA langsung; selalu DTO. Jangan membocorkan `password_hash`.
- Jangan menambah UI, ikon, warna, atau animasi apa pun di MVP.
- Jangan memakai pesan error generik seperti "Terjadi kesalahan" untuk error yang bisa dijelaskan (validasi, stok, duplikat).
