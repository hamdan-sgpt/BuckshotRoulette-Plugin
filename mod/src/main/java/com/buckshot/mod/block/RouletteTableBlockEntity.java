package com.buckshot.mod.block;

import com.buckshot.mod.network.BuckshotNetwork;
import com.buckshot.mod.network.packet.SyncTableItemsPacket;
import com.buckshot.mod.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import net.minecraft.world.phys.AABB;

import java.util.*;

public class RouletteTableBlockEntity extends BlockEntity implements GeoBlockEntity {
    // 10 seat tray coordinates relative to table center (0.5, 0.5)
    // Derived from roulette_table.geo.json bone 'player_trays_10_seats'
    public static final double[][] SEAT_OFFSETS = {
        // Seat 0..3: North side (X = -26, -9, +9, +26; Z = -13 in Blockbench units -> / 16.0)
        { -1.625, -0.8125, 180.0 },
        { -0.5625, -0.8125, 180.0 },
        {  0.5625, -0.8125, 180.0 },
        {  1.625, -0.8125, 180.0 },
        // Seat 4: East side (X = +30, Z = 0)
        {  1.875,  0.0,    -90.0 },
        // Seat 5..8: South side (X = +26, +9, -9, -26; Z = +13)
        {  1.625,  0.8125,   0.0 },
        {  0.5625,  0.8125,   0.0 },
        { -0.5625,  0.8125,   0.0 },
        { -1.625,  0.8125,   0.0 },
        // Seat 9: West side (X = -30, Z = 0)
        { -1.875,  0.0,     90.0 }
    };

    private static final Set<RouletteTableBlockEntity> ACTIVE_TABLES = Collections.newSetFromMap(new WeakHashMap<>());

    public static Collection<RouletteTableBlockEntity> getActiveTables() {
        return ACTIVE_TABLES;
    }

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    // 10 Seats, up to 4 items per seat tray = 40 item slots
    private final NonNullList<ItemStack> trayItems = NonNullList.withSize(40, ItemStack.EMPTY);
    private ItemStack centerShotgun = ItemStack.EMPTY;
    private int dispenseAnimationTimer = 0;

    // Match configuration
    private int itemsPerRound = 2;
    private int startingHp = 3;
    private int maxRounds = 3;
    private boolean allowSolo = true;

    public RouletteTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROULETTE_TABLE.get(), pos, state);
        ACTIVE_TABLES.add(this);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        ACTIVE_TABLES.remove(this);
    }

    public void setConfig(int itemsPerRound, int startingHp, int maxRounds, boolean allowSolo) {
        this.itemsPerRound = Math.max(1, Math.min(4, itemsPerRound));
        this.startingHp = Math.max(1, Math.min(6, startingHp));
        this.maxRounds = Math.max(1, Math.min(5, maxRounds));
        this.allowSolo = allowSolo;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public int getItemsPerRound() { return itemsPerRound; }
    public int getStartingHp() { return startingHp; }
    public int getMaxRounds() { return maxRounds; }
    public boolean isAllowSolo() { return allowSolo; }

    public void syncClientItems(ItemStack shotgun, List<ItemStack> items) {
        this.centerShotgun = shotgun != null ? shotgun.copy() : ItemStack.EMPTY;
        for (int i = 0; i < 40; i++) {
            if (items != null && i < items.size() && items.get(i) != null) {
                this.trayItems.set(i, items.get(i).copy());
            } else {
                this.trayItems.set(i, ItemStack.EMPTY);
            }
        }
        setChanged();
    }

    private void broadcastSync() {
        if (level != null && !level.isClientSide) {
            BuckshotNetwork.sendToAllAround(new SyncTableItemsPacket(worldPosition, centerShotgun, trayItems), level, worldPosition, 48.0);
        }
    }

    public void setSeatItems(int seatIndex, List<ItemStack> items) {
        if (seatIndex < 0 || seatIndex >= 10) return;
        int offset = seatIndex * 4;
        for (int i = 0; i < 4; i++) {
            if (i < items.size()) {
                trayItems.set(offset + i, items.get(i).copy());
            } else {
                trayItems.set(offset + i, ItemStack.EMPTY);
            }
        }
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            broadcastSync();
        }
    }

    public ItemStack getSeatItem(int seatIndex, int slotIndex) {
        if (seatIndex < 0 || seatIndex >= 10 || slotIndex < 0 || slotIndex >= 4) return ItemStack.EMPTY;
        return trayItems.get(seatIndex * 4 + slotIndex);
    }

    public void removeSeatItem(int seatIndex, int slotIndex) {
        if (seatIndex < 0 || seatIndex >= 10 || slotIndex < 0 || slotIndex >= 4) return;
        trayItems.set(seatIndex * 4 + slotIndex, ItemStack.EMPTY);
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            broadcastSync();
        }
    }

    public void triggerDispenseAnimation() {
        this.dispenseAnimationTimer = 40; // 2 seconds
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public boolean isDispensing() {
        return dispenseAnimationTimer > 0;
    }

    public void tickClient() {
        if (dispenseAnimationTimer > 0) {
            dispenseAnimationTimer--;
        }
    }

    public void setCenterShotgun(ItemStack shotgun) {
        this.centerShotgun = shotgun != null ? shotgun.copy() : ItemStack.EMPTY;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            broadcastSync();
        }
    }

    public ItemStack getCenterShotgun() {
        return centerShotgun;
    }

    public NonNullList<ItemStack> getTrayItems() {
        return trayItems;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // Table static or subtle ambience controller
        controllers.add(new AnimationController<>(this, "controller", 0, state -> state.setAndContinue(RawAnimation.begin())));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ContainerHelper.loadAllItems(tag, trayItems);
        if (tag.contains("CenterShotgun")) {
            centerShotgun = ItemStack.of(tag.getCompound("CenterShotgun"));
        } else {
            centerShotgun = ItemStack.EMPTY;
        }
        dispenseAnimationTimer = tag.getInt("DispenseTimer");
        if (tag.contains("ItemsPerRound")) itemsPerRound = tag.getInt("ItemsPerRound");
        if (tag.contains("StartingHp")) startingHp = tag.getInt("StartingHp");
        if (tag.contains("MaxRounds")) maxRounds = tag.getInt("MaxRounds");
        if (tag.contains("AllowSolo")) allowSolo = tag.getBoolean("AllowSolo");
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, trayItems);
        if (!centerShotgun.isEmpty()) {
            CompoundTag gunTag = new CompoundTag();
            centerShotgun.save(gunTag);
            tag.put("CenterShotgun", gunTag);
        }
        tag.putInt("DispenseTimer", dispenseAnimationTimer);
        tag.putInt("ItemsPerRound", itemsPerRound);
        tag.putInt("StartingHp", startingHp);
        tag.putInt("MaxRounds", maxRounds);
        tag.putBoolean("AllowSolo", allowSolo);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag);
        return tag;
    }

    @Override
    public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt) {
        if (pkt.getTag() != null) {
            load(pkt.getTag());
        }
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        load(tag);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(3.5, 2.0, 3.5);
    }
}
