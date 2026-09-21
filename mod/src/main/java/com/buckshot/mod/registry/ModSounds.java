package com.buckshot.mod.registry;

import com.buckshot.mod.BuckshotMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, BuckshotMod.MOD_ID);

    public static final RegistryObject<SoundEvent> SHOTGUN_FIRE = register("shotgun_fire");
    public static final RegistryObject<SoundEvent> SHOTGUN_EMPTY = register("shotgun_empty");
    public static final RegistryObject<SoundEvent> SHOTGUN_PUMP = register("shotgun_pump");
    public static final RegistryObject<SoundEvent> HANDSAW_CUT = register("handsaw_cut");
    public static final RegistryObject<SoundEvent> BEER_DRINK = register("beer_drink");
    public static final RegistryObject<SoundEvent> CIGARETTE_SMOKE = register("cigarette_smoke");
    public static final RegistryObject<SoundEvent> DEFIBRILLATOR_ZAP = register("defibrillator_zap");
    public static final RegistryObject<SoundEvent> HEARTBEAT = register("heartbeat");
    public static final RegistryObject<SoundEvent> CRT_HUM = register("crt_hum");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(BuckshotMod.MOD_ID, name)));
    }
}
