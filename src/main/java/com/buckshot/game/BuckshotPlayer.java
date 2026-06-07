package com.buckshot.game;

import java.util.UUID;
import java.util.List;
import java.util.ArrayList;

public class BuckshotPlayer {

    private final UUID uuid;
    private final String name;
    private boolean isBot;
    private final List<BuckshotGame.ItemType> botItems;
    private int hp;
    private int maxHp;
    private boolean handcuffed;
    private int seatIndex;
    private boolean hasSaw;
    private Boolean knownNextBullet;
    private boolean processingItem;

    public BuckshotPlayer(UUID uuid, String name, int seatIndex) {
        this(uuid, name, seatIndex, false);
    }

    public BuckshotPlayer(UUID uuid, String name, int seatIndex, boolean isBot) {
        this.uuid = uuid;
        this.name = name;
        this.isBot = isBot;
        this.botItems = new ArrayList<>();
        this.seatIndex = seatIndex;
        this.hp = 3;
        this.maxHp = 3;
        this.handcuffed = false;
        this.hasSaw = false;
        this.knownNextBullet = null;
        this.processingItem = false;
    }

    public BuckshotPlayer(UUID uuid, int seatIndex) {
        this(uuid, "Player", seatIndex, false);
    }

    public UUID getUuid() { return uuid; }
    public String getName() { return name; }
    public boolean isBot() { return isBot; }
    public void setBot(boolean isBot) { this.isBot = isBot; }
    public List<BuckshotGame.ItemType> getBotItems() { return botItems; }
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }
    public int getMaxHp() { return maxHp; }
    public void setMaxHp(int maxHp) { this.maxHp = maxHp; }
    public boolean isHandcuffed() { return handcuffed; }
    public void setHandcuffed(boolean handcuffed) { this.handcuffed = handcuffed; }
    public int getSeatIndex() { return seatIndex; }
    public boolean hasSaw() { return hasSaw; }
    public void setHasSaw(boolean hasSaw) { this.hasSaw = hasSaw; }
    public Boolean getKnownNextBullet() { return knownNextBullet; }
    public void setKnownNextBullet(Boolean known) { this.knownNextBullet = known; }

    public void heal(int amount) {
        this.hp = Math.min(maxHp, this.hp + amount);
    }

    public void damage(int amount) {
        this.hp = Math.max(0, this.hp - amount);
    }

    public boolean isDead() {
        return hp <= 0;
    }

    private int knownBulletIndex = -1;
    private Boolean knownBulletValue = null;

    public int getKnownBulletIndex() { return knownBulletIndex; }
    public void setKnownBulletIndex(int index) { this.knownBulletIndex = index; }
    public Boolean getKnownBulletValue() { return knownBulletValue; }
    public void setKnownBulletValue(Boolean value) { this.knownBulletValue = value; }

    public void decrementKnownBulletIndex() {
        if (knownBulletIndex > 0) {
            knownBulletIndex--;
            if (knownBulletIndex == 0) {
                knownNextBullet = knownBulletValue;
                knownBulletIndex = -1;
                knownBulletValue = null;
            }
        } else if (knownBulletIndex == 0) {
            knownBulletIndex = -1;
            knownBulletValue = null;
            knownNextBullet = null;
        }
    }

    public void clearKnownBullet() {
        knownBulletIndex = -1;
        knownBulletValue = null;
        knownNextBullet = null;
    }

    public boolean isProcessingItem() {
        return processingItem;
    }

    public void setProcessingItem(boolean processingItem) {
        this.processingItem = processingItem;
    }
}