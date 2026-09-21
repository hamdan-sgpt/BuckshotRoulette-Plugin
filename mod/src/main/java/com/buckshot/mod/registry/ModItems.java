package com.buckshot.mod.registry;

import com.buckshot.mod.BuckshotMod;
import com.buckshot.mod.item.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, BuckshotMod.MOD_ID);

    // Primary Weapon
    public static final RegistryObject<Item> SHOTGUN = ITEMS.register("shotgun",
            () -> new ShotgunItem(new Item.Properties().stacksTo(1)));

    // Usable Items
    public static final RegistryObject<Item> MAGNIFYING_GLASS = ITEMS.register("magnifying_glass",
            () -> new MagnifyingGlassItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> CIGARETTE = ITEMS.register("cigarette",
            () -> new CigaretteItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> BEER = ITEMS.register("beer",
            () -> new BeerItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> HANDCUFFS = ITEMS.register("handcuffs",
            () -> new HandcuffsItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> HANDSAW = ITEMS.register("handsaw",
            () -> new HandsawItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> BURNER_PHONE = ITEMS.register("burner_phone",
            () -> new BurnerPhoneItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> INVERTER = ITEMS.register("inverter",
            () -> new InverterItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> ADRENALINE = ITEMS.register("adrenaline",
            () -> new AdrenalineItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> EXPIRED_MEDICINE = ITEMS.register("expired_medicine",
            () -> new ExpiredMedicineItem(new Item.Properties().stacksTo(16)));

    // Block Items
    public static final RegistryObject<Item> ROULETTE_TABLE = ITEMS.register("roulette_table",
            () -> new BlockItem(ModBlocks.ROULETTE_TABLE.get(), new Item.Properties()));

    public static final RegistryObject<Item> BRIEFCASE = ITEMS.register("briefcase",
            () -> new BlockItem(ModBlocks.BRIEFCASE.get(), new Item.Properties()));
}
