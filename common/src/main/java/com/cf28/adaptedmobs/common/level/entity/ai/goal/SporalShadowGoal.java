package com.cf28.adaptedmobs.common.level.entity.ai.goal;

import com.cf28.adaptedmobs.common.level.entity.mob.Sporal;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;

public class SporalShadowGoal extends Goal {
    private static final double MIN_DISTANCE = 3.0;
    private static final double MAX_DISTANCE = 6.0;
    private static final int RETARGET_INTERVAL = 20;
    private static final int REPATH_INTERVAL = 10;

    private final Sporal sporal;
    private final double range;
    private final double speed;
    @Nullable
    private LivingEntity followed;
    private int retargetDelay;
    private int repathDelay;

    public SporalShadowGoal(Sporal sporal, double range, double speed) {
        this.sporal = sporal;
        this.range = range;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.sporal.getRandom().nextInt(reducedTickDelay(10)) != 0) return false;

        this.followed = this.findClosestHostile();
        return this.followed != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.followed != null && this.followed.isAlive() && this.sporal.distanceToSqr(this.followed) <= this.range * this.range;
    }

    @Override
    public void start() {
        this.retargetDelay = RETARGET_INTERVAL;
        this.repathDelay = 0;
    }

    @Override
    public void stop() {
        this.followed = null;
        this.sporal.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (--this.retargetDelay <= 0) {
            this.retargetDelay = this.adjustedTickDelay(RETARGET_INTERVAL);
            LivingEntity closest = this.findClosestHostile();
            if (closest != null) {
                this.followed = closest;
            }
        }
        if (this.followed == null) return;

        this.sporal.getLookControl().setLookAt(this.followed, 30.0F, 30.0F);
        if (--this.repathDelay > 0 || this.sporal.isDashing()) return;
        this.repathDelay = this.adjustedTickDelay(REPATH_INTERVAL);

        double distanceSqr = this.sporal.distanceToSqr(this.followed);
        if (distanceSqr > MAX_DISTANCE * MAX_DISTANCE) {
            this.sporal.getNavigation().moveTo(this.followed, this.speed);
        } else if (distanceSqr < MIN_DISTANCE * MIN_DISTANCE) {
            Vec3 away = DefaultRandomPos.getPosAway(this.sporal, 4, 2, this.followed.position());
            if (away != null) {
                this.sporal.getNavigation().moveTo(away.x, away.y, away.z, this.speed);
            }
        } else {
            this.sporal.getNavigation().stop();
        }
    }

    @Nullable
    private LivingEntity findClosestHostile() {
        return this.sporal.level().getEntitiesOfClass(LivingEntity.class, this.sporal.getBoundingBox().inflate(this.range), this::isHostile).stream()
                .min(Comparator.comparingDouble(this.sporal::distanceToSqr))
                .orElse(null);
    }

    private boolean isHostile(LivingEntity entity) {
        return entity instanceof Enemy && !(entity instanceof Sporal) && entity.isAlive();
    }
}
