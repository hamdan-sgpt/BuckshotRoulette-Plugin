# PRODUCT REQUIREMENT DOCUMENT (PRD)
# Project Name: Minecraft 10-Player Free-For-All Buckshot Roulette Plugin
# Target Platform: Spigot / Paper API (Minecraft 1.20+)

---

## 1. Project Overview & Game Mode
Plugin ini mengimplementasikan mekanik game Buckshot Roulette ke dalam Minecraft dengan mode Battle Royale / Free-For-All untuk 10 pemain sekaligus dalam satu meja. Game berbasis giliran (turn-based) searah jarum jam (clockwise). Pemain saling mengeliminasi menggunakan Shotgun berisikan peluru Live (asli) dan Blank (palsu) yang dikocok acak, dibantu dengan item taktis untuk bertahan hidup hingga tersisa 1 pemenang tunggal.

---

## 2. Core Gameplay & Turn Logic (10-Player System)
Sistem menggunakan State Machine dan Circular List untuk mengatur jalannya permainan 10 orang:

### A. Seating & Table Setup
* Game dimainkan di sebuah meja besar berisi 10 titik kursi (Seat) yang diatur menggunakan internal koordinat atau invisible Armor Stand.
* Pemain didaftarkan ke dalam array berdasarkan urutan duduk: Pemain[0] sampai Pemain[9].
* Selama game berlangsung, pergerakan pemain dikunci (PlayerMoveEvent di-cancel) agar tetap berada di kursinya.

### B. Turn Flow (Alur Putaran Giliran)
1. Game Start: Sistem menentukan 1 pemain pertama secara acak (Misal: Pemain[3]).
2. Turn Action: Pemain yang aktif memiliki waktu 30 detik untuk menggunakan item atau menembak.
   * Tembak Diri Sendiri (Klik Kanan):
     * Jika Peluru Blank -> Pemain tersebut MENDAPATKAN GILIRAN LAGI (Turn tidak berpindah).
     * Jika Peluru Live -> Pemain terkena damage (-1 HP) dan giliran BERPINDAH ke pemain hidup berikutnya.
   * Tembak Orang Lain (Klik Kiri):
     * Membuka Target Selection GUI (Menu Kepala Pemain). Setelah memilih target dan ditembak (baik Live maupun Blank), giliran otomatis BERPINDAH ke pemain hidup berikutnya.
3. Clockwise Rotation: Giliran bergeser searah jarum jam (Index + 1). Jika pemain di index berikutnya sudah mati (0 HP), sistem wajib men-skip index tersebut dan mencari pemain berikutnya yang masih hidup.
4. Reload Phase: Jika peluru di dalam shotgun habis (LinkedList.isEmpty()) namun pemain yang hidup masih lebih dari 1 orang, sistem otomatis melakukan Reload (mengisi ulang 4-8 peluru acak Live/Blank) dan permainan berlanjut.

---

## 3. Player Target Selection GUI
Untuk menghindari eror crosshair meleset saat memilih target di meja besar, gunakan sistem GUI:
* Saat pemain memegang Shotgun dan melakukan Klik Kiri, batalkan event asli Minecraft dan buka sebuah Inventory GUI (Ukuran 9 atau 18 slot).
* GUI tersebut berisi Player Head (Skull Meta) dari semua lawan yang masih hidup di meja tersebut.
* Pemain memilih salah satu kepala -> GUI tertutup -> Shotgun menembak ke arah pemain yang dipilih tersebut.

---

## 4. Item System & Functionality (Adjusted for 10-Player)
Semua item menggunakan item dasar Minecraft dengan nama, Lore, dan Custom Model Data khusus untuk tekstur resource pack.

| Nama Item | Item Dasar MC | Custom Model Data | Efek Mekanis (Logic) |
| :--- | :--- | :--- | :--- |
| Shotgun | BOW / CROSSBOW | 10001 | Alat utama. Klik Kanan = Tembak diri sendiri. Klik Kiri = Buka GUI target lawan. |
| Kaca Pembesar | SPYGLASS | 10002 | Mengirim pesan private ke pengguna tentang jenis peluru saat ini (Live / Blank). |
| Rokok | PAPER | 10003 | Menambah +1 HP (tidak bisa melebihi batas Max HP). |
| Bir | HONEY_BOTTLE | 10004 | Mengeluarkan (eject) peluru saat ini tanpa menembak. Jenis peluru diumumkan di chat. |
| Borgol | IRON_INGOT | 10005 | Target yang diborgol akan di-skip gilirannya sebanyak 1 kali saat putaran tiba di dia. |
| Gergaji Tangan | IRON_AXE | 10006 | Mengubah damage peluru berikutnya menjadi 2x lipat (hanya berlaku jika peluru berikutnya Live). |

---

## 5. Party System & Queue Management
Game diinisiasi menggunakan sistem Party agar bisa menampung hingga 10 orang teman sekaligus:

* /br party create -> Membuat party baru (Pembuat otomatis jadi Ketua).
* /br party invite <nama> -> Mengundang pemain lain ke party.
* /br party accept -> Menerima undangan.
* /br party start -> (Hanya Ketua) Jika jumlah anggota party pas atau kurang dari 10, game dimulai. Semua anggota party langsung dimasukkan ke dalam antrean meja game.
* /br play ai / /br solo -> Fitur cadangan jika pemain ingin main sendiri melawan Bot/NPC Dealer dengan kecerdasan logika analisis item.

---

## 6. Instant Arena Management (Auto-Paste & Cleanup)
Sistem auto-generate arena agar admin tidak lelah membangun manual:
1. Plugin harus mendukung fitur Bukkit Structure API atau WorldEdit Schematic. Admin cukup membuat 1 template meja dan kursi di area tersembunyi, lalu disave dengan nama "buckshot_meja".
2. Saat "/br party start" diketik, plugin otomatis meng-cloning template arena tersebut secara instan ke koordinat kosong yang aman (misal di langit dunia khusus).
3. Seluruh pemain langsung diteleportasi ke kursi masing-masing di arena baru tersebut.
4. Saat game selesai (tersisa 1 pemenang), seluruh pemain diteleportasi balik ke posisi semula, inventory dikembalikan ke semula, dan struktur arena instan tersebut otomatis dihapus/dibersihkan dari world agar tidak membebani server.

---

## 7. UI / Display & Audio Feedback
* Bossbar / Actionbar: Menampilkan status HP semua pemain secara real-time (Contoh: [PemainA: ++] [PemainB: +X] [PemainC: ++]).
* Title Text: Saat giliran berpindah, kirim Title besar ke pemain yang aktif: "GILIRAN KAMU!", dan ke pemain lain: "Giliran [Nama_Pemain]".
* Audio Effect: 
  * Peluru Live -> Suara 'entity.generic.explode' (pitch rendah) + partikel asap tebal.
  * Peluru Blank -> Suara 'block.wooden_button.click_on'.

---

## 8. Technical Architecture Instructions for Coding AI
*Instruksi khusus untuk arsitektur pemrograman AI:*
1. Gunakan 'HashMap<UUID, BuckshotGame>' untuk melacak game yang sedang aktif di server.
2. Gunakan 'LinkedList<Boolean>' untuk selongsong peluru shotgun (true = Live, false = Blank). Gunakan '.poll()' untuk mengambil peluru terdepan.
3. Gunakan 'InventoryClickEvent' dengan filter ketat agar pemain tidak bisa memindahkan, membuang, atau mencuri item game dari inventory khusus mereka.
4. Buat objek 'BuckshotPlayer' untuk menyimpan data 'UUID', 'HP', 'StatusBorgol (boolean)', dan 'IndexKursi (int)'.
5. Gunakan 'BukkitRunnable' untuk sistem countdown 30 detik per giliran. Jika waktu habis, paksa tembak peluru ke arah acak atau otomatis ganti giliran ke pemain berikutnya.