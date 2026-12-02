package com.cf28.adaptedmobs.client.config;

import com.blackgear.platform.core.util.config.ConfigBuilder;
import com.cf28.adaptedmobs.common.CommonConfig;
import com.cf28.adaptedmobs.common.ServerConfig;
import com.cf28.adaptedmobs.common.integrations.TolerableCreepersCompat;
import com.cf28.adaptedmobs.core.AdaptedMobs;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class AMConfigScreen {
    public static Screen create(Screen parent) {
        CommonConfig config = AdaptedMobs.CONFIG;
        List<ConfigBuilder.ConfigValue<?>> values = new ArrayList<>();

        YetAnotherConfigLib.Builder builder = YetAnotherConfigLib.createBuilder()
                .title(Component.translatable("config.adaptedmobs.title"))
                .save(() -> values.forEach(ConfigBuilder.ConfigValue::save));

        ConfigCategory general = ConfigCategory.createBuilder()
                .name(Component.translatable("config.adaptedmobs.category.general"))
                .option(boolOption(values, "enable_mystery_eggs", !TolerableCreepersCompat.isLoaded(), config.enableMysteryEggs))
                .option(doubleOption(values, "ancient_city_mask_rarity", 0.15, 0.0, 1.0, 0.01, config.ancientCityMaskRarity))
                .build();

        ConfigCategory festiveCreeper = ConfigCategory.createBuilder()
                .name(Component.translatable("config.adaptedmobs.category.festive_creeper"))
                .option(boolOption(values, "spawn_festive_creepers", true, config.spawnFestiveCreepers))
                .option(intOption(values, "festive_creeper_spawn_weight", 18, 0, 100, config.festiveCreeperSpawnWeight))
                .option(intOption(values, "festive_creeper_extra_spawn_weight", 40, 0, 100, config.festiveCreeperExtraSpawnWeight))
                .option(boolOption(values, "prevent_festive_creeper_block_damage", true, config.preventFestiveCreeperBlockDamage))
                .option(intOption(values, "festive_spore_count_day_base", 1, 0, 100, config.festiveSporeCountDayBase))
                .option(intOption(values, "festive_spore_count_day_random", 2, 0, 100, config.festiveSporeCountDayRandom))
                .option(intOption(values, "festive_spore_count_night_base", 3, 0, 100, config.festiveSporeCountNightBase))
                .option(intOption(values, "festive_spore_count_night_random", 4, 0, 100, config.festiveSporeCountNightRandom))
                .build();

        ConfigCategory rocketCreeper = ConfigCategory.createBuilder()
                .name(Component.translatable("config.adaptedmobs.category.rocket_creeper"))
                .option(boolOption(values, "spawn_rocket_creepers", true, config.spawnRocketCreepers))
                .option(intOption(values, "rocket_creeper_spawn_weight", 25, 0, 100, config.rocketCreeperSpawnWeight))
                .option(intOption(values, "rocket_creeper_extra_spawn_weight", 50, 0, 100, config.rocketCreeperExtraSpawnWeight))
                .option(boolOption(values, "prevent_rocket_creeper_block_damage", true, config.preventRocketCreeperBlockDamage))
                .option(intOption(values, "rocket_spore_count_day_base", 1, 0, 100, config.rocketSporeCountDayBase))
                .option(intOption(values, "rocket_spore_count_day_random", 2, 0, 100, config.rocketSporeCountDayRandom))
                .option(intOption(values, "rocket_spore_count_night_base", 3, 0, 100, config.rocketSporeCountNightBase))
                .option(intOption(values, "rocket_spore_count_night_random", 4, 0, 100, config.rocketSporeCountNightRandom))
                .build();

        ConfigCategory.Builder sporalBuilder = ConfigCategory.createBuilder()
                .name(Component.translatable("config.adaptedmobs.category.sporal"))
                .option(boolOption(values, "spawn_sporals", true, config.spawnSporals))
                .option(intOption(values, "sporal_spawn_weight", 30, 0, 100, config.sporalSpawnWeight));

        if (Minecraft.getInstance().hasSingleplayerServer()) {
            ServerConfig server = AdaptedMobs.SERVER_CONFIG;
            sporalBuilder.option(intOption(values, "sporal_spore_cooldown", 160, 0, 6000, server.sporalSporeCooldown))
                    .option(intOption(values, "sporal_spore_cooldown_variance", 60, 0, 6000, server.sporalSporeCooldownVariance))
                    .option(intOption(values, "sporal_retreat_duration", 20, 0, 1200, server.sporalRetreatDuration))
                    .option(intOption(values, "sporal_bloom_particle_chance", 12, 1, 1000, server.sporalBloomParticleChance))
                    .option(intOption(values, "sporal_smoke_particle_chance", 70, 1, 1000, server.sporalSmokeParticleChance))
                    .option(intOption(values, "spore_cloud_duration", 150, 1, 1200, server.sporeCloudDuration));
        }
        ConfigCategory sporal = sporalBuilder.build();

        ConfigCategory harpy = ConfigCategory.createBuilder()
                .name(Component.translatable("config.adaptedmobs.category.harpy"))
                .option(boolOption(values, "spawn_harpies", true, config.spawnHarpies))
                .option(intOption(values, "harpy_spawn_weight", 15, 0, 100, config.harpySpawnWeight))
                .option(intOption(values, "harpy_minimum_spawn_y", 135, -64, 320, config.harpyMinimumSpawnY))
                .option(intOption(values, "max_natural_harpy_count", 10, 0, 200, config.maxNaturalHarpies))
                .build();

        ConfigCategory entombed = ConfigCategory.createBuilder()
                .name(Component.translatable("config.adaptedmobs.category.entombed"))
                .option(boolOption(values, "spawn_entombed", true, config.spawnEntombed))
                .option(intOption(values, "entombed_spawn_weight", 30, 0, 100, config.entombedSpawnWeight))
                .option(intOption(values, "entombed_maximum_spawn_y", 0, -64, 320, config.entombedMaximumSpawnY))
                .build();

        return builder.category(general)
                .category(festiveCreeper)
                .category(rocketCreeper)
                .category(sporal)
                .category(harpy)
                .category(entombed)
                .build()
                .generateScreen(parent);
    }

    private static Option<Boolean> boolOption(List<ConfigBuilder.ConfigValue<?>> values, String name, boolean defaultValue, ConfigBuilder.ConfigValue<Boolean> value) {
        values.add(value);
        return Option.<Boolean>createBuilder()
                .name(Component.translatable("config.adaptedmobs.option." + name))
                .description(OptionDescription.of(Component.translatable("config.adaptedmobs.option." + name + ".description")))
                .binding(defaultValue, value::get, value::set)
                .controller(TickBoxControllerBuilder::create)
                .build();
    }

    private static Option<Integer> intOption(List<ConfigBuilder.ConfigValue<?>> values, String name, int defaultValue, int min, int max, ConfigBuilder.ConfigValue<Integer> value) {
        values.add(value);
        return Option.<Integer>createBuilder()
                .name(Component.translatable("config.adaptedmobs.option." + name))
                .description(OptionDescription.of(Component.translatable("config.adaptedmobs.option." + name + ".description")))
                .binding(defaultValue, value::get, value::set)
                .controller(option -> IntegerSliderControllerBuilder.create(option).range(min, max).step(1))
                .build();
    }

    private static Option<Double> doubleOption(List<ConfigBuilder.ConfigValue<?>> values, String name, double defaultValue, double min, double max, double step, ConfigBuilder.ConfigValue<Double> value) {
        values.add(value);
        return Option.<Double>createBuilder()
                .name(Component.translatable("config.adaptedmobs.option." + name))
                .description(OptionDescription.of(Component.translatable("config.adaptedmobs.option." + name + ".description")))
                .binding(defaultValue, value::get, value::set)
                .controller(option -> DoubleSliderControllerBuilder.create(option).range(min, max).step(step))
                .build();
    }
}
