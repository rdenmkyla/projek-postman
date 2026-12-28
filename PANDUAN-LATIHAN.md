# Panduan Latihan KasirKu API dari Nol

Panduan langkah demi langkah untuk menjalankan aplikasi dari kondisi bersih lalu berlatih semua request lewat Postman.

Alur besar:

```text
MySQL XAMPP (port 3307) menyala
        ↓
Aplikasi Spring Boot (port 8080) jalan → dbkasir + seed dibuat otomatis
        ↓
Postman: Login (dapat token) → Me → Produk → Transaksi → Laporan → Uji Gagal
```

> Ini proyek **API-only**. Membuka `http://localhost:8080` di browser memang tidak menampilkan halaman web. Semua latihan dilakukan di Postman.

---

## 1. Mulai dari nol

### 1.1 Pastikan MySQL XAMPP (port 3307) menyala

```powershell
& 'C:\xampp\mysql\bin\mysql.exe' -h 127.0.0.1 -P 3307 -u root -e "SELECT VERSION();"
```

Kalau muncul versi MariaDB (mis. `10.4.32-MariaDB`), database sudah siap. Kalau muncul `Can't connect`, nyalakan dulu melalui **XAMPP Control Panel → Start MySQL**, atau:

```powershell
Start-Process 'C:\xampp\mysql\bin\mysqld.exe' -ArgumentList '--defaults-file=C:\xampp\mysql\bin\my.ini' -WindowStyle Hidden
```

> Jangan menyalakan MySQL **Laragon** (port 3306) — port itu dipakai service Windows `MySQL80` dan tidak dipakai proyek ini. `.env` proyek mengarah ke port **3307**.

### 1.2 (Opsional) Reset database ke kondisi bersih

Lakukan ini kalau stok/transaksi dari latihan sebelumnya sudah berantakan. **Stop dulu aplikasi** (`Ctrl+C` di terminal), lalu:

```powershell
& 'C:\xampp\mysql\bin\mysql.exe' -h 127.0.0.1 -P 3307 -u root -e "DROP DATABASE IF EXISTS dbkasir;"
```

Saat aplikasi dinyalakan lagi, database `dbkasir` otomatis dibuat ulang berisi:

- user `admin` / `123` (role `ADMIN`)
- `P001` Kopi Susu — Minuman — 12000 — stok 50
- `P002` Roti Coklat — Makanan — 8000 — stok 30
- `P003` Teh Botol — Minuman — 5000 — stok 40
- belum ada transaksi

### 1.3 Jalankan aplikasi

```powershell
cd "C:\Users\Raden\Documents\Tugas Kuliah\projek-postman"
.\mvnw.cmd spring-boot:run
```

Tunggu sampai muncul log:

```text
Tomcat started on port 8080 (http)
Started KasirApplication
```

Cek cepat: buka `http://localhost:8080/api/products` di browser. Kalau muncul JSON:

```json
{"status":401,"error":"Unauthorized","message":"Belum login atau token tidak ada","path":"/api/products"}
```

berarti aplikasi **hidup dan sehat** — memang harus `401` karena belum login.

> Biarkan terminal ini terbuka selama latihan.

---

## 2. Impor koleksi Postman

1. Buka Postman → tombol **Import** (kiri atas) → pilih file:
   `C:\Users\Raden\Documents\Tugas Kuliah\projek-postman\postman\KasirKu.postman_collection.json`
2. Klik koleksi **KasirKu API** → tab **Variables**. Pastikan:
   - `baseUrl` = `http://localhost:8080`
   - `token`, `productCode`, `receiptNumber` boleh kosong (diisi otomatis oleh script).
3. Tab **Authorization** di level koleksi sudah berisi **Bearer Token** `{{token}}`; request turunan mewarisi ini. Request **Login** dan **Uji Gagal → Tanpa Token** memakai pengaturan sendiri (No Auth).

Urutan folder yang benar:

```text
01 Auth → 02 Produk → 03 Transaksi → 04 Laporan → 05 Uji Gagal
```

---

## 3. Latihan A — Klik manual 17 request (disarankan untuk pertama kali)

Buka tiap request sesuai urutan di bawah, klik **Send**, lalu baca tab **Response** (status + body) dan tab **Test Results** (tanda hijau).

### Folder `01 Auth`

| # | Request | Aksi | Hasil yang diharapkan |
| --- | --- | --- | --- |
| 1 | **Login** | Send (`admin` / `123` sudah ada di body) | `200 OK`, body `{ "token": "..." }`. Cek tab Variables: `token` sekarang terisi. |
| 2 | **Me** | Send | `200 OK`, `{ "username": "admin", "role": "ADMIN" }` |

### Folder `02 Produk`

| # | Request | Hasil yang diharapkan |
| --- | --- | --- |
| 3 | **Tambah Produk Uji** | `201 Created`, kode dinamis `TST<timestamp>` (otomatis disimpan ke `{{productCode}}`), name `Produk Uji Postman`, price `15000`, stock `10`. |
| 4 | **Detail Produk Uji** | `200 OK`, produk dengan kode `{{productCode}}` tadi. |
| 5 | **Ubah Produk Uji** | `200 OK`, name `Produk Uji Diubah`, price `17500`, stock `12`. |
| 6 | **Cari Produk** | `200 OK`, array berisi `P001` (Kopi Susu). |
| 7 | **Daftar Produk** | `200 OK`, minimal 3 produk seed (`P001`, `P002`, `P003`) + produk uji. |
| 8 | **Hapus Produk Uji** | `204 No Content`, body kosong. Produk uji hilang dari daftar. |

### Folder `03 Transaksi`

| # | Request | Hasil yang diharapkan |
| --- | --- | --- |
| 9 | **Buat Transaksi** | `201 Created`. Body: `P001` qty 2 subtotal `24000`, `P003` qty 1 subtotal `5000`, total `29000`, `paidAmount 50000`, `change 21000`, `receiptNumber` format `TRX-YYYYMMDD-000001` (disimpan ke `{{receiptNumber}}`). |
| 10 | **Detail Transaksi** | `200 OK`, struk sama persis dengan langkah 9. |
| 11 | **Riwayat Transaksi** | `200 OK`, array berisi transaksi barusan. |

Cek efek stok lewat `02 Produk → Daftar Produk`: `P001` sekarang **48** (dari 50) dan `P003` **39** (dari 40).

### Folder `04 Laporan`

| # | Request | Hasil yang diharapkan |
| --- | --- | --- |
| 12 | **Ringkasan Harian** | `200 OK`, `{ "date": "YYYY-MM-DD", "totalTransactions": 1, "totalItemsSold": 3, "totalRevenue": 29000.00 }` (angka mengikuti isi database hari itu). |

### Folder `05 Uji Gagal`

| # | Request | Hasil yang diharapkan |
| --- | --- | --- |
| 13 | **Tanpa Token** | `401`, pesan `Belum login atau token tidak ada`. |
| 14 | **Password Salah** | `401`, pesan `Username atau password salah`. |
| 15 | **Bayar Kurang** | `400`, pesan `Pembayaran kurang dari total: 12000.00`. |
| 16 | **Stok Kurang** | `409`, pesan `Stok tidak cukup untuk P003 (tersedia 39, diminta 9999)` (angka tersedia mengikuti stok saat itu). |
| 17 | **Kode Duplikat** | `409`, pesan `Kode produk sudah dipakai: P001`. |

Semua request memiliki tes otomatis — kalau semuanya benar, tab **Test Results** di tiap request menampilkan hijau dan tidak ada yang gagal.

---

## 4. Latihan B — Jalankan otomatis dengan Collection Runner

Setelah paham langkah manual:

1. Klik kanan koleksi **KasirKu API** → **Run collection**.
2. Pastikan semua 17 request tercentang dan urut folder `01` → `05`.
3. Klik **Run KasirKu API**.

Hasil yang diharapkan: **17 requests, 34 assertions, 0 failed**.

Alternatif dari terminal proyek (butuh Node.js):

```powershell
npx.cmd --yes newman run postman\KasirKu.postman_collection.json --color off
```

> Setiap kali folder `03 Transaksi` dijalankan, stok `P001` berkurang 2 dan `P003` berkurang 1. Kalau sudah beberapa kali dan stok habis, reset database (langkah 1.2) lalu jalankan ulang aplikasi.

---

## 5. Latihan C — Bikin request manual sendiri

Tujuan: supaya bisa mengubah data tanpa bergantung pada koleksi.

**Cara membuat request manual:**

1. Klik kanan koleksi **KasirKu API** → **Add request** (supaya variabel `{{baseUrl}}` dan `{{token}}` bisa dipakai).
2. Isi nama request, pilih **method**, isi URL.
3. Tab **Authorization** → type **Bearer Token** → Token `{{token}}`.
4. Tab **Body** → **raw** → dropdown kanan pilih **JSON** → tulis body JSON.
5. Klik **Send**.

> Kalau membuat request di tab baru di luar koleksi, `{{token}}` tidak dikenali. Salin token dari hasil Login lalu tempel langsung di field Bearer Token, dan tulis URL lengkap `http://localhost:8080/...`.

### Latihan 1 — Tambah produk baru

- Method: `POST`
- URL: `http://localhost:8080/api/products`
- Body:

```json
{
  "code": "P004",
  "name": "Es Jeruk",
  "category": "Minuman",
  "price": 7000,
  "stock": 20
}
```

Hasil: `201 Created`. Cek dengan `GET /api/products/P004` → harga `7000`, stok `20`.

### Latihan 2 — Ubah harga & stok produk

- Method: `PUT`
- URL: `http://localhost:8080/api/products/P004`
- Body (keempat field wajib diisi, karena `PUT` mengganti semuanya):

```json
{
  "name": "Es Jeruk",
  "category": "Minuman",
  "price": 8000,
  "stock": 5
}
```

Hasil: `200 OK`, harga `8000`, stok `5`. Kode `P004` tidak berubah.

### Latihan 3 — Transaksi multi-item

- Method: `POST`
- URL: `http://localhost:8080/api/sales`
- Body:

```json
{
  "items": [
    { "productCode": "P004", "qty": 2 },
    { "productCode": "P002", "qty": 1 }
  ],
  "paidAmount": 50000
}
```

Hasil: `201 Created` dengan perhitungan server:

| Item | Harga | Qty | Subtotal |
| --- | --- | --- | --- |
| P004 Es Jeruk | 8000 | 2 | 16000 |
| P002 Roti Coklat | 8000 | 1 | 8000 |
| **Total** | | | **24000** |
| Dibayar | | | 50000 |
| **Kembalian** | | | **26000** |

Cek stok: `P004` jadi `3`, `P002` jadi `29`.

### Latihan 4 — Kasus gagal (pahami pesan error-nya)

Gunakan `Authorization: Bearer {{token}}` seperti biasa.

| Skenario | Method & URL | Body | Hasil |
| --- | --- | --- | --- |
| Bayar kurang | `POST /api/sales` | `{"items":[{"productCode":"P004","qty":2},{"productCode":"P002","qty":1}],"paidAmount":10000}` | `400`, `Pembayaran kurang dari total: 24000.00` |
| Stok kurang | `POST /api/sales` | `{"items":[{"productCode":"P004","qty":99}],"paidAmount":999999}` | `409`, `Stok tidak cukup untuk P004 (tersedia 3, diminta 99)`. Cek stok tetap `3` (tidak berkurang sebagian). |
| Produk tidak ada | `POST /api/sales` | `{"items":[{"productCode":"P999","qty":1}],"paidAmount":50000}` | `404`, `Produk tidak ditemukan: P999` |
| Item duplikat | `POST /api/sales` | `{"items":[{"productCode":"P004","qty":1},{"productCode":"P004","qty":1}],"paidAmount":50000}` | `400`, `Kode produk duplikat dalam satu transaksi: P004` |
| Hapus produk terjual | `DELETE /api/products/P004` | — | `409`, `Produk sudah dipakai transaksi dan tidak bisa dihapus: P004` |
| Ubah/hapus transaksi | `DELETE /api/sales/{receiptNumber}` | — | `405`, `Method DELETE tidak didukung untuk /api/sales/TRX-...` |
| Hapus produk belum terjual | `DELETE /api/products/P005` (buat dulu P005) | — | `204 No Content` |
| Filter tanggal | `GET /api/sales?from=2026-12-28&to=2026-12-28` | — | `200`, hanya transaksi pada tanggal itu (ganti tanggal sesuai hari ini) |
| Filter cuma `from` | `GET /api/sales?from=2026-12-28` | — | `400`, `Parameter from dan to harus diisi berdua` |
| Rentang terbalik | `GET /api/sales?from=2026-12-29&to=2026-12-28` | — | `400`, `Parameter from tidak boleh setelah to` |
| Format tanggal salah | `GET /api/sales/summary?date=28-12-2026` | — | `400`, `Format tanggal tidak valid. Gunakan YYYY-MM-DD` |

---

## 6. Lihat isi database

Lewat terminal:

```powershell
& 'C:\xampp\mysql\bin\mysql.exe' -h 127.0.0.1 -P 3307 -u root dbkasir
```

Di dalam prompt `MariaDB [dbkasir]>`:

```sql
SHOW TABLES;
SELECT code, name, category, price, stock FROM products;
SELECT id, receipt_number, total, paid_amount, change_amount, created_at FROM sales;
SELECT sale_id, product_code, product_name, unit_price, qty, subtotal FROM sale_items;
SELECT id, username, role FROM users;
EXIT;
```

Atau lewat phpMyAdmin (kalau mau tampilan web):

```powershell
C:\xampp\php\php.exe -S 127.0.0.1:8081 -t C:\xampp\phpMyAdmin
```

lalu buka `http://127.0.0.1:8081` → pilih database `dbkasir`.

---

## 7. Reset ulang untuk mengulang latihan

1. `Ctrl+C` di terminal aplikasi.
2. Hapus database:

```powershell
& 'C:\xampp\mysql\bin\mysql.exe' -h 127.0.0.1 -P 3307 -u root -e "DROP DATABASE IF EXISTS dbkasir;"
```

3. Jalankan lagi `.\mvnw.cmd spring-boot:run`. Database + seed kembali bersih.

---

## 8. Kalau ada masalah

| Gejala | Penyebab & solusi |
| --- | --- |
| `BUILD FAILURE` + `Unable to determine Dialect without JDBC metadata` | MySQL XAMPP port 3307 mati. Nyalakan dulu (langkah 1.1), baru jalankan aplikasi. |
| `Port 8080 was already in use` | Masih ada aplikasi KasirKu lain yang jalan. Tutup terminal lamanya atau hentikan proses di port 8080. |
| Postman `Could not send request` / `ECONNREFUSED` | Aplikasi belum jalan di port 8080. Jalankan `.\mvnw.cmd spring-boot:run`. |
| `401 Belum login atau token tidak ada` di request selain Login | Jalankan **Login** dulu sampai dapat token, atau token sudah kedaluwarsa (berlaku 1 jam) — Login ulang. |
| `400 Format JSON tidak valid` | Pastikan Body → **raw** → **JSON**, bukan Text/Form-data, dan tanda kutip/komanya benar. |
| `409 Stok tidak cukup` padahal stok seed harusnya cukup | Stok sudah berkurang karena latihan sebelumnya. Reset database (langkah 1.2) atau pakai qty lebih kecil. |
| `404 Produk tidak ditemukan: P004` | Produk belum dibuat / sudah dihapus. Jalankan Latihan 1 dulu. |

---

## 9. Checklist latihan

- [ ] MySQL XAMPP port 3307 menyala
- [ ] Database direset, aplikasi start sampai `Started KasirApplication`
- [ ] Koleksi Postman diimpor, `baseUrl` benar
- [ ] Login → dapat token → Me menampilkan `admin` / `ADMIN`
- [ ] Lihat daftar produk & cari produk `kopi`
- [ ] Tambah, detail, ubah, hapus produk uji
- [ ] Buat transaksi → total 29000, kembalian 21000, stok berkurang
- [ ] Lihat detail struk, riwayat, ringkasan harian
- [ ] 5 uji gagal (`401`, `401`, `400`, `409`, `409`) sesuai pesan
- [ ] Collection Runner / Newman: 17 request, 34 assertion, 0 gagal
- [ ] Bikin request manual sendiri: tambah produk, ubah harga/stok, transaksi, kasus gagal
- [ ] Cek isi database lewat MySQL CLI / phpMyAdmin
