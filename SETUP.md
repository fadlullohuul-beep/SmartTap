# Panduan Setup SmartTap Attendance System

## Persyaratan Sistem

### Server
- Windows 10/11 atau Windows Server 2016+
- .NET 8 SDK atau Runtime
- SQL Server Express 2019+ atau SQL Server (LocalDB juga bisa)
- Minimal 2GB RAM, 5GB ruang disk

### Client
- Windows 10/11
- .NET 8 Desktop Runtime
- NFC Reader VSC PB88BT dengan driver terpasang
- Koneksi jaringan ke server

## Setup Server

### 1. Install SQL Server
Jika belum ada, download dan install SQL Server Express dari:
https://www.microsoft.com/sql-server/sql-server-downloads

### 2. Clone/Download Project
```bash
# Jika menggunakan git
git clone <repository-url>
cd SmartTap
```

### 3. Konfigurasi Database
Edit file `Server/SmartTap.Server/appsettings.json`:

```json
{
  "ConnectionStrings": {
    "DefaultConnection": "Server=localhost;Database=SmartTapDb;Trusted_Connection=True;TrustServerCertificate=True;"
  },
  "Jwt": {
    "SigningKey": "GANTI_DENGAN_KEY_RANDOM_PANJANG_MINIMAL_32_KARAKTER",
    "Issuer": "SmartTapServer",
    "Audience": "SmartTapClient",
    "ExpiryMinutes": 1440
  }
}
```

**PENTING:** Ganti `SigningKey` dengan string random yang panjang (minimal 32 karakter) untuk keamanan.

### 4. Build dan Jalankan Server
```bash
cd Server/SmartTap.Server
dotnet restore
dotnet ef database update
dotnet run
```

Server akan berjalan di:
- HTTPS: `https://localhost:5001`
- HTTP: `http://localhost:5000`
- Swagger UI: `https://localhost:5001/swagger`

### 5. Verifikasi Setup
- Buka browser ke `https://localhost:5001/swagger`
- Database akan otomatis dibuat dan di-seed dengan user admin:
  - Username: `admin`
  - Password: `Admin123!`

## Setup Client

### 1. Install NFC Reader Driver
Install driver untuk VSC PB88BT sesuai petunjuk dari vendor.

### 2. Konfigurasi Server URL
Edit file `Client/SmartTap.Client/Infrastructure/ServiceLocator.cs`:

```csharp
.ConfigureHttpClient(c => c.BaseAddress = new Uri("https://localhost:5001/api/"));
```

Ganti `https://localhost:5001` dengan alamat IP server jika client di PC berbeda.

### 3. Build Client
```bash
cd Client/SmartTap.Client
dotnet restore
dotnet build
dotnet run
```

Atau buka `SmartTap.sln` di Visual Studio dan jalankan project `SmartTap.Client`.

## Penggunaan

### Login Pertama Kali
1. Buka aplikasi client
2. Masukkan:
   - Username: `admin`
   - Password: `Admin123!`
   - Server URL: `https://localhost:5001/api/` (atau alamat server Anda)

### Registrasi Siswa
1. Setelah login, buka menu **Absensi**
2. Klik tombol **Tambah Siswa** (jika tersedia) atau gunakan API/Swagger
3. Isi data siswa dan scan kartu NFC untuk mendapatkan UID
4. Simpan

### Menggunakan Absensi
1. Buka menu **Absensi**
2. Pastikan tanggal yang dipilih benar
3. Tap kartu siswa di NFC reader
4. Sistem akan otomatis mencatat kehadiran dengan status Hadir/Terlambat sesuai pengaturan jam

### Mengatur Jam Absensi
1. Buka menu **Pengaturan**
2. Atur:
   - **Jam Masuk**: Mulai hadir dan batas terlambat
   - **Jam Istirahat/Sholat**: Rentang waktu istirahat
   - **Jam Pulang**: Rentang waktu pulang
3. Klik **Simpan**

### Melihat Rekap Bulanan
1. Buka menu **Rekap Bulanan**
2. Pilih bulan dan tahun
3. Lihat ringkasan kehadiran per siswa

### Menambah Pelanggaran
1. Buka menu **Pelanggaran**
2. Pilih siswa
3. Isi nama pelanggaran dan poin
4. Klik **Simpan**

### Dashboard
Menu **Dashboard** menampilkan total poin pelanggaran per siswa.

## Troubleshooting

### Server tidak bisa konek ke database
- Pastikan SQL Server berjalan
- Cek connection string di `appsettings.json`
- Pastikan SQL Server mengizinkan koneksi Windows Authentication

### Client tidak bisa konek ke server
- Pastikan server berjalan
- Cek firewall Windows (izinkan port 5000/5001)
- Pastikan URL server benar di `ServiceLocator.cs`
- Untuk koneksi antar PC, gunakan IP address bukan localhost

### NFC Reader tidak terdeteksi
- Pastikan driver terpasang
- Cek koneksi USB
- Restart aplikasi client
- Cek di Device Manager apakah reader terdeteksi

### Error saat login
- Pastikan server berjalan
- Cek username/password (default: admin/Admin123!)
- Cek koneksi jaringan

## Backup Database

Untuk backup database SQL Server:
```sql
BACKUP DATABASE SmartTapDb 
TO DISK = 'C:\Backup\SmartTapDb.bak'
```

## Update Aplikasi

1. Stop server dan semua client
2. Backup database
3. Update kode/file aplikasi
4. Jalankan `dotnet ef database update` jika ada perubahan schema
5. Restart server dan client

## Support

Untuk masalah teknis, cek:
- Log server di console output
- Log client di console output (jika dijalankan dari command line)
- Swagger UI untuk test API langsung



