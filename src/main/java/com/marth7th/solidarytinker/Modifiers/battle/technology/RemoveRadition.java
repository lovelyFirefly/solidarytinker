package com.marth7th.solidarytinker.Modifiers.battle.technology;

import com.marth7th.solidarytinker.extend.superclass.BattleModifier;
import com.mojang.authlib.GameProfile;
import mekanism.api.Chunk3D;
import mekanism.api.MekanismAPI;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.stream.IntStream;

public class RemoveRadition extends BattleModifier {
    public static boolean enabled = ModList.get().isLoaded("mekanism");

    public @NotNull InteractionResult onToolUse(IToolStackView tool, ModifierEntry modifier, Player player, InteractionHand interactionHand, InteractionSource interactionSource) {
        if (interactionSource == InteractionSource.RIGHT_CLICK) {
            GeneralInteractionModifierHook.startUsing(tool, modifier.getId(), player, interactionHand);
            return InteractionResult.CONSUME;
        } else {
            return InteractionResult.PASS;
        }
    }

    Random random = new Random();
    String[] array = {
            "text.solidarytinker.removeradition.each_cleanup_costs_me",
            "text.solidarytinker.removeradition.please_stop_breaking_pipes",
    };

    @Override
    public void onFinishUsing(IToolStackView tool, ModifierEntry modifier, LivingEntity entity) {
        if (enabled && tool.getCurrentDurability() > 500 && entity instanceof Player player) {
            if (MekanismAPI.getRadiationManager().getRadiationLevel(entity) > 0) {
                int randomIndex = random.nextInt(array.length);
                List<Chunk3D> chunkPosList = new ArrayList<>();
                int radius = 6;
                for (int j = -radius; j <= radius; j++) {
                    for (int k = -radius; k <= radius; k++) {
                        ChunkPos chunkPos = new ChunkPos(player.chunkPosition().x + j, player.chunkPosition().z + k);
                        chunkPosList.add(new Chunk3D(player.level.dimension(), chunkPos));
                    }
                }
                for (Chunk3D chunk3D : chunkPosList) {
                    MekanismAPI.getRadiationManager().removeRadiationSources(chunk3D);
                }
                ToolDamageUtil.damageAnimated(tool, 50, entity);
                if(entity.level.isClientSide()){
                    player.sendSystemMessage(Component.translatable(array[randomIndex]));
                }
            }
        } else {
            if(entity.level.isClientSide()){
                entity.sendSystemMessage(Component.translatable("text.solidarytinker.removeradition.i_m_too_tired"));
            }
        }
    }

    public UseAnim getUseAction(IToolStackView tool, ModifierEntry modifier) {
        return UseAnim.BLOCK;
    }

    public int getUseDuration(IToolStackView tool, ModifierEntry modifier) {
        return 10;
    }

}
