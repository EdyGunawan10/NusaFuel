# Arsitektur Sistem

```text
Browser
 ├─ HTML
 ├─ CSS
 └─ JavaScript
       │ HTTP/JSON
       ▼
Java HttpServer
 ├─ Static File Server
 ├─ REST API
 ├─ Fuel Object
 ├─ Pump Object
 ├─ Transaction Object
 └─ CSV Persistence
```

## Alur Transaksi

1. Operator login.
2. Produk, dispenser, volume, dan pembayaran dipilih.
3. Frontend melakukan validasi awal.
4. Data dikirim ke `POST /api/transactions`.
5. Backend memeriksa dispenser dan stok.
6. Stok dikurangi.
7. Object transaksi dibuat.
8. Transaksi disimpan ke CSV.
9. Frontend memperbarui dashboard dan struk.

## Pengembangan Lanjutan

- MySQL dan JDBC
- Autentikasi JWT
- Password hashing
- Manajemen shift
- Thermal printer
- Multi-SPBU
- Audit log
- Role-based access control
