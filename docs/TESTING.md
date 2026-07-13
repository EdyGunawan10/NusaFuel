# Skenario Pengujian

| ID | Modul | Skenario | Hasil |
|---|---|---|---|
| T01 | Login | Data admin valid | Dashboard terbuka |
| T02 | Login | Password salah | Pesan error |
| T03 | Transaksi | Stok cukup | Tersimpan |
| T04 | Transaksi | Melebihi stok | Ditolak |
| T05 | Tunai | Uang kurang | Ditolak |
| T06 | Stok | Di bawah kapasitas | Diperbarui |
| T07 | Stok | Melebihi kapasitas | Ditolak |
| T08 | Dispenser | Ubah maintenance | Status berubah |
| T09 | Riwayat | Cari ID | Data terfilter |
| T10 | Laporan | Export CSV | File dibuat |
| T11 | Tema | Dark mode | Tema berubah |
| T12 | Responsive | Layar ponsel | Layout responsif |

## Uji API

```bash
curl http://localhost:8080/api/fuels
curl http://localhost:8080/api/pumps
curl http://localhost:8080/api/transactions
```
