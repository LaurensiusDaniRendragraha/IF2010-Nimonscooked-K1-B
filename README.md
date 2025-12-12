# 🍳🔪 Nimonscooked – Tugas Besar IF2010 OOP 2025

> Tugas Besar Mata Kuliah **IF2010** Pemrograman Berorientasi Objek
> 
> Semester Ganjil 2025/2026 – Institut Teknologi Bandung
> 
> By Kelompok K-1 B

## 📖 Deskripsi Permainan

**Nimonscooked** adalah permainan simulasi memasak yang kacau dan seru, di mana pemain harus bekerja sama dengan waktu untuk menyajikan hidangan kepada para Nimons yang kelaparan.

### 📜 Latar Belakang Cerita
Pada suatu hari yang tenang, **King Pop** terbangun dari tidur siangnya karena suara teriakan yang mengguncang seluruh istana. Kesal karena ketenangannya terganggu, ia segera memanggil para pengawal untuk mencari tahu apa yang terjadi. Ternyata, ribuan **Evil Nimons** sedang menggila di tengah kota!

Evil Nimons menjadi liar karena muak oleh kerasnya kehidupan di bawah kekuasaan King Pop yang korup, menyebabkan kelaparan massal. Untuk mencegah Evil Nimons meluluhlantakkan istana, King Pop mengundang duo chef legendaris: **Chef Kebin** dan **Chef Stewart**!

Meskipun enggan, Kebin dan Stewart harus menerima tawaran tersebut karena usaha mereka bangkrut akibat daya beli Nimons yang menurun. Tugas mereka adalah memasak dan menyajikan makanan secepat mungkin di *open kitchen* sekitar istana untuk menenangkan hati para Evil Nimons.

Mari bantu kedua chef jago ini menyelamatkan negara dari bencana kelaparan! **HIDUP KING POP!!~~**

## 🛠️ Spesifikasi Teknis & Konsep OOP

Game ini dibangun menggunakan bahasa pemrograman **Java** dengan menerapkan prinsip-prinsip **Object-Oriented Programming (OOP)** yang ketat. Berikut adalah detail implementasi teknisnya:

### 1. Class Hierarchy & Inheritance
Struktur kelas dirancang secara hierarkis untuk memaksimalkan penggunaan ulang kode (code reuse):

*   **`GameObject` (Abstract Class):** Kelas dasar untuk semua objek di dalam game.
    *   **`Station` (Abstract Class):** Turunan dari `GameObject`, merepresentasikan tempat kerja (Cutting Station, Cooking Station, Washing Station, Serving Counter).
    *   **`Item` (Abstract Class):** Turunan dari `GameObject`, merepresentasikan benda yang bisa dipegang.
        *   **`Ingredient` (Abstract Class):** Bahan makanan (Bun, Patty, Lettuce, dll).
        *   **`KitchenUtensil` (Abstract Class):** Alat masak (Pan, Plate).
*   **`Entity` (Abstract Class):** Kelas dasar untuk entitas bergerak, digunakan oleh `ChefUI` dan `Chef`.
*   **`Action` (Abstract Class):** Pola desain Command untuk menangani aksi chef, diimplementasikan oleh `CuttingAction`, `CookingAction`, `WashingAction`, dan `ServingAction`.

### 2. Interfaces & Enums
*   **Interfaces:**
    *   `CookingDevice`: Diimplementasikan oleh `OBJ_FryingPan` dan `OBJ_Plate` untuk menangani logika pemanasan/penyajian.
    *   `Chopable`: Menandakan bahan yang bisa dipotong.
    *   `Cookable`: Menandakan bahan yang bisa dimasak.
*   **Enums:**
    *   `IngredientState`: Mengatur status bahan (RAW, CHOPPED, COOKED, BURNED).

### 3. Multithreading (Concurrency)
Game ini menggunakan sistem *multithreading* yang kompleks untuk memastikan simulasi berjalan lancar tanpa memblokir UI:
1.  **Game Loop Thread:** Thread utama yang menangani rendering dan update logika game (60 FPS).
2.  **Order Manager Thread:** Mengatur spawn pesanan secara dinamis berdasarkan tingkat kesulitan.
3.  **Cooking Thread:** Menghitung durasi memasak di kompor.
4.  **Washing Thread:** Menghitung durasi mencuci piring kotor.
5.  **Cutting Thread:** Menangani proses pemotongan bahan.
6.  **Serving Thread:** Thread khusus di `ServingCounter` (dipanggil oleh `ServingAction`) untuk memproses validasi pesanan selama 10 detik sebelum skor diberikan.

## 🧑‍💻 Kontributor

| Nama                       | NIM       |
|----------------------------|-----------|
| Fawwaz Aydin M             | 18222109  |
| Sherry Eunike              | 18224075  |
| Kyan Saktya D              | 18224105  |
| Laurensius Dani R          | 18224107  |

## 🚀 Cara Menjalankan Game

Pastikan Anda telah menginstal **Java Development Kit (JDK)** minimal versi 17.

1.  **Clone repositori ini:**
    ```bash
    git clone "https://github.com/LaurensiusDaniRendragraha/IF2010-Nimonscooked-K1-B"
    ```

2.  **Buka terminal** di direktori root project.

3.  **Jalankan perintah berikut:**
    *   **Windows (CMD/PowerShell):**
        ```bash
        gradlew run
        ```
    *   **Mac/Linux:**
        ```bash
        ./gradlew run
        ```

Game akan melakukan kompilasi dan jendela permainan akan muncul setelah proses selesai.

## 🎮 Gameplay & Difficulty

### Tingkat Kesulitan (Stages)
Sebelum memulai permainan, pemain dapat memilih tingkat kesulitan yang akan menentukan target skor dan kecepatan pesanan:

1.  **EASY**
    *   **Target Skor:** 150 Poin
    *   Cocok untuk pemula yang ingin belajar mekanisme permainan.
2.  **MEDIUM**
    *   **Target Skor:** 300 Poin
    *   Tantangan standar dengan frekuensi pesanan yang lebih cepat.
3.  **HARD**
    *   **Target Skor:** 500 Poin
    *   Mode tersulit dengan pesanan yang datang bertubi-tubi.

### Kontrol Permainan

| Tombol | Aksi | Deskripsi |
| :---: | :--- | :--- |
| **W A S D** | **Move Chef** | Menggerakkan karakter Chef ke atas, kiri, bawah, dan kanan. |
| **ENTER** | **Interact** | Mengambil item, meletakkan item, atau berinteraksi dengan station. |
| **Q** | **Throw Item** | Melempar item yang sedang dipegang. |
| **V** | **Action** | Melakukan aksi khusus (Memotong/Mencuci). |
| **B** | **Switch Chef** | Mengganti kontrol antara Chef Kebin dan Chef Stewart. |
| **SPACE** | **Dash** | Bergerak cepat (Sprint) untuk durasi singkat. |
| **ESC** | **Pause / Back** | Menjeda permainan atau kembali ke menu sebelumnya. |
| **P** | **Pause** | Menjeda permainan. |

### 🏆 Aturan Permainan (Rules)
1.  **Goal:** Kumpulkan skor sebanyak mungkin dengan menyajikan makanan yang sesuai resep.
2.  **Time Limit:** Setiap stage memiliki batas waktu. Game berakhir jika waktu habis.
3.  **Orders:** Perhatikan tiket pesanan di pojok kanan atas.
4.  **Game Over:**
    *   **Time's Up:** Waktu habis sebelum target skor tercapai.
    *   **Too Many Failures:** Gagal menyajikan 3 pesanan berturut-turut (Hangus/Salah Resep/Expired).

Selamat Memasak! 👨‍🍳👩‍🍳
