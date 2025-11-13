# SmartTap Attendance System (Windows Edition)

Sistem absensi siswa berbasis jaringan dengan pembaca kartu NFC. Aplikasi siap digunakan untuk sekolah dengan fitur lengkap: absensi real-time, rekap bulanan, pelanggaran, dan dashboard.

## 🎯 Fitur Utama

- ✅ **Absensi Real-time**: Tap kartu NFC untuk mencatat kehadiran
- ✅ **Rekap Bulanan**: Laporan kehadiran per siswa (Hadir, Terlambat, Alfa, Izin, Sakit)
- ✅ **Pelanggaran**: Sistem poin pelanggaran terintegrasi dengan absensi
- ✅ **Dashboard**: Monitoring poin pelanggaran per siswa
- ✅ **Pengaturan Jam**: Customizable jam masuk, terlambat, istirahat, dan pulang
- ✅ **Multi-User**: Support admin dan operator dengan role-based access
- ✅ **Multi-Client**: Bisa dijalankan di beberapa PC sekaligus

## 📦 Komponen

- **Server**: ASP.NET Core Web API + SQL Server untuk menyimpan data kehadiran, pelanggaran, dan pengaturan.
- **Client**: Aplikasi Windows (WPF .NET 8) yang membaca kartu NFC (VSC PB88BT) dan terhubung ke server melalui HTTP.

## Struktur Proyek

```
Server/
  SmartTap.Server/      ← Web API + EF Core + Identity
Client/
  SmartTap.Client/      ← Aplikasi WPF (MVVM + MahApps.Metro)
```

## Prasyarat

- .NET 8 SDK
- SQL Server Express (atau SQL Server lain yang kompatibel)
- SDK/driver NFC reader (contoh: VSC PB88BT) terpasang di Windows
- Visual Studio 2022 / Rider / VS Code (opsional, untuk pengembangan)

## 🚀 Quick Start

### 1. Setup Server

```bash
cd Server/SmartTap.Server
dotnet restore
dotnet ef database update
dotnet run
```

Server akan aktif di `https://localhost:5001`. Swagger UI tersedia di `/swagger`.

**User Admin Default** (otomatis dibuat):
- Username: `admin`
- Password: `Admin123!`

> **PENTING**: Edit `appsettings.json` untuk mengganti `Jwt:SigningKey` dengan string random panjang (minimal 32 karakter) sebelum produksi!

### 2. Setup Client

```bash
cd Client/SmartTap.Client
dotnet restore
dotnet run
```

**Konfigurasi Server URL**: Edit `Infrastructure/ServiceLocator.cs` untuk mengubah alamat server jika berbeda dari `https://localhost:5001/api/`.

### 3. Login & Mulai

1. Buka aplikasi client
2. Login dengan `admin` / `Admin123!`
3. Mulai menggunakan fitur absensi, rekap, dan pelanggaran

## 📋 Persyaratan Sistem

### Server
- Windows 10/11 atau Windows Server 2016+
- .NET 8 SDK atau Runtime
- SQL Server Express 2019+ (atau SQL Server)
- Minimal 2GB RAM

### Client
- Windows 10/11
- .NET 8 Desktop Runtime
- NFC Reader VSC PB88BT dengan driver terpasang
- Koneksi jaringan ke server

## 📖 Dokumentasi Lengkap

Lihat file **SETUP.md** untuk:
- Panduan instalasi detail
- Konfigurasi database
- Troubleshooting
- Backup & restore

Lihat file **STATUS.md** untuk:
- Status pengerjaan fitur
- Roadmap pengembangan
- Catatan teknis

## 🔧 Build

Jalankan `BUILD.bat` untuk build otomatis server dan client.

## 📝 Catatan

- Database otomatis dibuat saat pertama kali run server
- User admin default sudah di-seed otomatis
- Untuk multi-client, pastikan server bisa diakses dari jaringan
- Ganti JWT SigningKey sebelum deploy ke produksi

## 🐛 Troubleshooting

Lihat bagian Troubleshooting di **SETUP.md** untuk solusi masalah umum.

## 📄 Lisensi

Belum ditentukan. Tambahkan lisensi sesuai kebutuhan organisasi.


