# SIGALON – Gelora Mukti Water (Tahap 2)

Aplikasi desktop Java Swing + MySQL untuk usaha air minum isi ulang. Arsitektur Model–DAO–View, semua query memakai PreparedStatement.

## Menjalankan (NetBeans)
1. Nyalakan MySQL (XAMPP) lalu buka phpMyAdmin -> tab **Impor** -> pilih `sql/sigalon_lengkap.sql` -> Kirim. (Database `sigalon` dibuat otomatis.)
2. NetBeans: File > New Project > Java with Ant > Java Application, nama `SIGALON`, **hapus centang** "Create Main Class".
3. Salin folder `src/sigalon` dari zip ini ke folder `src` project (hasilnya `src/sigalon/dao, model, util, view, MainApp.java`).
4. Salin `db.properties.contoh` ke folder project (sejajar `src`), ubah namanya menjadi `db.properties`.
5. Klik kanan **Libraries** > Add JAR/Folder > pilih `mysql-connector-j-x.x.x.jar` (Connector/J dari mysql.com/downloads/connector/j).
6. Klik kanan `MainApp.java` > Run File.

## Akun uji
| Peran | Username | Kata sandi | Nama |
|---|---|---|---|
| Pemilik / Admin | dadi | admin123 | Bapak Dadi |
| Karyawan | asep | karyawan123 | Pak Asep |
| Pelanggan | siti | pelanggan123 | contoh pelanggan (pelanggan baru bisa Daftar di layar login) |

Pengguna basis data aplikasi: `app_sigalon` (hanya hak SELECT/INSERT/UPDATE/DELETE pada `sigalon`), diatur di `db.properties`.
