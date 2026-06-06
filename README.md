# Buckshot Roulette Plugin

Plugin Minecraft Spigot/Paper untuk game Buckshot Roulette mode 10 Player Free-For-All.

## 🎮 Fitur

### Sistem Game
- **10 Pemain** dalam satu meja
- **Turn-based** clockwise system
- **Shotgun** dengan peluru Live (mati) dan Blank (selamat)
- **Auto-reload** ketika peluru habis
- **Timer** 30 detik per giliran

### Item Game
| Item | Custom Model Data | Fungsi |
|------|-------------------|--------|
| 🔫 Shotgun (CROSSBOW) | 10001 | Tembak diri (Kanan) / Pilih Target (Kiri) |
| 🔍 Kaca Pembesar (SPYGLASS) | 10002 | Lihat peluru berikutnya |
| 🚬 Rokok (PAPER) | 10003 | +1 HP |
| 🍺 Bir (HONEY_BOTTLE) | 10004 | Eject peluru saat ini |
| 🔗 Borgol (IRON_INGOT) | 10005 | Skip 1 giliran target |
| 🪚 Gergaji (IRON_AXE) | 10006 | Damage +2x |

### Sistem Party
- `/br party create` - Buat party baru
- `/br party invite <player>` - Undang pemain
- `/br party accept` - Terima undangan
- `/br party start` - Mulai game (Ketua)
- `/br party kick <player>` - Kick pemain
- `/br party leave` - Keluar dari party
- `/br party info` - Lihat info party

### Sistem Arena
- Auto-generate arena di langit
- 10 posisi duduk melingkar
- Restore player setelah game selesai

### Feedback Visual & Audio
- **Title notifications** saat giliran berubah
- **BossBar** untuk status game
- **ActionBar** untuk info real-time
- **Particle effects** untuk setiap aksi
- **Sound effects** berbeda untuk Live/Blank

## 📋 Perintah

| Perintah | Deskripsi |
|----------|-----------|
| `/br help` | Tampilkan help menu |
| `/br play` | Bergabung ke game |
| `/br party create` | Buat party |
| `/br party invite <player>` | Undang pemain |
| `/br party accept` | Terima undangan |
| `/br party start` | Mulai game |
| `/br leave` | Keluar dari game |
| `/br status` | Lihat status game |
| `/br info` | Info plugin |

## 🔧 Requirement

- **Minecraft**: 1.21.x (1.21.11)
- **Java**: 21
- **Server**: Spigot / Paper

## 📦 Build

```bash
mvn clean package
```

## 🎯 Mekanik Game

1. **Game Start**: 1 pemain dipilih secara acak untuk mulai
2. **Giliran Player**:
   - Klik Kanan Shotgun → Tembak diri sendiri
     - Blank → Dapat giliran lagi
     - Live → -1 HP, giliran berpindah
   - Klik Kiri Shotgun → Buka GUI pilih target
     - Blank → Target aman, giliran berpindah
     - Live → Target -1 HP (atau -2 dengan Gergaji)
3. **Clockwise Rotation**: Giliran bergerak searah jarum jam
4. **Skip System**: Pemain mati atau diborgol di-skip
5. **Win Condition**: Tersisa 1 pemain

## 🎨 Custom Model Data

Item game menggunakan Custom Model Data untuk integrasi dengan resource pack:
- `10001` - Shotgun
- `10002` - Kaca Pembesar
- `10003` - Rokok
- `10004` - Bir
- `10005` - Borgol
- `10006` - Gergaji Tangan

## 📁 Struktur Project

```
src/main/java/com/buckshot/
├── BuckshotRoulette.java      # Main plugin class
├── commands/
│   └── MainCommand.java      # Command handler
├── game/
│   ├── BuckshotGame.java     # Game logic
│   ├── BuckshotPlayer.java   # Player data
│   └── GameManager.java      # Game management
├── gui/
│   └── TargetGUI.java        # Target selection GUI
├── listeners/
│   ├── InteractListener.java # Item interaction
│   ├── GUIListener.java     # GUI click handling
│   ├── MoveListener.java    # Prevent movement
│   └── DeathListener.java   # Handle death
└── utils/
    ├── ArenaManager.java    # Arena generation
    ├── BossBarManager.java  # BossBar handling
    ├── ActionBarManager.java # ActionBar sending
    └── ItemBuilder.java     # Item creation helper
```

## ⚙️ Konfigurasi

Plugin ini auto-configure. Untuk customisasi lebih lanjut, edit config.yml (jika diperlukan).

## 📜 License

This project is for educational purposes.