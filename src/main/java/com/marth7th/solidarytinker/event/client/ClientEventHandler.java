package com.marth7th.solidarytinker.event.client;

import com.marth7th.solidarytinker.client.Cache.MikaStarRegistry;
import com.marth7th.solidarytinker.client.KeyBinding;
import com.marth7th.solidarytinker.client.Screen.SoulgeSettingScreen;
import com.marth7th.solidarytinker.register.solidarytinkerModifierMekEtsh;
import com.marth7th.solidarytinker.shelf.Network.Packet.EnergyChangePacket;
import com.marth7th.solidarytinker.shelf.Network.Packet.MekaKeyBoardPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.shelf.energy.FluxStorage;
import com.marth7th.solidarytinker.tools.tinkeritem.MekaTool;
import com.marth7th.solidarytinker.tools.tinkeritem.SoulGe;
import com.marth7th.solidarytinker.util.method.ModifierLevel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.Map;

import static com.marth7th.solidarytinker.solidarytinker.MOD_ID;


@Mod.EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientEventHandler {
    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<LivingEntity, ? extends EntityModel<LivingEntity>> event) {
        LivingEntity entity = event.getEntity();
        int entityId = entity.getId();

        Long startTime = MikaStarRegistry.CLIENT_RENDER_MAP.get(entityId);
        if (startTime == null) return;

        long currentTime = entity.level.getGameTime();
        float partialTick = event.getPartialTick();
        float elapsed = (float)(currentTime - startTime) + partialTick;

        // 30 tick 后清理
        if (elapsed > 30.0F) {
            MikaStarRegistry.CLIENT_RENDER_MAP.remove(entityId);
            return;
        }

        float fallDuration = 20.0F;
        float progress = Math.min(elapsed / fallDuration, 1.0F);

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();

        // --- 1. 位置计算 ---
        float startH = 12.0F;
        float endH = entity.getBbHeight() + 0.5F;
        float currentH = Mth.lerp(progress * progress, startH, endH);
        poseStack.translate(0, currentH, 0);

        // --- 2. 旋转逻辑 (融合你原来的正确角度 + 摄像机对齐) ---

        // 获取摄像机偏航角，让剑的“正面”始终对着屏幕
        float cameraYaw = Minecraft.getInstance().getEntityRenderDispatcher().camera.getYRot();
        poseStack.mulPose(Vector3f.YP.rotationDegrees(-cameraYaw + 180F));

        // 使用你之前测试成功的“垂直下插”角度组合
        // 注意：这里去掉了 -entity.getYRot()，改用上面的 cameraYaw 统一驱动
        poseStack.mulPose(Vector3f.XP.rotationDegrees(90F));
        poseStack.mulPose(Vector3f.YP.rotationDegrees(225F));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(-90F));

        // --- 3. 缩放与渲染 ---
        poseStack.scale(2.5F, 2.5F, 2.5F);

        // 强制全亮，确保视觉效果
        int packedLight = 15728880;
        ItemStack swordStack = new ItemStack(Items.IRON_SWORD);

        Minecraft.getInstance().getItemRenderer().renderStatic(
                swordStack,
                ItemTransforms.TransformType.NONE,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                event.getMultiBufferSource(),
                entityId
        );

        poseStack.popPose();
    }

    @SubscribeEvent
    public static void onKeyPressed(InputEvent.Key event) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            if (player.level.isClientSide()) {
                if (player.getMainHandItem().getItem() instanceof MekaTool mekaTool) {
                    ItemStack stack = player.getMainHandItem();
                    if (KeyBinding.DIGGING_SPEED_KEY.consumeClick()) {
                        if (mekaTool.getToolLevel(stack) == 0) {
                            STChannel.SendToServer(new MekaKeyBoardPacket(0));
                            player.sendSystemMessage(Component.translatable("tooltip.mekatool.mediummode"));
                        } else if (mekaTool.getToolLevel(stack) == 1) {
                            STChannel.SendToServer(new MekaKeyBoardPacket(1));
                            player.sendSystemMessage(Component.translatable("tooltip.mekatool.highmode"));
                        } else if (mekaTool.getToolLevel(stack) == 2) {
                            STChannel.SendToServer(new MekaKeyBoardPacket(2));
                            player.sendSystemMessage(Component.translatable("tooltip.mekatool.extrememode"));
                            player.sendSystemMessage(Component.translatable("tooltip.mekatool.extrememode.desc1"));
                        } else if (mekaTool.getToolLevel(stack) == 3) {
                            STChannel.SendToServer(new MekaKeyBoardPacket(3));
                            player.sendSystemMessage(Component.translatable("tooltip.mekatool.lowmode"));
                        }
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerJoinIn(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide) {
            if (event.getEntity() instanceof ServerPlayer player) {
                if (ModifierLevel.EachaArmorHasModifierlevel(player, solidarytinkerModifierMekEtsh.FLUX_ARMOR_STATIC_MODIFIER.getId())) {
                    IToolStackView helmet = ToolStack.from(player.getItemBySlot(EquipmentSlot.HEAD));
                    IToolStackView chest = ToolStack.from(player.getItemBySlot(EquipmentSlot.CHEST));
                    IToolStackView legs = ToolStack.from(player.getItemBySlot(EquipmentSlot.LEGS));
                    IToolStackView feet = ToolStack.from(player.getItemBySlot(EquipmentSlot.FEET));
                    float nowEnergy = FluxStorage.getEnergyStored(helmet) + FluxStorage.getEnergyStored(chest) + FluxStorage.getEnergyStored(legs) + FluxStorage.getEnergyStored(feet);
                    float TotalEnergy = FluxStorage.getMaxEnergyStored(helmet) + FluxStorage.getMaxEnergyStored(chest) + FluxStorage.getMaxEnergyStored(legs) + FluxStorage.getMaxEnergyStored(feet);
                    int EnergyLevel = Math.round(nowEnergy / TotalEnergy * 18F);
                    STChannel.SendToPlayer(new EnergyChangePacket(EnergyLevel), player);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onSoulgeConfig(InputEvent.Key event) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            if (player.level.isClientSide()) {
                if (KeyBinding.SOULGE_CONFIG.consumeClick()) {
                    var stack = player.getMainHandItem();
                    if (stack.getItem() instanceof SoulGe) {
                        var view = ToolStack.from(stack);
                        Minecraft.getInstance().setScreen(new SoulgeSettingScreen(view));
                    }
                }
            }
        }
    }
}
