# Blooming - Sistem Toko Bunga (Java Swing)

Latihan / eksplorasi materi **Graphical User Interface (GUI)** pada Java.

- **Nama:** (Yoja Asri Pravida)
- **NIM:** (F1D02510099)

## Deskripsi Aplikasi

**Blooming** adalah aplikasi kasir sederhana untuk toko bunga. Pengguna dapat memilih jenis bunga, mengatur jumlah tangkai, menambahkannya ke keranjang, menambahkan kartu ucapan, lalu melakukan checkout hingga muncul struk pembelian.

### Fitur
- Memilih 7 jenis bunga beserta harga per tangkai.
- Menambah item ke keranjang (item yang sama otomatis digabung jumlahnya).
- Menghapus item dari keranjang (lewat tombol atau tombol `Delete`).
- Opsi kartu ucapan (+Rp5.000) dengan pesan kustom.
- Total belanja dihitung otomatis.
- Checkout menampilkan struk lengkap dengan tanggal dan nama pembeli.
- Validasi input (keranjang kosong, nama pembeli kosong, pesan kartu kosong).
- Konfirmasi saat menutup aplikasi.

## 5 Komponen Utama GUI yang Digunakan

### 1. Top-level Container Class
| Class | Kegunaan |
|---|---|
| `JFrame` | Jendela utama aplikasi. Class `TokoBunga` meng-extend `JFrame`. |

### 2. Intermediate Container Class
| Class | Kegunaan |
|---|---|
| `JPanel` | Mengelompokkan komponen: panel form pesanan, panel tombol, dan panel bawah. |
| `JScrollPane` | Membuat tabel keranjang dapat di-scroll. |

### 3. Atomic Component Class
| Class | Kegunaan |
|---|---|
| `JLabel` | Menampilkan judul, harga, dan total belanja. |
| `JComboBox` | Memilih jenis bunga. |
| `JSpinner` | Mengatur jumlah tangkai. |
| `JTextField` | Input nama pembeli dan pesan kartu ucapan. |
| `JCheckBox` | Mengaktifkan opsi kartu ucapan. |
| `JButton` | Tombol Tambah ke Keranjang, Hapus Item, dan Checkout. |
| `JTable` (dengan `DefaultTableModel`) | Menampilkan isi keranjang. |

### 4. Layout Classes
| Class | Dipakai pada |
|---|---|
| `BorderLayout` | Susunan utama jendela (judul di atas, form di kiri, keranjang di tengah, total di bawah). |
| `GridLayout` | Susunan form pesanan (label dan input berpasangan, 6 baris x 2 kolom). |
| `FlowLayout` | Susunan tombol (Tambah ke Keranjang, Hapus Item, Checkout). |

### 5. Event Listener
| Class / Interface | Dipakai pada |
|---|---|
| `ActionListener` (interface, lewat lambda) | Klik tombol, pergantian pilihan bunga pada `JComboBox`, dan klik `JCheckBox`. |
| `KeyAdapter` (adapter class) | Menangkap tombol `Delete` pada tabel untuk menghapus item. |
| `WindowAdapter` (adapter class) | Menampilkan dialog konfirmasi saat jendela ditutup (`windowClosing`). |

## Cara Menjalankan

Pastikan JDK sudah terpasang, lalu jalankan:

```
javac TokoBunga.java
java TokoBunga
```

## Screenshot

### Tampilan awal
![Tampilan awal](screenshot-1-awal.png)

### Keranjang berisi bunga
![Keranjang](screenshot-2-k![Uploading Screenshot 2026-12-14 030927.png…]()
<img width="1005" height="585" alt="Screenshot 2026-12-14 030850" src="https://github.com/user-attachments/assets/3e44b7a6-c96d-43bb-ac5f-5cb89ec42c2f" />
eranjang.png)

### Struk checkout
![Struk](screenshot-3-struk.png)
