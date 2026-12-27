package com.marth7th.solidarytinker.event.client;

import com.marth7th.solidarytinker.client.Cache.MikaStarRegistry;
import com.marth7th.solidarytinker.client.KeyBinding;
import com.marth7th.solidarytinker.client.Screen.SoulgeSettingScreen;
import com.marth7th.solidarytinker.client.Screen.WaltzMainScreen;
import com.marth7th.solidarytinker.shelf.Network.Packet.MekaKeyBoardPacket;
import com.marth7th.solidarytinker.shelf.Network.Packet.PerceptionWaltzPacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.tools.tinkeritem.MekaTool;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.PerceptionRapier;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.ToolDataNBTCache;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import static com.marth7th.solidarytinker.Solidarytinker.MOD_ID;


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
        float elapsed = (float) (currentTime - startTime) + partialTick;

        if (elapsed > 30.0F) {
            MikaStarRegistry.CLIENT_RENDER_MAP.remove(entityId);
            return;
        }

        float fallDuration = 20.0F;
        float progress = Math.min(elapsed / fallDuration, 1.0F);

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();

        float startH = 12.0F;
        float endH = entity.getBbHeight() + 0.5F;
        float currentH = Mth.lerp(progress * progress, startH, endH);
        poseStack.translate(0, currentH, 0);

        float cameraYaw = Minecraft.getInstance().getEntityRenderDispatcher().camera.getYRot();
        poseStack.mulPose(Vector3f.YP.rotationDegrees(-cameraYaw + 180F));

        float spinSpeed = 20.0F;
        poseStack.mulPose(Vector3f.YP.rotationDegrees(elapsed * spinSpeed));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(90F));
        poseStack.mulPose(Vector3f.YP.rotationDegrees(225F));
        poseStack.mulPose(Vector3f.XP.rotationDegrees(-90F));
        poseStack.scale(2.5F, 2.5F, 2.5F);

        int packedLight = 15728880;
        ItemStack swordStack = new ItemStack(Items.DIAMOND_SWORD);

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
    public static void onSoulgeConfig(InputEvent.Key event) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            if (player.level.isClientSide()) {
                if (KeyBinding.WEAPON_CONFIG.consumeClick()) {
                    var stack = player.getMainHandItem();
                    if (stack.getItem() instanceof SoulGe) {
                        // 任意魂戈都能打开配置界面，具体可选模式由词条决定
                        Minecraft.getInstance().setScreen(new SoulgeSettingScreen(ToolStack.from(stack)));
                    }else if(stack.getItem() instanceof PerceptionRapier){
                        var view=ToolStack.from(stack);
                        CompoundTag killsTag = view.getPersistentData().getCompound(ToolDataNBTCache.kill_stats);
                        Minecraft.getInstance().setScreen(new WaltzMainScreen(stack,killsTag));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        MikaStarRegistry.CLIENT_RENDER_MAP.clear();
    }

    /**
     * 感知刺剑的斩击不再走右键实体，而是「视线正对合法生物 + 按下 X 键」触发：
     * 客户端只负责把准星指到的那只生物 id 发给服务端，效果与校验全部在服务端完成。
     */
    @SubscribeEvent
    public static void onPerceptionWaltzKey(InputEvent.Key event) {
        if (event.getAction() != GLFW.GLFW_PRESS) return;
        if (!KeyBinding.PERCEPTION_WALTZ.isActiveAndMatches(InputConstants.getKey(event.getKey(), event.getScanCode()))) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || !player.level.isClientSide) return;
        if (!(player.getMainHandItem().getItem() instanceof PerceptionRapier)) return;
        // 与服务端同一口径：用 Forge 触及距离做视线锁定，而不是原版较短距离的 hitResult
        LivingEntity target = PerceptionRapier.findLookTarget(player);
        if (target == null || target == player || !target.isAlive()) return;
        STChannel.SendToServer(new PerceptionWaltzPacket(target.getId()));
        // 按下 X 时本地先挥一次剑，不等服务端广播，避免动作延迟
        player.swing(InteractionHand.MAIN_HAND);
    }
}
