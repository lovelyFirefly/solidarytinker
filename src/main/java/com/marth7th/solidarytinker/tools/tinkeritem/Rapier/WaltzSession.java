package com.marth7th.solidarytinker.tools.tinkeritem.Rapier;

import com.hoshino.cti.util.Damage.DamageSourceUtil;

import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import com.marth7th.solidarytinker.register.SolidarytinkerModifiers;
import com.marth7th.solidarytinker.shelf.damagesource.STDamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;
import java.util.UUID;

public class WaltzSession {
    public final UUID targetUUID;
    private UUID currentTargetUUID;
    public final int totalAttacks;

    public int ticksLeft;
    public int attackCount = 0;
    private final int TICKS_PER_STAGE;

    public WaltzSession(UUID targetUUID, int totalAttacks,int perStage) {
        this.targetUUID = targetUUID;
        this.currentTargetUUID = targetUUID;
        this.totalAttacks = totalAttacks;
        this.TICKS_PER_STAGE=perStage;
        this.ticksLeft = totalAttacks * TICKS_PER_STAGE;
    }

    public boolean isFinished() {
        return ticksLeft <= 0;
    }

    public void tick(Player player, ServerLevel level, ToolStack tool) {
        ticksLeft--;

        var target = level.getEntity(currentTargetUUID);
        if(!(target instanceof Mob mob)) {
            ticksLeft = 0;
            return;
        }
        if (!mob.isAlive()) {
            boolean hasCSModifier = tool.getModifierLevel(SolidarytinkerModifiers.CHASING_SHADOW.getId()) > 0;
            if (hasCSModifier) {
                Mob newTarget = findNewTarget(player, level);
                if (newTarget != null) {
                    this.currentTargetUUID = newTarget.getUUID();
                    mob = newTarget;
                } else {
                    ticksLeft = 0;
                    return;
                }
            } else {
                ticksLeft = 0;
                return;
            }
        }
        handleAction(player, mob, level, tool);
    }

    private Mob findNewTarget(Player player, ServerLevel level) {
        var searchBox = player.getBoundingBox().inflate(20D);
        List<Mob> nearbyEntities = level.getEntitiesOfClass(Mob.class, searchBox, LivingEntity::isAlive);

        Mob closestTarget = null;
        double closestDistance = Double.MAX_VALUE;
        for (Mob entity : nearbyEntities) {
            double distance = player.distanceToSqr(entity);
            if (distance < closestDistance) {
                closestDistance = distance;
                closestTarget = entity;
            }
        }
        return closestTarget;
    }

    private void handleAction(Player player, Mob mob, ServerLevel level, ToolStack tool) {
        int innerTick = ticksLeft % TICKS_PER_STAGE;
        if (innerTick == 1) {
            float yaw = calculateYaw(player.position(), mob.position());
            player.setYRot(yaw);
            player.setYHeadRot(yaw);
            triggerSwing(player, level);
        }
        if (innerTick == 0 && ticksLeft >= 0) {
            int stepInLoop = attackCount % 4;

            Vec3 originalPos = getPositionForStep(stepInLoop, mob);
            Vec3 safePos = findSafePos(level, originalPos);

            if (safePos != null) {
                float yaw = calculateYaw(safePos, mob.position());
                float pitch = player.getXRot();
                player.moveTo(safePos.x, safePos.y, safePos.z, yaw, pitch);
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.connection.teleport(safePos.x, safePos.y, safePos.z, yaw, pitch);
                }
                player.setYRot(yaw);
                player.setYHeadRot(yaw);
            } else {
                float yaw = calculateYaw(player.position(), mob.position());
                player.setYRot(yaw);
                player.setYHeadRot(yaw);
            }

            if (player.distanceTo(mob) <= 50.0D) {
                float soundPitch = getPitchForStep(stepInLoop);
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SolidarytinkerSound.beam_up.get(), SoundSource.AMBIENT, 0.5f, soundPitch);

                attackCount++;
                performAttackWithEffects(player, mob, level, tool);
                triggerSwing(player, level);
            }
        }
    }

    private Vec3 getPositionForStep(int step, Entity target) {
        return switch (step) {
            case 0 -> new Vec3(target.getX() + 3, target.getY(), target.getZ() + 3);
            case 1 -> new Vec3(target.getX() - 3, target.getY(), target.getZ() + 3);
            case 2 -> new Vec3(target.getX() - 3, target.getY(), target.getZ() - 3);
            case 3 -> new Vec3(target.getX() + 3, target.getY(), target.getZ() - 3);
            default -> target.position();
        };
    }

    private float getPitchForStep(int step) {
        return switch (step) {
            case 0 -> 0.8f;
            case 1 -> 1.0f;
            case 2 -> 1.2f;
            case 3 -> 1.5f;
            default -> 1.0f;
        };
    }

    private void performAttackWithEffects(Player player, Mob mob, ServerLevel level, ToolStack tool) {
        mob.invulnerableTime = 0;
        ToolAttackUtil.attackEntity(tool, player,InteractionHand.MAIN_HAND, mob,()->1,false);
        if (attackCount%4==0) {
            DamageSourceUtil.hurtWithLevel(mob, STDamageSource.rapier(player), Math.min(player.getMaxHealth(), mob.getMaxHealth() * 0.025f));
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, mob.getX(), mob.getY() + mob.getBbHeight(), mob.getZ(), 40, 0.25, 0.5, 0.25, 0.25);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.AMBIENT, 1.0f, 1.0f);
        level.sendParticles(ParticleTypes.CRIT, mob.getX(), mob.getY(0.5), mob.getZ(), 10, 0.1, 0, 0.1, 0.2);
        level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY(0.5), player.getZ(), 40, 0.2, 0, 0.2, 0.4);
    }

    private Vec3 findSafePos(Level level, Vec3 originalPos) {
        if (isSafeToTeleport(level, originalPos)) return originalPos;
        double[][] offsets = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (double[] offset : offsets) {
            Vec3 trialPos = new Vec3(Math.floor(originalPos.x) + 0.5 + offset[0], originalPos.y, Math.floor(originalPos.z) + 0.5 + offset[1]);
            if (isSafeToTeleport(level, trialPos)) return trialPos;
        }
        return null;
    }
    private boolean isSafeToTeleport(Level level, Vec3 pos) {
        BlockPos blockPos = new BlockPos(pos.x, pos.y, pos.z);
        return isPassable(level, blockPos) && isPassable(level, blockPos.above());
    }
    private boolean isPassable(Level level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }
    private float calculateYaw(Vec3 from, Vec3 to) {
        double dx = to.x - from.x; double dz = to.z - from.z;
        return (float) (Math.atan2(dz, dx) * (180 / Math.PI)) - 90.0F;
    }
    private void triggerSwing(Player player, ServerLevel level) {
        player.swing(InteractionHand.MAIN_HAND, true);
        level.broadcastEntityEvent(player, (byte) 4);
    }
}
