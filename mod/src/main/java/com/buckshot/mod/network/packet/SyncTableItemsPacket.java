package com.buckshot.mod.network.packet;

import com.buckshot.mod.block.RouletteTableBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class SyncTableItemsPacket {
    private final BlockPos tablePos;
    private final ItemStack centerShotgun;
    private final List<ItemStack> trayItems;

    public SyncTableItemsPacket(BlockPos tablePos, ItemStack centerShotgun, List<ItemStack> trayItems) {
        this.tablePos = tablePos;
        this.centerShotgun = centerShotgun != null ? centerShotgun.copy() : ItemStack.EMPTY;
        this.trayItems = new ArrayList<>();
        if (trayItems != null) {
            for (ItemStack item : trayItems) {
                this.trayItems.add(item != null ? item.copy() : ItemStack.EMPTY);
            }
        }
    }

    public SyncTableItemsPacket(FriendlyByteBuf buf) {
        this.tablePos = buf.readBlockPos();
        this.centerShotgun = buf.readItem();
        int size = buf.readInt();
        this.trayItems = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            this.trayItems.add(buf.readItem());
        }
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(tablePos);
        buf.writeItem(centerShotgun);
        buf.writeInt(trayItems.size());
        for (ItemStack item : trayItems) {
            buf.writeItem(item);
        }
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context ctx = supplier.get();
        ctx.enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.level != null && mc.level.getBlockEntity(tablePos) instanceof RouletteTableBlockEntity te) {
                    te.syncClientItems(centerShotgun, trayItems);
                }
            });
        });
        return true;
    }
}
