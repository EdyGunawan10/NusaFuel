# NusaFuel SPBU Management System

Aplikasi manajemen SPBU modern yang terinspirasi dari alur operasional stasiun pengisian bahan bakar di Indonesia. Dibangun menggunakan **HTML, CSS, JavaScript, dan Java** tanpa framework eksternal.

> NusaFuel adalah identitas demo. Project ini bukan aplikasi resmi dan tidak berafiliasi dengan Pertamina.

## Fitur

- Login admin dan operator
- Dashboard operasional
- Transaksi penjualan BBM
- Perhitungan harga, volume, pembayaran, dan kembalian
- Monitoring stok tangki
- Penyesuaian stok
- Status dispenser: aktif, maintenance, offline
- Riwayat dan pencarian transaksi
- Laporan penjualan dan export CSV
- Dark mode
- Responsive desktop, tablet, dan ponsel
- REST API Java
- Penyimpanan transaksi ke CSV
- Mode lokal `localStorage` ketika backend tidak aktif

## Akun Demo

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Operator | `operator` | `operator123` |

## Struktur Project

```text
NusaFuel_SPBU_Fullstack/
├── backend/
│   ├── data/transactions.csv
│   └── src/com/nusafuel/spbu/Main.java
├── database/schema.sql
├── docs/
│   ├── ARCHITECTURE.md
│   └── TESTING.md
├── frontend/
│   ├── index.html
│   └── assets/
│       ├── css/style.css
│       └── js/app.js
├── run.bat
├── run.sh
└── README.md
```

## Persyaratan

- Java JDK 17 atau lebih baru
- Browser modern

Tidak memerlukan Maven, Gradle, Node.js, atau database eksternal.

## Menjalankan di Windows

Klik dua kali `run.bat`, atau jalankan:

```bat
run.bat
```

## Menjalankan di Linux/macOS

```bash
chmod +x run.sh
./run.sh
```

Buka:

```text
http://localhost:8080
```

## Menjalankan Manual

```bash
mkdir -p backend/out
javac -encoding UTF-8 -d backend/out backend/src/com/nusafuel/spbu/Main.java
java -cp backend/out com.nusafuel.spbu.Main
```

## REST API

| Method | Endpoint | Fungsi |
|---|---|---|
| GET | `/api/dashboard` | Ringkasan operasional |
| GET | `/api/fuels` | Daftar produk dan stok |
| POST | `/api/fuels/stock` | Perbarui stok |
| GET | `/api/pumps` | Status dispenser |
| POST | `/api/pumps/status` | Perbarui status dispenser |
| GET | `/api/transactions` | Riwayat transaksi |
| POST | `/api/transactions` | Simpan transaksi |

Contoh transaksi:

```json
{
  "fuelId": "F90",
  "pumpId": "P01",
  "liters": 10,
  "paymentMethod": "Tunai",
  "operator": "operator",
  "vehicleNumber": "DK 1234 AB"
}
```

## Konsep PBO Java

- Class dan object: `Fuel`, `Pump`, dan `Transaction`
- Encapsulation: field model dibuat private
- Abstraction: HTTP handler memisahkan proses API
- Composition: server menggunakan koleksi object model
- Polymorphism: setiap context HTTP menggunakan handler berbeda

## Database

Aplikasi utama memakai CSV agar langsung berjalan. File `database/schema.sql` disediakan sebagai rancangan migrasi ke MySQL.

## Watermark

```text
NUSAFUEL SPBU MANAGEMENT SYSTEM
Developed for Edy Gunawan
© 2026
```

## Lisensi

Untuk pembelajaran, tugas kuliah, demonstrasi PBO Java, dan portofolio.

© 2026 Edy Gunawan. All Rights Reserved.
# NusaFuel
