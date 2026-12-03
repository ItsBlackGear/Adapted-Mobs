package com.cf28.adaptedmobs.common.level.entity.mob;

import com.cf28.adaptedmobs.common.level.entity.ai.goal.SporalFleeGoal;
import com.cf28.adaptedmobs.common.level.entity.ai.goal.SporalRetreatGoal;
import com.cf28.adaptedmobs.common.level.entity.ai.goal.SporalShadowGoal;
import com.cf28.adaptedmobs.common.level.entity.ai.goal.SporalSupportGoal;
import com.cf28.adaptedmobs.common.level.entity.SporeCloud;
import com.cf28.adaptedmobs.common.registries.AMMobEffects;
import com.cf28.adaptedmobs.common.registries.AMParticles;
import com.cf28.adaptedmobs.common.registries.AMSounds;
import com.cf28.adaptedmobs.core.AdaptedMobs;
import com.cf28.adaptedmobs.core.tags.AMBiomeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Sporal extends Monster {
    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(Sporal.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_DASHING = SynchedEntityData.defineId(Sporal.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_BLOOM_PARTICLE_CHANCE = SynchedEntityData.defineId(Sporal.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_SMOKE_PARTICLE_CHANCE = SynchedEntityData.defineId(Sporal.class, EntityDataSerializers.INT);

    public static final byte BESTOW_EVENT = 4;

    private static final double DASH_FALL_GRAVITY = 0.01;
    private static final double FALL_GRAVITY = 0.04;
    private static final float LEAP_BLEND_IN = 0.25F;
    private static final float LEAP_BLEND_OUT = 0.15F;
    private static final int DASH_COOLDOWN = 120;
    private static final double DASH_HORIZONTAL_SPEED = 0.9;
    private static final double DASH_VERTICAL_SPEED = 0.45;
    private static final int DASH_CANDIDATE_DIRECTIONS = 11;
    private static final double DASH_CANDIDATE_STEP = Math.PI / 8.0;
    private static final int DASH_SIMULATION_TICKS = 40;
    private static final double AIR_DRAG = 0.91;
    private static final double VERTICAL_DRAG = 0.98;
    private static final double SPORE_PROXIMITY = 1.5;
    private static final int SPORE_PROXIMITY_INTERVAL = 10;

    public final AnimationState bestowAnimationState = new AnimationState();

    private int dashCooldown;
    private int dashTicks;
    @Nullable
    private Vec3 pendingDashThreat;
    private float leapBlend;
    private float leapBlendO;
    private int sporeCooldown;
    @Nullable
    private Vec3 retreatFrom;
    private int retreatTicks;

    public Sporal(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 16.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new SporalSupportGoal(this, 16.0, 1.3));
        this.goalSelector.addGoal(2, new SporalFleeGoal(this, 12.0F, 1.0, 1.3));
        this.goalSelector.addGoal(3, new SporalRetreatGoal(this, 1.3));
        this.goalSelector.addGoal(4, new SporalShadowGoal(this, 16.0, 1.0));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, Variant.PINK.ordinal());
        builder.define(DATA_DASHING, false);
        builder.define(DATA_BLOOM_PARTICLE_CHANCE, 12);
        builder.define(DATA_SMOKE_PARTICLE_CHANCE, 70);
    }

    @Override
    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        if (spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) {
            this.setVariant(Variant.forBiome(level.getBiome(this.blockPosition()), this.random));
        } else {
            this.setVariant(Variant.random(this.random.nextFloat()));
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.leapBlendO = this.leapBlend;
            this.leapBlend = this.isDashing() ? Math.min(1.0F, this.leapBlend + LEAP_BLEND_IN) : Math.max(0.0F, this.leapBlend - LEAP_BLEND_OUT);
            this.spawnBloomParticles();
            return;
        }

        this.entityData.set(DATA_BLOOM_PARTICLE_CHANCE, AdaptedMobs.SERVER_CONFIG.sporalBloomParticleChance.get());
        this.entityData.set(DATA_SMOKE_PARTICLE_CHANCE, AdaptedMobs.SERVER_CONFIG.sporalSmokeParticleChance.get());

        if (this.tickCount % SPORE_PROXIMITY_INTERVAL == 0) {
            this.sporeNearbyPlayers();
        }

        if (this.dashCooldown > 0) {
            this.dashCooldown--;
        }

        if (this.sporeCooldown > 0) {
            this.sporeCooldown--;
        }

        if (this.retreatTicks > 0 && --this.retreatTicks == 0) {
            this.retreatFrom = null;
        }

        if (this.isDashing()) {
            this.dashTicks++;
            // A few ticks of grace so the launch tick itself doesn't count as a landing
            if (this.dashTicks > 2 && (this.onGround() || this.isInWater())) {
                this.setDashing(false);
            }
        }

        if (this.pendingDashThreat != null && this.onGround()) {
            if (this.canDash()) {
                this.dashAwayFrom(this.pendingDashThreat);
            }
            this.pendingDashThreat = null;
        }
    }

    private void sporeNearbyPlayers() {
        AABB area = this.getBoundingBox().inflate(SPORE_PROXIMITY);
        for (Player player : this.level().getEntitiesOfClass(Player.class, area, EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
            player.addEffect(new MobEffectInstance(AMMobEffects.SPORE, SporeCloud.EFFECT_DURATION, 0, false, false, true), this);
        }
    }

    public float getLeapBlend(float partialTick) {
        return Mth.lerp(partialTick, this.leapBlendO, this.leapBlend);
    }

    private void spawnBloomParticles() {
        double x = this.getX() + (this.random.nextDouble() - 0.5) * this.getBbWidth();
        double z = this.getZ() + (this.random.nextDouble() - 0.5) * this.getBbWidth();

        int chance = this.isDashing() ? 2 : this.entityData.get(DATA_BLOOM_PARTICLE_CHANCE);
        if (this.random.nextInt(chance) == 0) {
            double y = this.getY() + this.getBbHeight() * (this.isDashing() ? this.random.nextDouble() : 0.75);
            this.level().addParticle(AMParticles.SPORE.get(), x, y, z, 0.0, 0.0, 0.0);
        }

        if (this.random.nextInt(this.entityData.get(DATA_SMOKE_PARTICLE_CHANCE)) == 0) {
            this.level().addParticle(AMParticles.SPORE_SMOKE.get(), x, this.getY() + this.getBbHeight() * 0.75, z, 0.0, 0.01, 0.0);
        }
    }

    public boolean canReleaseSpores() {
        return this.sporeCooldown <= 0;
    }

    public void releaseSpores(Vec3 retreatFrom) {
        SporeCloud.spawnAt(this, AdaptedMobs.SERVER_CONFIG.sporeCloudDuration.get());
        this.playSound(AMSounds.SPORAL_SPEW.get(), 1.0F, 0.9F + this.random.nextFloat() * 0.2F);

        int variance = AdaptedMobs.SERVER_CONFIG.sporalSporeCooldownVariance.get();
        this.sporeCooldown = AdaptedMobs.SERVER_CONFIG.sporalSporeCooldown.get() + (variance > 0 ? this.random.nextInt(variance + 1) : 0);

        int retreatDuration = AdaptedMobs.SERVER_CONFIG.sporalRetreatDuration.get();
        if (retreatDuration > 0) {
            this.retreatFrom = retreatFrom;
            this.retreatTicks = retreatDuration;
        }
    }

    @Nullable
    public Vec3 getRetreatFrom() {
        return this.retreatFrom;
    }

    public boolean canDash() {
        return this.dashCooldown <= 0 && this.onGround() && !this.isInWater() && !this.isPassenger();
    }

    public void dashTowards(Vec3 target) {
        Vec3 direction = new Vec3(target.x - this.getX(), 0.0, target.z - this.getZ());
        if (direction.lengthSqr() < 1.0E-4) return;

        this.dashInDirection(direction.normalize());
    }

    private void dashInDirection(Vec3 direction) {
        this.getNavigation().stop();
        this.setDeltaMovement(direction.x * DASH_HORIZONTAL_SPEED, DASH_VERTICAL_SPEED, direction.z * DASH_HORIZONTAL_SPEED);
        this.hasImpulse = true;

        float yaw = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;

        this.dashCooldown = DASH_COOLDOWN + this.random.nextInt(20);
        this.dashTicks = 0;
        this.setDashing(true);
        this.playSound(SoundEvents.BREEZE_JUMP, 0.4F, 1.4F + this.random.nextFloat() * 0.2F);
    }

    public void dashAwayFrom(Vec3 threat) {
        Vec3 away = new Vec3(this.getX() - threat.x, 0.0, this.getZ() - threat.z);
        double baseAngle = away.lengthSqr() < 1.0E-4 ? this.random.nextDouble() * Math.PI * 2.0 : Math.atan2(away.z, away.x);

        Vec3 bestDirection = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < DASH_CANDIDATE_DIRECTIONS; i++) {
            int steps = (i + 1) / 2 * (i % 2 == 0 ? -1 : 1);
            double angle = baseAngle + steps * DASH_CANDIDATE_STEP;
            Vec3 direction = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));

            Vec3 landing = this.simulateDash(direction);
            if (landing == null) continue;

            double dx = landing.x - threat.x;
            double dz = landing.z - threat.z;
            double score = Math.sqrt(dx * dx + dz * dz) - i * 0.01;
            if (score > bestScore) {
                bestScore = score;
                bestDirection = direction;
            }
        }

        if (bestDirection != null) {
            this.dashInDirection(bestDirection);
        }
    }

    @Nullable
    private Vec3 simulateDash(Vec3 direction) {
        Level level = this.level();
        AABB box = this.getBoundingBox();
        double vx = direction.x * DASH_HORIZONTAL_SPEED;
        double vy = DASH_VERTICAL_SPEED;
        double vz = direction.z * DASH_HORIZONTAL_SPEED;
        double drag = level.getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * AIR_DRAG;
        double riseGravity = super.getDefaultGravity();

        for (int tick = 0; tick < DASH_SIMULATION_TICKS; tick++) {
            AABB moved = box.move(0.0, vy, 0.0);
            if (level.noCollision(this, moved)) {
                box = moved;
            } else if (vy < 0.0) {
                break;
            } else {
                vy = 0.0;
            }

            moved = box.move(vx, 0.0, 0.0);
            if (level.noCollision(this, moved)) {
                box = moved;
            } else {
                vx = 0.0;
            }

            moved = box.move(0.0, 0.0, vz);
            if (level.noCollision(this, moved)) {
                box = moved;
            } else {
                vz = 0.0;
            }

            if (level.getBlockStates(box).anyMatch(state -> state.getFluidState().is(FluidTags.LAVA))) return null;
            if (level.containsAnyLiquid(box)) break;

            vy = (vy - (vy > 0.0 ? riseGravity : DASH_FALL_GRAVITY)) * VERTICAL_DRAG;
            vx *= drag;
            vz *= drag;
            drag = AIR_DRAG;
        }

        return box.getBottomCenter();
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide() && source.getEntity() instanceof LivingEntity attacker) {
            if (this.canDash()) {
                this.dashAwayFrom(attacker.position());
            } else if (!this.onGround() && !this.isDashing()) {
                this.pendingDashThreat = attacker.position();
            }
        }
        return hurt;
    }

    @Override
    protected double getDefaultGravity() {
        double gravity = super.getDefaultGravity();
        if (this.getDeltaMovement().y > 0.0) return gravity;
        return Math.min(gravity, this.isDashing() ? DASH_FALL_GRAVITY : FALL_GRAVITY);
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, @NotNull DamageSource source) {
        return false;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == BESTOW_EVENT) {
            this.bestowAnimationState.start(this.tickCount);
        } else {
            super.handleEntityEvent(id);
        }
    }

    public boolean isDashing() {
        return this.entityData.get(DATA_DASHING);
    }

    private void setDashing(boolean dashing) {
        this.entityData.set(DATA_DASHING, dashing);
    }

    public Variant getVariant() {
        return Variant.byId(this.entityData.get(DATA_VARIANT));
    }

    public void setVariant(Variant variant) {
        this.entityData.set(DATA_VARIANT, variant.ordinal());
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Variant", this.getVariant().getSerializedName());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Variant", CompoundTag.TAG_STRING)) {
            this.setVariant(Variant.byName(tag.getString("Variant")));
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return AMSounds.SPORAL_AMBIENT.get();
    }

    @Override
    protected SoundEvent getHurtSound(@NotNull DamageSource source) {
        return AMSounds.SPORAL_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.AZALEA_LEAVES_BREAK;
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState state) {
        this.playSound(SoundEvents.FLOWERING_AZALEA_STEP, 0.3F, 1.2F);
    }

    public enum Variant implements StringRepresentable {
        PINK("pink"),
        RED("red"),
        WHITE("white");

        private static final float WHITE_CHANCE = 0.05F;
        private static final float SWAMP_WHITE_CHANCE = 0.05F;
        private static final float LUSH_CAVES_WHITE_CHANCE = 0.12F;

        private final String name;

        Variant(String name) {
            this.name = name;
        }

        public static Variant random(float roll) {
            if (roll < WHITE_CHANCE) return WHITE;
            return roll < WHITE_CHANCE + (1.0F - WHITE_CHANCE) / 2.0F ? PINK : RED;
        }

        public static Variant forBiome(Holder<Biome> biome, RandomSource random) {
            if (biome.is(AMBiomeTags.PINK_SPORAL_SPAWNS)) {
                return random.nextFloat() < LUSH_CAVES_WHITE_CHANCE ? WHITE : PINK;
            }
            if (biome.is(AMBiomeTags.WHITE_SPORAL_SPAWNS) && random.nextFloat() < SWAMP_WHITE_CHANCE) return WHITE;
            return RED;
        }

        public static Variant byId(int id) {
            Variant[] variants = values();
            return id >= 0 && id < variants.length ? variants[id] : PINK;
        }

        public static Variant byName(String name) {
            for (Variant variant : values()) {
                if (variant.name.equals(name)) {
                    return variant;
                }
            }
            return PINK;
        }

        @Override
        public @NotNull String getSerializedName() {
            return this.name;
        }
    }
}
