# ⚔️ Buckshot Roulette Plugin

Plugin Minecraft Spigot/Paper yang mengimplementasikan ketegangan gameplay game **Buckshot Roulette** ke dalam server Minecraft (versi 1.21.x ke atas), mendukung hingga **10 Pemain Free-For-All** atau bermain solo melawan Bot AI.

---

## 🎮 Fitur Utama

- **Sistem Turn-Based Melingkar**: Giliran berputar searah jarum jam di sekeliling meja arena.
- **Shotgun Realistis**: Menggunakan sistem peluru *Live* (asli) dan *Blank* (kosong) yang dinamis.
- **Bot AI Cerdas**: Bermain solo melawan Bot AI yang bisa Anda kendalikan gilirannya (jika Anda adalah host).
- **Sistem Party**: Buat party, undang pemain online, dan mulai pertarungan multiplayer.
- **Auto-Generate Arena**: Arena khusus akan otomatis dibuat di langit beserta tempat duduk melingkar untuk para pemain.
- **Visual & Audio Imersif**: Menggunakan BossBar, ActionBar, Title Screen, partikel, serta efek suara khusus.

---

## 🔍 Daftar Item & Custom Model Data (CMD)

Semua item kustom menggunakan item vanilla Minecraft yang dipadukan dengan **Custom Model Data** agar dapat terintegrasi dengan Resource Pack kustom.

| Nama Item | Material Dasar | Custom Model Data | Deskripsi / Fungsi |
| :--- | :--- | :--- | :--- |
| **🔫 Shotgun** | `CROSSBOW` | **10001** | Senjata utama. Klik Kiri untuk menembak target, Shift + Klik Kanan untuk menembak diri sendiri. |
| **🔍 Kaca Pembesar** | `SPYGLASS` | **10002** | Mengintip jenis peluru berikutnya yang ada di dalam shotgun (Live atau Blank). |
| **🚬 Rokok** | `PAPER` | **10003** | Memulihkan +1 HP (Heart). |
| **🍺 Bir** | `HONEY_BOTTLE` | **10004** | Mengeluarkan (*eject*) peluru yang sedang aktif di shotgun tanpa menembakkannya. |
| **🔗 Borgol** | `IRON_INGOT` | **10005** | Melewati (*skip*) giliran target pilihan selama 1 putaran. |
| **🪚 Gergaji Tangan** | `IRON_AXE` | **10006** | Menggergaji shotgun agar tembakan berikutnya memberikan **Damage x2 (2 HP)**. |
| **📱 HP Tersembunyi** | `BLAZE_ROD` | **10007** | Mendapatkan informasi tentang peluru di posisi acak di dalam shotgun. |
| **🔄 Inverter** | `DAYLIGHT_DETECTOR` | **10008** | Mengubah jenis peluru aktif saat ini (Live menjadi Blank, atau sebaliknya). |
| **💉 Adrenalin** | `BLAZE_POWDER` | **10009** | Mencuri salah satu item milik lawan dan langsung menggunakannya saat itu juga. |
| **💊 Obat Kadaluarsa** | `FERMENTED_SPIDER_EYE` | **10010** | Efek untung-untungan: 50% peluang mendapatkan +2 HP, atau 50% peluang kehilangan -1 HP. |

---

## 📥 Cara Mendapatkan Item di Game (In-Game)

Ada 2 cara untuk mendapatkan item-item kustom di atas saat berada di dalam game Minecraft:

### Cara 1: Otomatis via Gameplay (Direkomendasikan)
Item akan dibagikan secara otomatis ke dalam hotbar/inventory Anda setiap awal ronde permainan.
1. Masuk ke game dengan mengetik `/br play` (untuk bermain vs Bot) atau `/br party start` (jika bermain multiplayer bersama party).
2. Di setiap ronde baru, game akan mengacak item dan memasukkannya langsung ke inventori Anda sesuai aturan batas slot item.

### Cara 2: Manual via Chat Command `/give`

Jika Anda adalah Operator (**OP**) server dan ingin melakukan uji coba/spawning item secara manual tanpa memulai game, silakan gunakan perintah `/give` sesuai dengan versi Minecraft yang Anda gunakan:

#### 🔹 Untuk Minecraft 1.21.2 ke atas (termasuk 1.21.4+)
Sejak versi 1.21.2, Mojang mengubah struktur komponen `custom_model_data` menjadi format objek/float array. Gunakan perintah ini:
* **Mendapatkan Shotgun:**
  `/give @s crossbow[custom_model_data={floats:[10001.0f]}]`
* **Mendapatkan Kaca Pembesar:**
  `/give @s spyglass[custom_model_data={floats:[10002.0f]}]`
* **Mendapatkan Rokok:**
  `/give @s paper[custom_model_data={floats:[10003.0f]}]`
* **Mendapatkan Bir:**
  `/give @s honey_bottle[custom_model_data={floats:[10004.0f]}]`
* **Mendapatkan Borgol:**
  `/give @s iron_ingot[custom_model_data={floats:[10005.0f]}]`
* **Mendapatkan Gergaji Tangan:**
  `/give @s iron_axe[custom_model_data={floats:[10006.0f]}]`
* **Mendapatkan HP Tersembunyi (Burner Phone):**
  `/give @s blaze_rod[custom_model_data={floats:[10007.0f]}]`
* **Mendapatkan Inverter:**
  `/give @s daylight_detector[custom_model_data={floats:[10008.0f]}]`
* **Mendapatkan Adrenalin:**
  `/give @s blaze_powder[custom_model_data={floats:[10009.0f]}]`
* **Mendapatkan Obat Kadaluarsa:**
  `/give @s fermented_spider_eye[custom_model_data={floats:[10010.0f]}]`

#### 🔹 Untuk Minecraft 1.20.5 s.d 1.21.1
Pada rentang versi ini, Anda bisa menggunakan format integer langsung yang lebih sederhana:
* **Mendapatkan Kaca Pembesar:** `/give @s spyglass[custom_model_data=10002]`
* **Mendapatkan item lainnya:** Ganti nama item dan angka di ujungnya (misal: `crossbow[custom_model_data=10001]`).

#### 🔹 Untuk Minecraft 1.20.4 ke bawah (NBT Tag)
Jika menggunakan server versi lama, gunakan format kurung kurawal NBT:
* **Mendapatkan Kaca Pembesar:** `/give @s spyglass{CustomModelData:10002}`

---

## 📋 Daftar Perintah (Commands)

Gunakan alias `/buckshot` atau shortcut `/br` di chat Minecraft Anda:

### Perintah Umum
- `/br help` - Menampilkan menu bantuan dan daftar perintah yang tersedia.
- `/br play` - Bergabung ke antrean game (jika solo, otomatis bermain dengan 1 Bot AI).
- `/br play <jumlah_bot>` - Memulai permainan solo melawan Bot AI dengan jumlah tertentu (1 s.d 9 bot).
- `/br leave` - Keluar dari game aktif atau membatalkan antrean.
- `/br status` - Melihat status permainan yang sedang aktif.
- `/br info` - Informasi seputar versi dan pembuat plugin.

### Perintah Party (Multiplayer)
- `/br party create` - Membuat party baru (Anda otomatis menjadi ketua/host).
- `/br party invite <player>` - Mengundang pemain lain ke party Anda.
- `/br party registerall` - Mengundang seluruh pemain online untuk bergabung ke party Anda.
- `/br party accept` - Menerima undangan party yang masuk.
- `/br party start` - Memulai permainan Buckshot Roulette bersama anggota party (Hanya untuk ketua party).
- `/br party kick <player>` - Mengeluarkan pemain dari party (Hanya untuk ketua party).
- `/br party leave` - Keluar dari party saat ini.
- `/br party info` - Melihat anggota party dan status saat ini.

### Perintah Admin / Pengaturan Game
- `/br stop` - Menghentikan permainan Anda secara paksa.
- `/br stop all` - Menghentikan semua game aktif di server (Khusus Admin/OP).
- `/br sethearts <ronde1> <ronde2> <ronde3>` - Mengatur batas maksimal nyawa (*health*) pemain di setiap ronde (Contoh: `/br sethearts 3 5 4`).
- `/br botcontrol` - Mengaktifkan/menonaktifkan mode Kontrol Bot. Jika aktif, Anda dapat menggerakkan langkah bot secara manual.
- `/br control` - Membuka kembali GUI Panel Kontrol Bot.

---

## 🔧 Panduan Build (Kompilasi)

Jika Anda ingin melakukan kompilasi plugin dari source code:
1. Pastikan Anda memiliki **Java 21** dan **Maven** yang terinstal di komputer.
2. Jalankan perintah di terminal / command prompt:
   ```bash
   mvn clean package
   ```
3. File JAR hasil build akan berada di folder `target/BuckshotRoulette-1.0.0.jar`. Salin file tersebut ke folder `plugins` server Spigot/Paper Anda.