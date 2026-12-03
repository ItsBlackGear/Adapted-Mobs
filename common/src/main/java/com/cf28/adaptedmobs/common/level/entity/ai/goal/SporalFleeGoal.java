package com.cf28.adaptedmobs.common.level.entity.ai.goal;

import com.cf28.adaptedmobs.common.level.entity.mob.Sporal;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.player.Player;

public class SporalFleeGoal extends AvoidEntityGoal<Player> {
    private static final double PANIC_DISTANCE = 6.0;

    private final Sporal sporal;

    public SporalFleeGoal(Sporal sporal, float maxDistance, double walkSpeedModifier, double sprintSpeedModifier) {
        super(sporal, Player.class, maxDistance, walkSpeedModifier, sprintSpeedModifier, EntitySelector.NO_CREATIVE_OR_SPECTATOR::test);
        this.sporal = sporal;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.toAvoid == null || !this.sporal.canDash()) return;

        if (this.sporal.distanceToSqr(this.toAvoid) < PANIC_DISTANCE * PANIC_DISTANCE) {
            this.sporal.dashAwayFrom(this.toAvoid.position());
        }
    }
}
