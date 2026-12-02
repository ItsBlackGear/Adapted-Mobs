package com.cf28.adaptedmobs.common;

import com.blackgear.platform.core.util.config.ConfigBuilder;

public class ServerConfig {
    public final ConfigBuilder.ConfigValue<Integer> sporalSporeCooldown;
    public final ConfigBuilder.ConfigValue<Integer> sporalSporeCooldownVariance;
    public final ConfigBuilder.ConfigValue<Integer> sporalRetreatDuration;
    public final ConfigBuilder.ConfigValue<Integer> sporalBloomParticleChance;
    public final ConfigBuilder.ConfigValue<Integer> sporalSmokeParticleChance;
    public final ConfigBuilder.ConfigValue<Integer> sporeCloudDuration;

    public ServerConfig(ConfigBuilder builder) {
        builder.push("Sporal");
        this.sporalSporeCooldown = builder.comment("Minimum ticks between a Sporal's spore clouds")
                .defineInRange("Sporal Spore Cooldown", 160, 0, 6000);
        this.sporalSporeCooldownVariance = builder.comment("Random extra ticks (up to this amount) added to each spore cooldown")
                .defineInRange("Sporal Spore Cooldown Variance", 60, 0, 6000);
        this.sporalRetreatDuration = builder.comment("Ticks a Sporal spends backing away from the mobs it just buffed. 0 disables the retreat")
                .defineInRange("Sporal Retreat Duration", 20, 0, 1200);
        this.sporalBloomParticleChance = builder.comment("A Sporal emits a spore particle on average once every this many ticks")
                .defineInRange("Sporal Bloom Particle Chance", 12, 1, 1000);
        this.sporalSmokeParticleChance = builder.comment("A Sporal emits a transparent spore puff on average once every this many ticks")
                .defineInRange("Sporal Smoke Particle Chance", 70, 1, 1000);
        this.sporeCloudDuration = builder.comment("Ticks a Sporal's spore cloud lasts")
                .defineInRange("Spore Cloud Duration", 150, 1, 1200);
        builder.pop();
    }
}
