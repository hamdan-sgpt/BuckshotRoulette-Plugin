import os
import re

path = r"d:\codingan\buckshot-new - Copy\src\main\java\com\buckshot\game\BuckshotGame.java"

with open(path, 'r', encoding='utf-8') as f:
    code = f.read()

# 1. Remove hasInverter declarations
code = re.sub(r'\s*private final Map<UUID, Boolean> hasInverter;', '', code)
code = re.sub(r'\s*this\.hasInverter = new HashMap<>\(\);', '', code)
code = re.sub(r'\s*this\.hasInverter\.put\([^;]+;', '', code)

# 2. botKnownNextBullet -> knownNextBullet
code = re.sub(r'\s*private Boolean botKnownNextBullet = null;', '', code)
code = code.replace("botKnownNextBullet = nextBullet;", "bp.setKnownNextBullet(nextBullet);")

code = code.replace("""        if (botKnownNextBullet != null) {
            botKnownNextBullet = !botKnownNextBullet;
        }""", """        for (BuckshotPlayer p : players) {
            if (p.getKnownNextBullet() != null) {
                p.setKnownNextBullet(!p.getKnownNextBullet());
            }
        }""")

code = code.replace("if (botKnownNextBullet != null) return botKnownNextBullet;", "if (bot.getKnownNextBullet() != null) return bot.getKnownNextBullet();")

reset_knowledge = """        for (BuckshotPlayer p : players) {
            p.setKnownNextBullet(null);
        }"""
code = code.replace("botKnownNextBullet = null;", reset_knowledge)

# 3. Remove hasInverter block in shootSelf
has_inverter_self = """        boolean hasInverterActive = hasInverter.getOrDefault(shooter.getUuid(), false);

        // Inverter swaps the action!
        if (hasInverterActive) {
            hasInverter.put(shooter.getUuid(), false);
            broadcastToPlayers("§d🔄 INVERTER! §7Tembakan diri sendiri berpindah ke lawan!");

            // Find random target
            List<BuckshotPlayer> targets = getAlivePlayers().stream()
                .filter(bp -> !bp.getUuid().equals(shooter.getUuid()))
                .collect(Collectors.toList());
            if (!targets.isEmpty()) {
                BuckshotPlayer targetBp = targets.get(new Random().nextInt(targets.size()));
                broadcastToPlayers("§d🔄 §7Inverter mengubah tembakan " + shooter.getName() + " ke " + targetBp.getName() + "!");
                shootTarget(shooter, targetBp);
                return;
            }
        }"""
code = code.replace(has_inverter_self, "")

# 4. Remove hasInverter block in shootTarget
has_inverter_target = """        boolean hasInverterActive = hasInverter.getOrDefault(shooter.getUuid(), false);

        // Inverter swaps self and target
        if (hasInverterActive) {
            broadcastToPlayers("§d🔄 §7Inverter swaps " + shooter.getName() + "'s shot to themselves!");
            shootSelf(shooter);
            return;
        }"""
code = code.replace(has_inverter_target, "")

# 5. Remove inverter text in broadcastHealthStatus
code = code.replace("""String inverter = hasInverter.getOrDefault(bp.getUuid(), false) ? " §d🔄" : "";""", """String inverter = "";""")

# 6. Remove inverter text in startTurn
inverter_start = """        // Check for inverter
        if (hasInverter.getOrDefault(currentBuckshotPlayer.getUuid(), false)) {
            broadcastToPlayers("§d🔄 INVERTER AKTIF! §7(Self ↔ Target)");
        }"""
code = code.replace(inverter_start, "")

# 7. Add useAdrenaline(BuckshotPlayer)
use_ad_str = """    public boolean useAdrenaline(Player player) {"""
new_use_ad = """    public boolean useAdrenaline(BuckshotPlayer bp) {
        if (!bp.isBot()) {
            Player p = Bukkit.getPlayer(bp.getUuid());
            if (p != null) return useAdrenaline(p);
        }
        return false;
    }

    public boolean useAdrenaline(Player player) {"""
if "public boolean useAdrenaline(BuckshotPlayer bp)" not in code:
    code = code.replace(use_ad_str, new_use_ad)

# 8. Add removePlayer
remove_player_str = """    public void removePlayer(Player player) {
        BuckshotPlayer bp = getBuckshotPlayer(player.getUniqueId());
        if (bp == null) return;
        
        // Restore player
        org.bukkit.attribute.AttributeInstance maxHealthAttr = player.getAttribute(org.bukkit.attribute.Attribute.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(20.0);
        }
        Integer originalH = originalHealth.get(player.getUniqueId());
        player.setHealth(originalH != null ? originalH : 20);
        
        ItemStack[] originalInv = originalInventories.get(player.getUniqueId());
        if (originalInv != null) {
            player.getInventory().setContents(originalInv);
        }
        
        Location originalLoc = originalLocations.get(player.getUniqueId());
        if (originalLoc != null) {
            player.teleport(originalLoc);
        }
        
        BuckshotRoulette.getInstance().getGameManager().removePlayerFromGame(player);
        bp.setHp(0); // Mark as dead
        
        broadcastToPlayers("§c" + player.getName() + " §7keluar dari game!");
        
        if (currentPlayer() != null && currentPlayer().getUuid().equals(player.getUniqueId())) {
            stopTurnTimer();
            advanceTurn();
        } else if (getAlivePlayers().size() <= 1) {
            endGame();
        }
    }
"""
if "public void removePlayer(Player player)" not in code:
    code = code.replace("    public UUID getGameId() { return gameId; }", remove_player_str + "\n    public UUID getGameId() { return gameId; }")

with open(path, 'w', encoding='utf-8') as f:
    f.write(code)

print("Game fixes applied.")
