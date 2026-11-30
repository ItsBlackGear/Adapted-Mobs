package com.cf28.adaptedmobs.common.level.entity.ai.goal;

import com.cf28.adaptedmobs.common.level.entity.mob.Sporal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class SporalRetreatGoal extends Goal {
    private final Sporal sporal;
    private final double speed;

    public SporalRetreatGoal(Sporal sporal, double speed) {
        this.sporal = sporal;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        return this.sporal.getRetreatFrom() != null;
    }

    @Override
    public void start() {
        Vec3 threat = this.sporal.getRetreatFrom();
        if (threat != null && this.sporal.canDash()) {
            this.sporal.dashAwayFrom(threat);
        } else {
            this.runAway();
        }
    }

    @Override
    public void tick() {
        if (!this.sporal.isDashing() && this.sporal.getNavigation().isDone()) {
            this.runAway();
        }
    }

    @Override
    public void stop() {
        this.sporal.getNavigation().stop();
    }

    private void runAway() {
        Vec3 threat = this.sporal.getRetreatFrom();
        if (threat == null) return;

        Vec3 destination = DefaultRandomPos.getPosAway(this.sporal, 10, 4, threat);
        if (destination != null) {
            this.sporal.getNavigation().moveTo(destination.x, destination.y, destination.z, this.speed);
        }
    }
}
