package com.cf28.adaptedmobs.fabric.data.client;

import com.cf28.adaptedmobs.common.registries.AMBlocks;
import com.cf28.adaptedmobs.common.registries.AMEntityTypes;
import com.cf28.adaptedmobs.common.registries.AMItems;
import com.cf28.adaptedmobs.common.registries.AMMobEffects;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

public class LangGenerator extends FabricLanguageProvider {
    public LangGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider lookup, TranslationBuilder builder) {
        builder.add(AMEntityTypes.FESTIVE_CREEPER.get(), "Reaper");
        builder.add(AMEntityTypes.ROCKET_CREEPER.get(), "Leaper");
        builder.add(AMEntityTypes.CREEPER.get(), "Creeper");
        builder.add(AMEntityTypes.HARPY.get(), "Harpy");
        builder.add(AMEntityTypes.ENTOMBED.get(), "Entombed");
        builder.add(AMEntityTypes.ABANDONED.get(), "Abandoned");
        builder.add(AMEntityTypes.MINDMOULD.get(), "Mindmould");
        builder.add(AMEntityTypes.SPORAL.get(), "Sporal");
        builder.add(AMEntityTypes.SPORE_CLOUD.get(), "Spore Cloud");

        builder.add(AMItems.FESTIVE_CREEPER_SPAWN_EGG.get(), "Reaper Spawn Egg");
        builder.add(AMItems.ROCKET_CREEPER_SPAWN_EGG.get(), "Leaper Spawn Egg");
        builder.add(AMItems.HARPY_SPAWN_EGG.get(), "Harpy Spawn Egg");
        builder.add(AMItems.ENTOMBED_SPAWN_EGG.get(), "Entombed Spawn Egg");
        builder.add(AMItems.ABANDONED_SPAWN_EGG.get(), "Abandoned Spawn Egg");
        builder.add(AMItems.MINDMOULD_SPAWN_EGG.get(), "Mindmould Spawn Egg");
        builder.add(AMItems.SPORAL_SPAWN_EGG.get(), "Sporal Spawn Egg");

        builder.add(AMItems.ARCHAIC_MASK_ALCHEMIST.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_ARCHITECT.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_BUILDER.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_CLERIC.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_CRANIAL.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_ODDITY.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_SPIRAL.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_TRAVELER.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_WARRIOR.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_WEAVER.get(), "Archaic Mask");
        builder.add(AMItems.ARCHAIC_MASK_UNKNOWN.get(), "Archaic Mask");

        builder.add("item.adaptedmobs.archaic_mask.design.alchemist", "Alchemist");
        builder.add("item.adaptedmobs.archaic_mask.design.architect", "Architect");
        builder.add("item.adaptedmobs.archaic_mask.design.builder", "Builder");
        builder.add("item.adaptedmobs.archaic_mask.design.cleric", "Cleric");
        builder.add("item.adaptedmobs.archaic_mask.design.cranial", "Cranial");
        builder.add("item.adaptedmobs.archaic_mask.design.oddity", "Oddity");
        builder.add("item.adaptedmobs.archaic_mask.design.spiral", "Spiral");
        builder.add("item.adaptedmobs.archaic_mask.design.traveler", "Traveler");
        builder.add("item.adaptedmobs.archaic_mask.design.warrior", "Warrior");
        builder.add("item.adaptedmobs.archaic_mask.design.weaver", "Weaver");
        builder.add("item.adaptedmobs.archaic_mask.design.unknown", "Unknown");

        builder.add(AMBlocks.HARPY_EGG.get(), "Harpy Egg");

        builder.add(AMItems.RED_MYSTERY_EGG.get(), "Red Mystery Egg");
        builder.add(AMItems.BLUE_MYSTERY_EGG.get(), "Blue Mystery Egg");
        builder.add(AMItems.GREEN_MYSTERY_EGG.get(), "Green Mystery Egg");
        builder.add(AMItems.QUICKSILVER.get(), "Quicksilver");

        builder.add(AMBlocks.FESTIVE_CREEPER_HEAD.getFirst().get(), "Reaper Head");
        builder.add(AMBlocks.ROCKET_CREEPER_HEAD.getFirst().get(), "Leaper Head");

        builder.add(AMItems.ROCKET_CREEPER_SPORES.get(), "Leaper Spores");
        builder.add(AMItems.FESTIVE_CREEPER_SPORES.get(), "Reaper Spores");

        builder.add(AMBlocks.ROCKET_SPORE_BARREL.get(), "Leaper Spore Barrel");
        builder.add(AMBlocks.FESTIVE_SPORE_BARREL.get(), "Reaper Spore Barrel");

        builder.add(AMBlocks.POTTED_ROCKET_CREEPER_SPORES_PLANT.get(), "Potted Leaper Spore Flower");
        builder.add(AMBlocks.POTTED_FESTIVE_CREEPER_SPORES_PLANT.get(), "Potted Reaper Spore Flower");

        builder.add(AMEntityTypes.ROCKET_CREEPIE.get(), "Leapie");
        builder.add(AMEntityTypes.FESTIVE_CREEPIE.get(), "Reapie");

        builder.add(AMItems.ROCKET_CREEPIE_SPAWN_EGG.get(), "Leapie Spawn Egg");
        builder.add(AMItems.FESTIVE_CREEPIE_SPAWN_EGG.get(), "Reapie Spawn Egg");

        builder.add(AMMobEffects.SPORE.value(), "Spore");

        builder.add("block.tolerable_creepers.spore_barrel", "Creeper Spore Barrel");
        builder.add("entity.tolerable_creepers.spore_barrel", "Creeper Spore Barrel");

        builder.add("subtitles.adaptedmobs.sporal.ambient", "Sporal chirps");
        builder.add("subtitles.adaptedmobs.sporal.hurt", "Sporal hurts");
        builder.add("subtitles.adaptedmobs.sporal.spew", "Sporal releases spores");
        builder.add("subtitles.adaptedmobs.harpy.ambient", "Harpy chatters");
        builder.add("subtitles.adaptedmobs.harpy.call", "Harpy screeches");
        builder.add("subtitles.adaptedmobs.harpy.friendly", "Harpy coos");
        builder.add("subtitles.adaptedmobs.harpy.warning", "Harpy warns");
        builder.add("subtitles.adaptedmobs.harpy.chick", "Harpy chick chirps");
        builder.add("subtitles.adaptedmobs.miner.ambient", "Miner mutters");
        builder.add("subtitles.adaptedmobs.miner.alert", "Miner shouts");
        builder.add("subtitles.adaptedmobs.miner.hurt", "Miner hurts");
        builder.add("subtitles.adaptedmobs.miner.death", "Miner dies");

        builder.add("config.adaptedmobs.title", "Adapted Mobs");
        builder.add("config.adaptedmobs.category.general", "General");
        builder.add("config.adaptedmobs.category.festive_creeper", "Reaper");
        builder.add("config.adaptedmobs.category.sporal", "Sporal");
        builder.add("config.adaptedmobs.category.rocket_creeper", "Leaper");
        builder.add("config.adaptedmobs.category.harpy", "Harpy");
        builder.add("config.adaptedmobs.category.entombed", "Entombed");

        builder.add("config.adaptedmobs.option.enable_mystery_eggs", "Enable Mystery Eggs");
        builder.add("config.adaptedmobs.option.ancient_city_mask_rarity", "Ancient City Mask Rarity");

        builder.add("config.adaptedmobs.option.spawn_festive_creepers", "Spawn Reapers");
        builder.add("config.adaptedmobs.option.festive_creeper_spawn_weight", "Reaper Spawn Weight");
        builder.add("config.adaptedmobs.option.festive_creeper_extra_spawn_weight", "Reaper Extra Spawn Weight");
        builder.add("config.adaptedmobs.option.prevent_festive_creeper_block_damage", "Prevent Reaper Block Damage");
        builder.add("config.adaptedmobs.option.festive_spore_count_day_base", "Reaper Spore Count Day Base");
        builder.add("config.adaptedmobs.option.festive_spore_count_day_random", "Reaper Spore Count Day Random");
        builder.add("config.adaptedmobs.option.festive_spore_count_night_base", "Reaper Spore Count Night Base");
        builder.add("config.adaptedmobs.option.festive_spore_count_night_random", "Reaper Spore Count Night Random");

        builder.add("config.adaptedmobs.option.spawn_sporals", "Spawn Sporals");
        builder.add("config.adaptedmobs.option.sporal_spawn_weight", "Sporal Spawn Weight");
        builder.add("config.adaptedmobs.option.sporal_spore_cooldown", "Sporal Spore Cooldown");
        builder.add("config.adaptedmobs.option.sporal_spore_cooldown_variance", "Sporal Spore Cooldown Variance");
        builder.add("config.adaptedmobs.option.sporal_retreat_duration", "Sporal Retreat Duration");
        builder.add("config.adaptedmobs.option.sporal_bloom_particle_chance", "Sporal Bloom Particle Chance");
        builder.add("config.adaptedmobs.option.sporal_smoke_particle_chance", "Sporal Smoke Particle Chance");
        builder.add("config.adaptedmobs.option.spore_cloud_duration", "Spore Cloud Duration");

        builder.add("config.adaptedmobs.option.spawn_rocket_creepers", "Spawn Leapers");
        builder.add("config.adaptedmobs.option.rocket_creeper_spawn_weight", "Leaper Spawn Weight");
        builder.add("config.adaptedmobs.option.rocket_creeper_extra_spawn_weight", "Leaper Extra Spawn Weight");
        builder.add("config.adaptedmobs.option.prevent_rocket_creeper_block_damage", "Prevent Leaper Block Damage");
        builder.add("config.adaptedmobs.option.rocket_spore_count_day_base", "Leaper Spore Count Day Base");
        builder.add("config.adaptedmobs.option.rocket_spore_count_day_random", "Leaper Spore Count Day Random");
        builder.add("config.adaptedmobs.option.rocket_spore_count_night_base", "Leaper Spore Count Night Base");
        builder.add("config.adaptedmobs.option.rocket_spore_count_night_random", "Leaper Spore Count Night Random");

        builder.add("config.adaptedmobs.option.spawn_harpies", "Spawn Harpies");
        builder.add("config.adaptedmobs.option.harpy_spawn_weight", "Harpy Spawn Weight");
        builder.add("config.adaptedmobs.option.harpy_minimum_spawn_y", "Harpy Minimum Spawn Y");
        builder.add("config.adaptedmobs.option.max_natural_harpy_count", "Max Natural Harpy Count");

        builder.add("config.adaptedmobs.option.spawn_entombed", "Spawn Entombed");
        builder.add("config.adaptedmobs.option.entombed_spawn_weight", "Entombed Spawn Weight");
        builder.add("config.adaptedmobs.option.entombed_maximum_spawn_y", "Entombed Maximum Spawn Y");

        String desc = ".description";
        builder.add("config.adaptedmobs.option.enable_mystery_eggs" + desc, "Lets creepers drop Mystery Eggs when they die.");
        builder.add("config.adaptedmobs.option.ancient_city_mask_rarity" + desc, "Chance for an Archaic Mask to appear in Ancient City loot chests. 0 disables it, 1 means every chest.");

        builder.add("config.adaptedmobs.option.spawn_festive_creepers" + desc, "Lets Reapers spawn naturally alongside creepers.");
        builder.add("config.adaptedmobs.option.festive_creeper_spawn_weight" + desc, "How common Reapers are compared to other monsters. Higher means more frequent.");
        builder.add("config.adaptedmobs.option.festive_creeper_extra_spawn_weight" + desc, "Spawn weight used instead in jungle biomes, where Reapers are more common.");
        builder.add("config.adaptedmobs.option.prevent_festive_creeper_block_damage" + desc, "Requires Tolerable Creepers. Reaper explosions leave blocks intact and release Festive Creepies instead.");
        builder.add("config.adaptedmobs.option.festive_spore_count_day_base" + desc, "Minimum number of Festive Creepies a Reaper's spore cloud tries to spawn during the day.");
        builder.add("config.adaptedmobs.option.festive_spore_count_day_random" + desc, "Adds a random bonus of 0 up to (but not including) this value to the day count.");
        builder.add("config.adaptedmobs.option.festive_spore_count_night_base" + desc, "Minimum number of Festive Creepies a Reaper's spore cloud tries to spawn at night.");
        builder.add("config.adaptedmobs.option.festive_spore_count_night_random" + desc, "Adds a random bonus of 0 up to (but not including) this value to the night count.");

        builder.add("config.adaptedmobs.option.spawn_sporals" + desc, "Lets Sporals spawn in lush caves, jungles and swamps.");
        builder.add("config.adaptedmobs.option.sporal_spawn_weight" + desc, "How common Sporals are compared to other monsters. Higher means more frequent.");
        builder.add("config.adaptedmobs.option.sporal_spore_cooldown" + desc, "Minimum time in ticks between a Sporal's spore clouds (20 ticks = 1 second). Sporals only chase allies while their cloud is ready.");
        builder.add("config.adaptedmobs.option.sporal_spore_cooldown_variance" + desc, "Adds a random 0 to this many ticks to each cooldown so Sporals don't all release spores in sync.");
        builder.add("config.adaptedmobs.option.sporal_retreat_duration" + desc, "How long in ticks a Sporal backs away from the mobs it just buffed before trailing them again. 0 disables the retreat.");
        builder.add("config.adaptedmobs.option.sporal_bloom_particle_chance" + desc, "A Sporal gives off a spore particle about once every this many ticks. Lower means more particles.");
        builder.add("config.adaptedmobs.option.sporal_smoke_particle_chance" + desc, "A Sporal gives off a transparent spore puff about once every this many ticks. Lower means more puffs.");
        builder.add("config.adaptedmobs.option.spore_cloud_duration" + desc, "How long in ticks a Sporal's spore cloud lingers (20 ticks = 1 second).");

        builder.add("config.adaptedmobs.option.spawn_rocket_creepers" + desc, "Lets Leapers spawn naturally alongside creepers.");
        builder.add("config.adaptedmobs.option.rocket_creeper_spawn_weight" + desc, "How common Leapers are compared to other monsters. Higher means more frequent.");
        builder.add("config.adaptedmobs.option.rocket_creeper_extra_spawn_weight" + desc, "Spawn weight used instead in snowy and frozen biomes, where Leapers are more common.");
        builder.add("config.adaptedmobs.option.prevent_rocket_creeper_block_damage" + desc, "Requires Tolerable Creepers. Leaper explosions leave blocks intact and release a spore cloud instead.");
        builder.add("config.adaptedmobs.option.rocket_spore_count_day_base" + desc, "Minimum number of Rocket Creepies a Leaper's spore cloud tries to spawn during the day.");
        builder.add("config.adaptedmobs.option.rocket_spore_count_day_random" + desc, "Adds a random bonus of 0 up to (but not including) this value to the day count.");
        builder.add("config.adaptedmobs.option.rocket_spore_count_night_base" + desc, "Minimum number of Rocket Creepies a Leaper's spore cloud tries to spawn at night.");
        builder.add("config.adaptedmobs.option.rocket_spore_count_night_random" + desc, "Adds a random bonus of 0 up to (but not including) this value to the night count.");

        builder.add("config.adaptedmobs.option.spawn_harpies" + desc, "Lets Harpies spawn naturally high up in the world.");
        builder.add("config.adaptedmobs.option.harpy_spawn_weight" + desc, "How common Harpies are compared to other mobs. Higher means more frequent.");
        builder.add("config.adaptedmobs.option.harpy_minimum_spawn_y" + desc, "Harpies only spawn naturally at or above this Y level.");
        builder.add("config.adaptedmobs.option.max_natural_harpy_count" + desc, "Maximum naturally spawned Harpies alive at once per dimension. Harpies from nests and spawn eggs don't count.");

        builder.add("config.adaptedmobs.option.spawn_entombed" + desc, "Lets Entombed spawn in deep caves.");
        builder.add("config.adaptedmobs.option.entombed_spawn_weight" + desc, "How common Entombed are compared to other monsters. Higher means more frequent.");
        builder.add("config.adaptedmobs.option.entombed_maximum_spawn_y" + desc, "Entombed only spawn naturally at or below this Y level.");

        builder.add("tag.item.adaptedmobs.creeper_food", "Creeper Food");
    }
}