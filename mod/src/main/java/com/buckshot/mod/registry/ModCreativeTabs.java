package com.buckshot.mod.registry;

import com.buckshot.mod.BuckshotMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BuckshotMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> BUCKSHOT_TAB = CREATIVE_TABS.register("buckshot_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.buckshot_tab"))
                    .icon(() -> new ItemStack(ModItems.SHOTGUN.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.SHOTGUN.get());
                        output.accept(ModItems.MAGNIFYING_GLASS.get());
                        output.accept(ModItems.CIGARETTE.get());
                        output.accept(ModItems.BEER.get());
                        output.accept(ModItems.HANDCUFFS.get());
                        output.accept(ModItems.HANDSAW.get());
                        output.accept(ModItems.BURNER_PHONE.get());
                        output.accept(ModItems.INVERTER.get());
                        output.accept(ModItems.ADRENALINE.get());
                        output.accept(ModItems.EXPIRED_MEDICINE.get());
                        output.accept(ModItems.ROULETTE_TABLE.get());
                        output.accept(ModItems.BRIEFCASE.get());
                    })
                    .build());
}
