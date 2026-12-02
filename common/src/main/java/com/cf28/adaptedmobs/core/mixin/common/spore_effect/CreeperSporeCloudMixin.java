package com.cf28.adaptedmobs.core.mixin.common.spore_effect;

import com.cf28.adaptedmobs.common.level.entity.SporeCloud;
import com.cf28.adaptedmobs.common.registries.AMMobEffects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.monster.Creeper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

@Mixin(Creeper.class)
public abstract class CreeperSporeCloudMixin {
    // had to remove the vanilla potion cloud from creepers so it's just the spore cloud
    @WrapOperation(method = "spawnLingeringCloud", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Creeper;getActiveEffects()Ljava/util/Collection;"))
    private Collection<MobEffectInstance> am$spawnSporeCloud(Creeper creeper, Operation<Collection<MobEffectInstance>> original) {
        Collection<MobEffectInstance> effects = original.call(creeper);
        if (!creeper.hasEffect(AMMobEffects.SPORE)) {
            return effects;
        }

        SporeCloud.spawnAt(creeper);
        return effects.stream().filter(effect -> !effect.is(AMMobEffects.SPORE)).toList();
    }
}
