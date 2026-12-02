package com.cf28.adaptedmobs.common.level.entity.ai.goal;

import com.cf28.adaptedmobs.common.level.entity.mob.Sporal;
import com.cf28.adaptedmobs.common.registries.AMEntityTypes;
import com.cf28.adaptedmobs.common.registries.AMMobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

public class SporalSupportGoal extends Goal {
    private static final int REFRESH_THRESHOLD = 40;
    private static final int BESTOW_DELAY = 10;
    private static final double TRAVEL_SPEED = 0.15;
    private static final int MAX_LEAD_TICKS = 40;
    private static final double TARGET_STOP_DISTANCE = 1.5;
    private static final int REPLAN_INTERVAL = 5;
    private static final int SETTLE_TICKS = 20;
    private static final double SETTLE_DISTANCE = 2.0;
    private static final int GIVE_UP_TICKS = 200;
    private static final double MAX_GROUP_HEIGHT = 1.5;
    private static final double ARRIVE_DISTANCE = 0.75;
    private static final double DASH_DISTANCE = 8.0;

    private final Sporal sporal;
    private final double range;
    private final double speed;
    @Nullable
    private Plan plan;
    private int bestowTicks = -1;
    private int replanDelay;
    private int ticksRunning;
    private int ticksAtSpot;

    public SporalSupportGoal(Sporal sporal, double range, double speed) {
        this.sporal = sporal;
        this.range = range;
        this.speed = speed;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private static Vec3 centroid(List<LivingEntity> entities) {
        Vec3 sum = Vec3.ZERO;
        for (LivingEntity entity : entities) {
            sum = sum.add(entity.position());
        }
        return sum.scale(1.0 / entities.size());
    }

    private static Vec3 predictedMotion(LivingEntity entity, int ticks) {
        Vec3 motion = new Vec3((entity.getX() - entity.xOld) * ticks, 0.0, (entity.getZ() - entity.zOld) * ticks);
        if (!(entity instanceof Mob mob)) return motion;

        double maxTravel = Double.MAX_VALUE;
        Path path = mob.getNavigation().getPath();
        if (path != null && !path.isDone()) {
            maxTravel = Math.sqrt(mob.distanceToSqr(Vec3.atBottomCenterOf(path.getTarget())));
        }
        if (mob.getTarget() != null) {
            maxTravel = Math.min(maxTravel, Math.max(0.0, mob.distanceTo(mob.getTarget()) - TARGET_STOP_DISTANCE));
        }

        double travel = motion.length();
        return travel > maxTravel ? motion.scale(maxTravel / travel) : motion;
    }

    private static boolean needsBuff(LivingEntity entity) {
        MobEffectInstance instance = entity.getEffect(AMMobEffects.SPORE);
        return instance == null || instance.getDuration() < REFRESH_THRESHOLD;
    }

    @Override
    public boolean canUse() {
        if (!this.sporal.canReleaseSpores() || this.sporal.getRandom().nextInt(reducedTickDelay(5)) != 0) {
            return false;
        }

        this.plan = this.findPlan();
        return this.plan != null;
    }

    @Override
    public boolean canContinueToUse() {
        if (this.bestowTicks >= 0) return true;
        return this.plan != null && this.sporal.canReleaseSpores() && this.ticksRunning < GIVE_UP_TICKS;
    }

    @Override
    public void start() {
        this.bestowTicks = -1;
        this.replanDelay = REPLAN_INTERVAL;
        this.ticksRunning = 0;
        this.ticksAtSpot = 0;
        this.moveToSpot();
    }

    @Override
    public void stop() {
        this.plan = null;
        this.bestowTicks = -1;
        this.sporal.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        if (this.bestowTicks < 0 && !this.sporal.canReleaseSpores()) return;
        this.ticksRunning++;

        if (--this.replanDelay <= 0) {
            this.replanDelay = REPLAN_INTERVAL;
            Plan replanned = this.findPlan();
            if (replanned != null) {
                this.plan = replanned;
                this.moveToSpot();
            } else if (this.bestowTicks < 0) {
                this.plan = null;
                return;
            }
        }

        if (this.plan == null) return;

        this.sporal.getLookControl().setLookAt(this.plan.lookAt());
        double distanceSqr = this.horizontalDistanceSqr(this.plan.spot());
        this.ticksAtSpot = distanceSqr <= SETTLE_DISTANCE * SETTLE_DISTANCE ? this.ticksAtSpot + 1 : 0;
        if (distanceSqr <= ARRIVE_DISTANCE * ARRIVE_DISTANCE) {
            this.sporal.getNavigation().stop();
        } else if (this.sporal.getNavigation().isDone() && !this.sporal.isDashing()) {
            this.moveToSpot();
        }

        if (this.bestowTicks >= 0) {
            if (this.bestowTicks-- == 0) {
                this.sporal.releaseSpores(this.plan.lookAt());
                this.plan = null;
            }
            return;
        }

        int covered = this.countCovered(this.plan.targets());
        boolean settle = this.ticksAtSpot >= SETTLE_TICKS || this.ticksRunning >= GIVE_UP_TICKS - BESTOW_DELAY;
        if (covered >= this.plan.targets().size() || (covered > 0 && settle)) {
            this.bestowTicks = BESTOW_DELAY;
            this.sporal.level().broadcastEntityEvent(this.sporal, Sporal.BESTOW_EVENT);
        }
    }

    private void moveToSpot() {
        if (this.plan == null) return;

        Vec3 spot = this.plan.spot();
        double distanceSqr = this.horizontalDistanceSqr(spot);
        if (distanceSqr > DASH_DISTANCE * DASH_DISTANCE && this.sporal.canDash()) {
            this.sporal.dashTowards(spot);
        } else if (distanceSqr > ARRIVE_DISTANCE * ARRIVE_DISTANCE) {
            this.sporal.getNavigation().moveTo(spot.x, spot.y, spot.z, this.speed);
        }
    }

    private int countCovered(List<LivingEntity> targets) {
        AABB cloud = AMEntityTypes.SPORE_CLOUD.get().getDimensions().makeBoundingBox(this.sporal.position());
        int covered = 0;
        for (LivingEntity target : targets) {
            if (target.isAlive() && cloud.intersects(target.getBoundingBox().move(predictedMotion(target, BESTOW_DELAY)))) {
                covered++;
            }
        }
        return covered;
    }

    @Nullable
    private Plan findPlan() {
        List<LivingEntity> candidates = this.sporal.level().getEntitiesOfClass(LivingEntity.class, this.sporal.getBoundingBox().inflate(this.range), this::isValidCandidate);
        if (candidates.isEmpty()) return null;

        Vec3 heading = this.plan != null ? this.plan.spot() : centroid(candidates);
        int leadTicks = BESTOW_DELAY + (int) Math.min(MAX_LEAD_TICKS, Math.sqrt(this.horizontalDistanceSqr(heading)) / TRAVEL_SPEED);
        List<Vec3> predicted = new ArrayList<>(candidates.size());
        for (LivingEntity candidate : candidates) {
            predicted.add(candidate.position().add(predictedMotion(candidate, leadTicks)));
        }

        double size = AMEntityTypes.SPORE_CLOUD.get().getWidth();
        List<Integer> best = List.of();
        Vec3 bestSpot = null;
        double bestDistance = Double.MAX_VALUE;

        for (Vec3 west : predicted) {
            for (Vec3 north : predicted) {
                if (north.x < west.x || north.x > west.x + size || Math.abs(north.y - west.y) > MAX_GROUP_HEIGHT)
                    continue;

                List<Integer> group = new ArrayList<>();
                double minX = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, minZ = Double.MAX_VALUE, maxZ = -Double.MAX_VALUE, minY = Double.MAX_VALUE;
                for (int i = 0; i < predicted.size(); i++) {
                    Vec3 point = predicted.get(i);
                    if (point.x < west.x || point.x > west.x + size || point.z < north.z || point.z > north.z + size)
                        continue;
                    if (Math.abs(point.y - west.y) > MAX_GROUP_HEIGHT) continue;

                    group.add(i);
                    minX = Math.min(minX, point.x);
                    maxX = Math.max(maxX, point.x);
                    minZ = Math.min(minZ, point.z);
                    maxZ = Math.max(maxZ, point.z);
                    minY = Math.min(minY, point.y);
                }
                if (group.size() < best.size()) continue;

                Vec3 spot = new Vec3((minX + maxX) / 2.0, minY, (minZ + maxZ) / 2.0);
                double distance = this.horizontalDistanceSqr(spot);
                if (group.size() > best.size() || distance < bestDistance) {
                    best = group;
                    bestSpot = spot;
                    bestDistance = distance;
                }
            }
        }

        if (bestSpot == null) return null;

        List<LivingEntity> targets = new ArrayList<>(best.size());
        for (int i : best) {
            targets.add(candidates.get(i));
        }
        return new Plan(bestSpot, centroid(targets).add(0.0, 1.0, 0.0), targets);
    }

    private double horizontalDistanceSqr(Vec3 point) {
        double dx = point.x - this.sporal.getX();
        double dz = point.z - this.sporal.getZ();
        return dx * dx + dz * dz;
    }

    private boolean isValidCandidate(LivingEntity entity) {
        return entity instanceof Enemy
                && !(entity instanceof Sporal)
                && entity.isAlive()
                && needsBuff(entity)
                && this.sporal.hasLineOfSight(entity);
    }

    private record Plan(Vec3 spot, Vec3 lookAt, List<LivingEntity> targets) {
    }
}
