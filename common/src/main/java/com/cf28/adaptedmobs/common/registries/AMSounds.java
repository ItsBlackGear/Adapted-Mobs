package com.cf28.adaptedmobs.common.registries;

import com.blackgear.platform.core.CoreRegistry;
import com.cf28.adaptedmobs.core.AdaptedMobs;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;

import java.util.function.Supplier;

public class AMSounds {
    public static final CoreRegistry<SoundEvent> REGISTRIES = CoreRegistry.create(Registries.SOUND_EVENT, AdaptedMobs.MOD_ID);

    public static final Supplier<SoundEvent> SPORAL_AMBIENT = register("entity.sporal.ambient");
    public static final Supplier<SoundEvent> SPORAL_HURT = register("entity.sporal.hurt");
    public static final Supplier<SoundEvent> SPORAL_SPEW = register("entity.sporal.spew");

    public static final Supplier<SoundEvent> HARPY_AMBIENT = register("entity.harpy.ambient");
    public static final Supplier<SoundEvent> HARPY_CALL = register("entity.harpy.call");
    public static final Supplier<SoundEvent> HARPY_FRIENDLY = register("entity.harpy.friendly");
    public static final Supplier<SoundEvent> HARPY_WARNING = register("entity.harpy.warning");
    public static final Supplier<SoundEvent> HARPY_CHICK = register("entity.harpy.chick");

    public static final Supplier<SoundEvent> MINER_AMBIENT = register("entity.miner.ambient");
    public static final Supplier<SoundEvent> MINER_ALERT = register("entity.miner.alert");
    public static final Supplier<SoundEvent> MINER_HURT = register("entity.miner.hurt");
    public static final Supplier<SoundEvent> MINER_DEATH = register("entity.miner.death");

    private static Supplier<SoundEvent> register(String name) {
        return REGISTRIES.register(name, () -> SoundEvent.createVariableRangeEvent(AdaptedMobs.resource(name)));
    }
}
