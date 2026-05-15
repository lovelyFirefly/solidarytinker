package com.marth7th.solidarytinker.tools.tinkeritem;

import com.marth7th.solidarytinker.register.SolidarytinkerSound;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.UUID;

public class WaltzSession {
    public final UUID targetUUID;
    public int ticksLeft = 40;
    public int attackCount = 0;

    public WaltzSession(UUID targetUUID) {
        this.targetUUID = targetUUID;
    }

    public boolean isFinished() {
        return ticksLeft <= 0;
    }

    public void tick(Player player, ServerLevel level, ToolStack tool) {
        ticksLeft--;
        Entity target = level.getEntity(targetUUID);

        if (!(target instanceof LivingEntity living) || !target.isAlive() || player.getMainHandItem().isEmpty()) {
            ticksLeft = 0;
            return;
        }

        handleAction(player, living, level, tool);
    }

    private void handleAction(Player player, LivingEntity target, ServerLevel level, ToolStack tool) {
        Vec3 originalPos = getPositionForTick(ticksLeft, target);
        Vec3 safePos = findSafePos(level, originalPos);

        if (isActionTick(ticksLeft + 1)) {
            float yaw = calculateYaw(player.position(), target.position());
            player.setYRot(yaw);
            player.setYHeadRot(yaw);
            triggerSwing(player, level);
        }

        if (ticksLeft % 8 == 0 && ticksLeft > 0) {

            if (safePos != null) {
                float yaw = calculateYaw(safePos, target.position());
                float pitch = player.getXRot();

                player.moveTo(safePos.x, safePos.y, safePos.z, yaw, pitch);
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.connection.teleport(safePos.x, safePos.y, safePos.z, yaw, pitch);
                }
                player.setYRot(yaw);
                player.setYHeadRot(yaw);
            } else {
                float yaw = calculateYaw(player.position(), target.position());
                player.setYRot(yaw);
                player.setYHeadRot(yaw);
            }

            if (player.distanceTo(target) <= 50.0D) {
                float soundPitch = getPitchForTick(ticksLeft);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SolidarytinkerSound.beam_up.get(), SoundSource.AMBIENT, 0.5f, soundPitch);

                performAttackWithEffects(player, target, level, tool);
                attackCount++;
                triggerSwing(player, level);
            }
        }
    }

    private Vec3 findSafePos(Level level, Vec3 originalPos) {
        if (isSafeToTeleport(level, originalPos)) {
            return originalPos;
        }
        double[][] offsets = {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };
        for (double[] offset : offsets) {
            Vec3 trialPos = new Vec3(
                    Math.floor(originalPos.x) + 0.5 + offset[0],
                    originalPos.y,
                    Math.floor(originalPos.z) + 0.5 + offset[1]
            );
            if (isSafeToTeleport(level, trialPos)) {
                return trialPos;
            }
        }
        return null;
    }
    private boolean isSafeToTeleport(Level level, Vec3 pos) {
        BlockPos blockPos = new BlockPos(pos.x, pos.y, pos.z);
        return isPassable(level, blockPos) && isPassable(level, blockPos.above());
    }

    private boolean isPassable(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getCollisionShape(level, pos).isEmpty();
    }

    private boolean isActionTick(int tick) {
        return tick == 33 || tick == 25 || tick == 17 || tick == 9;
    }

    private float calculateYaw(Vec3 from, Vec3 to) {
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        return (float) (Math.atan2(dz, dx) * (180 / Math.PI)) - 90.0F;
    }

    private void performAttackWithEffects(Player player, LivingEntity target, ServerLevel level, ToolStack tool) {
        target.invulnerableTime = 0;
        ToolAttackUtil.attackEntity(tool, player, target);
        if(attackCount==4){
            target.hurt(DamageSource.playerAttack(player).bypassArmor().bypassMagic(), Math.min(player.getMaxHealth(),target.getMaxHealth() * 0.025f));
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.AMBIENT, 1.0f, 1.0f);

        level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.5), target.getZ(), 10, 0.1, 0, 0.1, 0.2);
        level.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY(0.5), player.getZ(), 40, 0.2, 0, 0.2, 0.4);

        if (ticksLeft == 8) {
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, target.getX(), target.getY() + target.getBbHeight(), target.getZ(), 40, 0.25, 0.5, 0.25, 0.25);
        }
    }
    private void triggerSwing(Player player, ServerLevel level) {
        player.swing(InteractionHand.MAIN_HAND, true);
        level.broadcastEntityEvent(player, (byte) 4);
    }

    private Vec3 getPositionForTick(int tick, Entity target) {
        return switch (tick) {
            case 32 -> new Vec3(target.getX() + 3, target.getY(), target.getZ() + 3);
            case 24 -> new Vec3(target.getX() - 3, target.getY(), target.getZ() + 3);
            case 16 -> new Vec3(target.getX() - 3, target.getY(), target.getZ() - 3);
            case 8 -> new Vec3(target.getX() + 3, target.getY(), target.getZ() - 3);
            default -> target.position();
        };
    }

    private float getPitchForTick(int tick) {
        return switch (tick) {
            case 32 -> 0.8f;
            case 24 -> 1.0f;
            case 16 -> 1.2f;
            case 8 -> 1.5f;
            default -> 1.0f;
        };
    }
    private float getAngleForTick(int tick) {
        return switch (tick) {
            case 33 -> 135f;
            case 25 -> 225f;
            case 17 -> 315f;
            case 9 -> 45f;
            default -> 0f;
        };
    }
}
