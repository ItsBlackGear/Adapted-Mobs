package com.cf28.adaptedmobs.common.level.entity;

import com.cf28.adaptedmobs.common.level.entity.mob.Sporal;
import com.cf28.adaptedmobs.common.registries.AMEntityTypes;
import com.cf28.adaptedmobs.common.registries.AMMobEffects;
import com.cf28.adaptedmobs.common.registries.AMParticles;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public class SporeCloud extends Entity { // size comes from the entity type
    private static final EntityDataAccessor<Integer> DATA_DURATION = SynchedEntityData.defineId(SporeCloud.class, EntityDataSerializers.INT);
    private static final int DEFAULT_DURATION = 120;
    public static final int EFFECT_DURATION = 200;
    private static final int APPLY_INTERVAL = 5;
    private static final float TAPER_START = 0.4F;
    private static final float SMOKE_PER_TICK = 3.0F;
    private static final float SPORES_PER_TICK = 3.0F;

    public SporeCloud(EntityType<? extends SporeCloud> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        builder.define(DATA_DURATION, DEFAULT_DURATION);
    }

    public static void spawnAt(Entity source) {
        spawnAt(source, DEFAULT_DURATION);
    }

    public static void spawnAt(Entity source, int duration) {
        SporeCloud cloud = new SporeCloud(AMEntityTypes.SPORE_CLOUD.get(), source.level());
        cloud.setPos(source.getX(), source.getY(), source.getZ());
        cloud.setDuration(duration);
        source.level().addFreshEntity(cloud);
    }

    public int getDuration() {
        return this.entityData.get(DATA_DURATION);
    }

    public void setDuration(int duration) {
        this.entityData.set(DATA_DURATION, duration);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.spawnParticles();
            return;
        }

        if (this.tickCount >= this.getDuration()) {
            this.discard();
            return;
        }

        if (this.tickCount % APPLY_INTERVAL == 0) {
            for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox(), SporeCloud::canAffect)) {
                entity.addEffect(new MobEffectInstance(AMMobEffects.SPORE, EFFECT_DURATION, 0, false, false, true), this);
            }
        }
    }

    private static boolean canAffect(LivingEntity entity) {
        return entity.isAlive() && !(entity instanceof Sporal) && !entity.isSpectator() && entity.isAffectedByPotions();
    }

    private void spawnParticles() {
        float remaining = 1.0F - (float) this.tickCount / this.getDuration();
        if (remaining <= 0.0F) return;

        float intensity = Math.min(1.0F, remaining / TAPER_START);
        AABB box = this.getBoundingBox();
        int smoke = this.randomCount(SMOKE_PER_TICK * intensity);
        for (int i = 0; i < smoke; i++) {
            this.level().addParticle(AMParticles.SPORE_SMOKE.get(), this.randomX(box), this.randomY(box), this.randomZ(box), 0.0, 0.0, 0.0);
        }

        int spores = this.randomCount(SPORES_PER_TICK * intensity);
        for (int i = 0; i < spores; i++) {
            double xSpeed = (this.random.nextDouble() - 0.5) * 0.05;
            double ySpeed = this.random.nextDouble() * 0.04;
            double zSpeed = (this.random.nextDouble() - 0.5) * 0.05;
            this.level().addParticle(AMParticles.SPORE.get(), this.randomX(box), this.randomY(box), this.randomZ(box), xSpeed, ySpeed, zSpeed);
        }
    }

    private int randomCount(float average) {
        int count = Mth.floor(average);
        return this.random.nextFloat() < average - count ? count + 1 : count;
    }

    private double randomX(AABB box) {
        return box.minX + this.random.nextDouble() * box.getXsize();
    }

    private double randomY(AABB box) {
        return box.minY + this.random.nextDouble() * box.getYsize();
    }

    private double randomZ(AABB box) {
        return box.minZ + this.random.nextDouble() * box.getZsize();
    }

    @Override
    public @NotNull PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag tag) {
        this.tickCount = tag.getInt("Age");
        if (tag.contains("Duration", CompoundTag.TAG_INT)) {
            this.setDuration(tag.getInt("Duration"));
        }
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag tag) {
        tag.putInt("Age", this.tickCount);
        tag.putInt("Duration", this.getDuration());
    }
}
