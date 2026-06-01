package com.marth7th.solidarytinker.mixins;

import com.marth7th.solidarytinker.shelf.Network.Packet.Dummy.ClientBoundCustomDamageNumberMessage;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.shelf.damagesource.DamageSourceColorEnum;
import net.mehvahdjukaar.dummmmmmy.common.DamageType;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.mehvahdjukaar.dummmmmmy.network.ClientBoundUpdateAnimationMessage;
import net.mehvahdjukaar.dummmmmmy.network.NetworkHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = TargetDummyEntity.class, remap = false)
public abstract class TargetDummyEntityMixin extends Mob {

    @Shadow
    private DamageSource currentDamageSource;
    @Shadow
    private float totalDamageTakenInCombat;

    @Shadow
    @Final
    private Map<ServerPlayer, Integer> currentlyAttacking;

    @Shadow
    private float shakeAmount;

    protected TargetDummyEntityMixin(EntityType<? extends Mob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    @Inject(method = "showDamageDealt", at = @At("HEAD"), cancellable = true)
    private void onShowDamageDealt(float damage, DamageType type, CallbackInfo ci) {
        String msgid = this.currentDamageSource.getMsgId();
        if (DamageSourceColorEnum.getHexColor(msgid) != 0xFFFFFFFF) {
            NetworkHandler.CHANNEL.sentToAllClientPlayersTrackingEntity(this, new ClientBoundUpdateAnimationMessage(this.getId(), this.shakeAmount));
            for (ServerPlayer p : this.currentlyAttacking.keySet()) {
                if (p.distanceToSqr(this) < 4096D) {
                    STChannel.sendToTracking(new ClientBoundCustomDamageNumberMessage(this.getId(), damage, msgid), this);
                }
            }
            this.totalDamageTakenInCombat += damage;
            ci.cancel();
        }
    }
}