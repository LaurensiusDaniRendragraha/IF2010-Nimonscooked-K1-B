# 🍳🔪 Nimonscooked – Tugas Besar IF2010 OOP 2025

Tugas Besar Mata Kuliah **IF2010** Pemrograman Berorientasi Objek

Semester Ganjil 2025/2026 – Institut Teknologi Bandung

By Kelompok K-1 B

## 📖 Deskripsi Permainan

**Nimonscooked** adalah permainan simulasi memasak yang kacau dan seru, di mana pemain harus bekerja sama dengan waktu untuk menyajikan hidangan kepada para Nimons yang kelaparan.

### 📜 Latar Belakang Cerita
Pada suatu hari yang tenang, **King Pop** terbangun dari tidur siangnya karena suara teriakan yang mengguncang seluruh istana. Kesal karena ketenangannya terganggu, ia segera memanggil para pengawal untuk mencari tahu apa yang terjadi. Ternyata, ribuan **Evil Nimons** sedang menggila di tengah kota!

Evil Nimons menjadi liar karena muak oleh kerasnya kehidupan di bawah kekuasaan King Pop yang korup, menyebabkan kelaparan massal. Untuk mencegah Evil Nimons meluluhlantakkan istana, King Pop mengundang duo chef legendaris: **Chef Kebin** dan **Chef Stewart**!

Meskipun enggan, Kebin dan Stewart harus menerima tawaran tersebut karena usaha mereka bangkrut akibat daya beli Nimons yang menurun. Tugas mereka adalah memasak dan menyajikan makanan secepat mungkin di *open kitchen* sekitar istana untuk menenangkan hati para Evil Nimons.

Mari bantu kedua chef jago ini menyelamatkan negara dari bencana kelaparan! **HIDUP KING POP!!~~**

## 🛠️ Spesifikasi Teknis & Konsep OOP

Game ini dibangun menggunakan bahasa pemrograman **Java** dengan menerapkan prinsip-prinsip **Object-Oriented Programming (OOP)** yang ketat. Berikut adalah konsep teknis yang diimplementasikan:

### Konsep Utama
*   **Inheritance & Polymorphism:** Digunakan pada entitas game seperti `Chef`, `Station` (Cooking, Cutting, Washing), dan `Item` (Ingredient, Utensil).
*   **Abstract Class & Interface:** Mendefinisikan kontrak untuk objek yang dapat berinteraksi (`Interactable`) dan state bahan makanan.
*   **Generics:** Digunakan untuk penanganan tipe data yang fleksibel pada struktur data permainan.
*   **Exceptions:** Penanganan error yang robust untuk mencegah crash saat runtime (misal: load asset gagal).
*   **Collections:** Penggunaan `ArrayList`, `CopyOnWriteArrayList`, dan `Stack` untuk manajemen Order, Inventory, dan Thread-safe operations.
*   **Concurrency (Multithreading):**
    *   *Game Loop Thread:* Mengatur rendering dan update logika utama.
    *   *Cooking & Washing Threads:* Timer memasak dan mencuci berjalan secara paralel tanpa membekukan UI.
    *   *Order Manager Thread:* Mengatur kedatangan pesanan secara dinamis.

### Design Pattern & SOLID
Game ini juga menerapkan minimal **2 Design Patterns** (seperti *Singleton* pada GamePanel/AssetManager, *State Pattern* pada GameState) dan **3 SOLID Principles** untuk menjaga kode tetap bersih, modular, dan mudah dikembangkan.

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
    git clone "https://github.com/NazwanSM/IF2010-Tubes-OOP-Kel11"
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

## 🎮 How To Play (Cara Bermain)

Tujuan utama permainan adalah menyajikan pesanan (**Orders**) yang sesuai dengan resep sebelum waktu habis.

### 🕹️ Kontrol

| Tombol | Aksi | Deskripsi |
| :---: | :--- | :--- |
| **W A S D** | **Move Chef** | Menggerakkan karakter Chef ke atas, kiri, bawah, dan kanan. |
| **ENTER** | **Interact** | Mengambil item, meletakkan item, atau berinteraksi dengan station. |
| **Q** | **Throw Item** | Melempar item yang sedang dipegang (Hati-hati jangan sampai salah lempar!). |
| **V** | **Action** | Melakukan aksi khusus seperti **Memotong (Chop)** atau **Mencuci (Wash)**. |
| **B** | **Switch Chef** | Mengganti kontrol antara Chef Kebin dan Chef Stewart. |
| **SPACE** | **Dash** | Bergerak cepat (Sprint) untuk durasi singkat. |
| **ESC** | **Pause / Back** | Menjeda permainan atau kembali ke menu sebelumnya. |

### 🏆 Aturan Permainan (Rules)
1.  **Goal:** Kumpulkan skor sebanyak mungkin dengan menyajikan makanan yang sesuai resep.
2.  **Time Limit:** Setiap stage memiliki batas waktu. Game berakhir jika waktu habis.
3.  **Orders:** Perhatikan tiket pesanan di pojok kanan atas.
4.  **Game Over:**
    *   **Time's Up:** Waktu habis