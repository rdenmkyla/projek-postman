# KasirKu API

REST API kasir sederhana untuk tugas kuliah. Semua fitur dipakai lewat **Postman**: login admin, kelola produk dan stok, catat transaksi tunai, lihat riwayat, dan ringkasan penjualan harian. Tidak ada halaman web.

## Fitur

- Login admin dengan JWT (token berlaku 1 jam), semua endpoint selain login wajib memakai token.
- CRUD produk berdasarkan kode, pencarian kode/nama, validasi, dan stok tidak boleh minus.
- Transaksi tunai multi-item: total dan kembalian dihitung server, stok berkurang otomatis, nomor struk unik `TRX-YYYYMMDD-000001`.
- Riwayat transaksi (bisa filter tanggal), detail struk, dan ringkasan harian.
- Format error JSON sama untuk semua endpoint.

## Teknologi

- Java 21 (dikompilasi dengan JDK 25), Spring Boot 3.5.16
- Spring Web, Spring Data JPA, Spring Security, Bean Validation
- MySQL/MariaDB, JJWT 0.12.5
- Maven Wrapper (`mvnw.cmd`), H2 untuk tes otomatis
- Koleksi Postman di `postman/KasirKu.postman_collection.json`

## Cara menjalankan

Prasyarat: JDK 21+ dan MySQL/MariaDB yang sedang jalan.

1. Nyalakan MySQL. Di komputer ini dipakai MariaDB XAMPP di port **3307** (XAMPP Control Panel -> Start MySQL). Jangan nyalakan MySQL Laragon karena port 3306 dipakai MySQL80.
2. Jalankan aplikasi dari root proyek:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

3. Tunggu sampai muncul `Tomcat started on port 8080` dan `Started KasirApplication`.

Saat pertama kali jalan, aplikasi otomatis membuat database `dbkasir`, tabel, akun `admin` / `123`, dan produk contoh:

| Kode | Nama | Kategori | Harga | Stok |
| --- | --- | --- | --- | --- |
| P001 | Kopi Susu | Minuman | 12000 | 50 |
| P002 | Roti Coklat | Makanan | 8000 | 30 |
| P003 | Teh Botol | Minuman | 5000 | 40 |

Konfigurasi lokal ada di `.env` (tidak ikut Git). Contohnya ada di `.env.example`.

| Variabel | Keterangan |
| --- | --- |
| `DB_URL` | JDBC URL database. Port disesuaikan dengan MySQL yang dipakai (XAMPP = 3307). |
| `DB_USERNAME` / `DB_PASSWORD` | Kredensial MySQL. XAMPP default: `root` tanpa password. |
| `JWT_SECRET` | Base64 minimal 32 byte untuk menandatangani token. |
| `JWT_EXPIRATION_MS` | Masa berlaku token dalam milidetik (default 3600000 = 1 jam). |

Reset data ke kondisi bersih: hentikan aplikasi, hapus database, lalu jalankan lagi.

```powershell
& 'C:\xampp\mysql\bin\mysql.exe' -h 127.0.0.1 -P 3307 -u root -e "DROP DATABASE IF EXISTS dbkasir;"
```

## Cara pakai di Postman

1. Buka Postman -> **Import** -> pilih `postman/KasirKu.postman_collection.json`.
2. Buka koleksi **KasirKu API** -> tab **Variables**, pastikan `baseUrl` = `http://localhost:8080`.
3. Jalankan request dari folder paling atas:
   - `01 Auth`: **Login** (token otomatis disimpan ke `{{token}}`), lalu **Me**.
   - `02 Produk`: Tambah Produk Uji, Detail, Ubah, Cari, Daftar, Hapus Produk Uji.
   - `03 Transaksi`: Buat Transaksi, Detail Transaksi, Riwayat Transaksi.
   - `04 Laporan`: Ringkasan Harian.
   - `05 Uji Gagal`: Tanpa Token, Password Salah, Bayar Kurang, Stok Kurang, Kode Duplikat.
4. Atau klik kanan koleksi -> **Run collection** untuk menjalankan semuanya (17 request, 34 assertion).

Catatan:
- Login dulu sebelum request lain, karena request lain memakai header `Authorization: Bearer {{token}}`.
- Setiap kali `Buat Transaksi` dijalankan, stok P001 berkurang 2 dan P003 berkurang 1. Reset database kalau stok habis.
- Untuk request manual di luar koleksi, isi URL lengkap dan header Authorization dengan token hasil login.

Contoh body `POST /api/sales`:

```json
{
  "items": [
    { "productCode": "P001", "qty": 2 },
    { "productCode": "P003", "qty": 1 }
  ],
  "paidAmount": 50000
}
```

Total 24000 + 5000 = 29000, kembalian 21000.

## Endpoint

Base URL: `http://localhost:8080/api`. Semua endpoint selain login butuh token.

| Method | Path | Fungsi | Sukses |
| --- | --- | --- | --- |
| POST | `/auth/login` | Login `{username, password}` | 200 |
| GET | `/auth/me` | Info user yang login | 200 |
| GET | `/products?search=` | Daftar/cari produk | 200 |
| GET | `/products/{code}` | Detail produk | 200 |
| POST | `/products` | Tambah produk | 201 |
| PUT | `/products/{code}` | Ubah `name`, `category`, `price`, `stock` | 200 |
| DELETE | `/products/{code}` | Hapus produk yang belum pernah terjual | 204 |
| POST | `/sales` | Buat transaksi tunai | 201 |
| GET | `/sales?from=&to=` | Riwayat (from dan to diisi berdua) | 200 |
| GET | `/sales/{receiptNumber}` | Detail struk | 200 |
| GET | `/sales/summary?date=` | Ringkasan harian | 200 |

Status error yang mungkin: `400` validasi/pembayaran kurang, `401` kredensial/token, `404` data tidak ada, `405` method tidak didukung (transaksi tidak bisa diubah/dihapus), `409` duplikat/stok kurang/produk sudah terjual, `500` error server.

Contoh respons error:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Stok tidak cukup untuk P001 (tersedia 2, diminta 5)",
  "path": "/api/sales"
}
```

## Struktur proyek dan cara mengubah

```
src/main/java/com/rmn/kasir/
  KasirApplication.java   titik masuk aplikasi
  config/                 keamanan JWT, seeder data awal, zona waktu
  controller/             daftar endpoint (Auth, Product, Sale)
  dto/                    bentuk request dan response JSON
  exception/              ApiException dan GlobalExceptionHandler
  model/                  entity tabel (AppUser, Product, Sale, SaleItem)
  repository/             query Spring Data JPA
  service/                logika bisnis (AuthService, ProductService, SaleService)
src/main/resources/application.properties
src/test/java/com/rmn/kasir/   tes integrasi MockMvc
postman/KasirKu.postman_collection.json
```

Kalau mau mengubah sesuatu, biasanya di sini:

| Mau ubah apa | File yang diedit |
| --- | --- |
| Tambah/ubah URL endpoint | `controller/*.java` |
| Ubah cara hitung total, kembalian, potong stok | `service/SaleService.java` |
| Ubah aturan produk, kode unik, hapus produk | `service/ProductService.java` |
| Ubah validasi field request (wajib, min, max) | `dto/*Request.java` |
| Ubah pesan error | `service/*.java` atau `exception/GlobalExceptionHandler.java` |
| Ubah kolom/nama tabel database | `model/*.java` (Hibernate otomatis update tabel) |
| Ubah akun admin atau produk awal | `config/DataSeeder.java` lalu reset database |
| Ubah port aplikasi atau konfigurasi DB/JWT | `.env` dan `src/main/resources/application.properties` |
| Ubah masa berlaku token | `JWT_EXPIRATION_MS` di `.env` |
| Ubah request di Postman | Edit di aplikasi Postman lalu Export, atau edit JSON koleksinya |

Setelah mengubah kode Java, hentikan aplikasi di terminal (Ctrl+C) lalu jalankan lagi `.\mvnw.cmd spring-boot:run`. Jangan mengedit folder `target/` karena isinya hasil build.

## Tes dan build

```powershell
.\mvnw.cmd test          # 27 tes integrasi (H2 in-memory)
.\mvnw.cmd clean package # build JAR ke target/kasirku-api-0.0.1-SNAPSHOT.jar
```

## Troubleshooting

| Masalah | Penyebab dan solusi |
| --- | --- |
| `BUILD FAILURE` dan `Unable to determine Dialect` | MySQL di port `.env` belum jalan. Nyalakan XAMPP MySQL dulu. |
| `Port 8080 was already in use` | Masih ada aplikasi KasirKu lain yang jalan. Tutup terminal lamanya. |
| Postman `Could not send request` | Aplikasi belum jalan di port 8080. |
| `401` di request selain Login | Belum login atau token kedaluwarsa. Jalankan Login lagi. |
| `400 Format JSON tidak valid` | Cek koma/kurung di body JSON dan pastikan Body -> raw -> JSON. |
| MySQL XAMPP gagal start di XAMPP Control Panel | Pastikan tidak ada proses mysqld manual yang masih memakai port 3307, lalu Start lagi. |

Catatan: akun `admin` / `123` hanya untuk latihan lokal.
