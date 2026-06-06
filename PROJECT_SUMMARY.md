# Buckshot Roulette Plugin - Project Summary

## ✅ Created Files

### Core Plugin
- [pom.xml](pom.xml) - Maven configuration for Minecraft 1.21.11
- [plugin.yml](src/main/resources/plugin.yml) - Plugin metadata
- [config.yml](src/main/resources/config.yml) - Configuration file
- [BuckshotRoulette.java](src/main/java/com/buckshot/BuckshotRoulette.java) - Main plugin class

### Game Logic
- [BuckshotGame.java](src/main/java/com/buckshot/game/BuckshotGame.java) - Core game engine
- [BuckshotPlayer.java](src/main/java/com/buckshot/game/BuckshotPlayer.java) - Player data model
- [GameManager.java](src/main/java/com/buckshot/game/GameManager.java) - Game management

### GUI System
- [TargetGUI.java](src/main/java/com/buckshot/gui/TargetGUI.java) - Target selection GUI

### Listeners
- [InteractListener.java](src/main/java/com/buckshot/listeners/InteractListener.java) - Item interactions
- [GUIListener.java](src/main/java/com/buckshot/listeners/GUIListener.java) - GUI click handling
- [MoveListener.java](src/main/java/com/buckshot/listeners/MoveListener.java) - Prevent player movement
- [DeathListener.java](src/main/java/com/buckshot/listeners/DeathListener.java) - Death handling

### Commands
- [MainCommand.java](src/main/java/com/buckshot/commands/MainCommand.java) - All game commands

### Utilities
- [ArenaManager.java](src/main/java/com/buckshot/utils/ArenaManager.java) - Arena generation
- [BossBarManager.java](src/main/java/com/buckshot/utils/BossBarManager.java) - BossBar handling
- [ActionBarManager.java](src/main/java/com/buckshot/utils/ActionBarManager.java) - ActionBar messages
- [ItemBuilder.java](src/main/java/com/buckshot/utils/ItemBuilder.java) - Item creation helper
- [ConfigManager.java](src/main/java/com/buckshot/utils/ConfigManager.java) - Configuration management

### Documentation
- [README.md](README.md) - Project documentation
- [flow.md](flow.md) - Original game design document

## 🎮 Features Implemented

### Commands
| Command | Description |
|---------|-------------|
| `/br help` | Help menu |
| `/br play` | Join game (solo/queue) |
| `/br party create` | Create new party |
| `/br party invite <player>` | Invite player |
| `/br party accept` | Accept invitation |
| `/br party start` | Start game (leader only) |
| `/br party kick <player>` | Kick player (leader only) |
| `/br party leave` | Leave party |
| `/br party info` | Party information |
| `/br leave` | Exit game |
| `/br status` | Game status |
| `/br info` | Plugin info |

### Game Mechanics
- ✅ 10-player turn-based system
- ✅ Clockwise rotation
- ✅ Live/Blank bullet system
- ✅ Auto-reload when empty
- ✅ 30-second turn timer
- ✅ Handcuff skip system
- ✅ Magnifying glass (peek next bullet)
- ✅ Cigarette (+1 HP)
- ✅ Beer (eject bullet)
- ✅ Handsaw (2x damage)
- ✅ Target selection GUI
- ✅ Auto-proceed always allow

### Visual/Audio
- ✅ Title notifications
- ✅ BossBar with game status
- ✅ ActionBar with real-time info
- ✅ Particle effects
- ✅ Sound effects for Live/Blank

## 🔧 Build Instructions

```bash
# Install Maven (if not installed)
# Download from https://maven.apache.org/download.cgi

# Build the plugin
cd d:/codingan/buckshot-new
mvn clean package

# The JAR file will be in target/BuckshotRoulette-1.0.0.jar
```

## 📋 Configuration

Key setting in `config.yml`:
```yaml
game:
  auto-proceed-always-allow: true  # Bypass all confirmations
```

## 🎯 Custom Model Data

| Item | CMD | Base Material |
|------|-----|---------------|
| Shotgun | 10001 | CROSSBOW |
| Magnifying Glass | 10002 | SPYGLASS |
| Cigarette | 10003 | PAPER |
| Beer | 10004 | HONEY_BOTTLE |
| Handcuffs | 10005 | IRON_INGOT |
| Handsaw | 10006 | IRON_AXE |

## 📦 Dependencies

- Paper API 1.21.4-R0.1-SNAPSHOT
- Java 21
- Minecraft 1.21.x (tested for 1.21.11)