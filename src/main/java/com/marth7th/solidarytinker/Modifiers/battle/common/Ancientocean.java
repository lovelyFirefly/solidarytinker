package com.marth7th.solidarytinker.Modifiers.battle.common;

import com.hoshino.cti.Event.ModEvents.DamageSourcePrepareEvent;
import com.marth7th.solidarytinker.extend.superclass.BattleModifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class Ancientocean extends BattleModifier {
    @Override
    public boolean havenolevel() {
        return true;
    }

    public Ancientocean() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::onDamageSourcePrepare);
    }

    private void onDamageSourcePrepare(DamageSourcePrepareEvent event) {
        if (event.getAttacker() instanceof Player player
                && ModifierUtil.getModifierLevel(player.getMainHandItem(), getId()) > 0) {
            event.setMinDamageLevel(6);
        }
    }

    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifier, int amount, @Nullable LivingEntity entity) {
        return 0;
    }

}
