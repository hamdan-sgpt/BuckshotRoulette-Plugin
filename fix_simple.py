import os
import re

base_dir = r"d:\codingan\buckshot-new - Copy\src\main\java\com\buckshot"

# 1. BuckshotPlayer.java
bp_path = os.path.join(base_dir, "game", "BuckshotPlayer.java")
with open(bp_path, 'r', encoding='utf-8') as f:
    bp_code = f.read()

if "knownNextBullet" not in bp_code:
    bp_code = bp_code.replace("private boolean hasSaw;", "private boolean hasSaw;\n    private Boolean knownNextBullet;")
    bp_code = bp_code.replace("this.hasSaw = false;", "this.hasSaw = false;\n        this.knownNextBullet = null;")
    bp_code = bp_code.replace("public void setHasSaw(boolean hasSaw) { this.hasSaw = hasSaw; }", "public void setHasSaw(boolean hasSaw) { this.hasSaw = hasSaw; }\n    public Boolean getKnownNextBullet() { return knownNextBullet; }\n    public void setKnownNextBullet(Boolean known) { this.knownNextBullet = known; }")
    with open(bp_path, 'w', encoding='utf-8') as f:
        f.write(bp_code)

# 2. GUIListener.java
gl_path = os.path.join(base_dir, "listeners", "GUIListener.java")
with open(gl_path, 'r', encoding='utf-8') as f:
    gl_code = f.read()

if "BuckshotGame.ADRENALINE_MODEL_DATA -> game.useAdrenaline(shooterBp);" not in gl_code:
    gl_code = gl_code.replace(
        "case BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA -> game.useExpiredMedicine(shooterBp);",
        "case BuckshotGame.EXPIRED_MEDICINE_MODEL_DATA -> game.useExpiredMedicine(shooterBp);\n                case BuckshotGame.ADRENALINE_MODEL_DATA -> game.useAdrenaline(shooterBp);"
    )
    with open(gl_path, 'w', encoding='utf-8') as f:
        f.write(gl_code)

# 3. TargetGUI.java
tg_path = os.path.join(base_dir, "gui", "TargetGUI.java")
with open(tg_path, 'r', encoding='utf-8') as f:
    tg_code = f.read()

empty_bullet_check = """        // Check bullets
        if (game.getBullets().isEmpty()) {
            player.sendMessage("§c⚠ Shotgun kosong! Reload dulu!");
            return;
        }"""
if empty_bullet_check in tg_code:
    tg_code = tg_code.replace(empty_bullet_check, "")
    with open(tg_path, 'w', encoding='utf-8') as f:
        f.write(tg_code)

print("Simple changes applied.")
