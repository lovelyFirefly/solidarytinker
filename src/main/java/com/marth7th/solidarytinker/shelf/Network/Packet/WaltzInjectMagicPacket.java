package com.marth7th.solidarytinker.shelf.Network.Packet;

import com.marth7th.solidarytinker.register.solidarytinkerModifiers;
import com.marth7th.solidarytinker.register.solidarytinkerToolstats;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.RapierAffixes;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.RapierInjectConsume;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.ToolDataNBTCache;
import com.marth7th.solidarytinker.util.method.SearchTools;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class WaltzInjectMagicPacket {
    public WaltzInjectMagicPacket() {
    }

    public WaltzInjectMagicPacket(FriendlyByteBuf buf) {
    }

    public void ToByte(FriendlyByteBuf buf) {
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            ItemStack toolStack = player.getMainHandItem();
            if (toolStack.isEmpty() || !toolStack.is(TinkerTags.Items.MODIFIABLE)) return;
            ToolStack tool = ToolStack.from(toolStack);
            var data = tool.getPersistentData();
            int currentCount = data.getInt(ToolDataNBTCache.INJECT_COUNT);
            int max = tool.getStats().get(solidarytinkerToolstats.MAX_LEVEL).intValue();
            if (currentCount >= max) return;
            RapierInjectConsume currentTier = RapierInjectConsume.getByLevel(currentCount + 1);
            if (currentTier == null) {
                return;
            }
            Item ingredient = ForgeRegistries.ITEMS.getValue(currentTier.getItemLocation());
            if (ingredient == null || ingredient == Items.AIR) return;

            int requiredAmount = currentTier.getCost();
            int playerHas = player.getInventory().countItem(ingredient);
            if (playerHas < requiredAmount) {
                STChannel.sendToClient(new WaltzInjectResultPacket(new ResourceLocation("solidarytinker", "failed_no_items"), 0f));
                return;
            }
            RandomSource random = player.getRandom();
            List<RapierAffixes> pool = new ArrayList<>();
            int dynamicTotalWeight = 0;

            for (RapierAffixes affix : RapierAffixes.values()) {
                float currentValue = data.getFloat(affix.getLocation());
                if (!affix.isAtLimit(currentValue)) {
                    pool.add(affix);
                    dynamicTotalWeight += affix.getRoll();
                }
            }

            if (pool.isEmpty() || dynamicTotalWeight <= 0) return;

            RapierAffixes selected = pool.get(0);
            int targetRoll = random.nextInt(dynamicTotalWeight);
            int cursor = 0;
            for (RapierAffixes affix : pool) {
                cursor += affix.getRoll();
                if (targetRoll < cursor) {
                    selected = affix;
                    break;
                }
            }
            var inventory = player.getInventory();
            int remainingToDrain = requiredAmount;
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack invStack = inventory.getItem(i);
                if (invStack.is(ingredient)) {
                    int count = invStack.getCount();
                    int toTake = Math.min(count, remainingToDrain);
                    invStack.shrink(toTake);
                    remainingToDrain -= toTake;
                    if (remainingToDrain <= 0) break;
                }
            }
            boolean hasMari = tool.getModifierLevel(solidarytinkerModifiers.LUCK_MARI_STATIC_MODIFIER.getId()) > 0;
            float rolledValue = selected.getMin() + random.nextFloat() * (selected.getMax() - selected.getMin());
            if (hasMari) {
                rolledValue = rolledValue * 1.3f;
            }
            float existingValue = data.getFloat(selected.getLocation());
            float newValue = existingValue + rolledValue;
            data.putFloat(selected.getLocation(), newValue);
            data.putInt(ToolDataNBTCache.INJECT_COUNT, currentCount + 1);
            tool.rebuildStats();
            STChannel.sendToClient(new WaltzInjectResultPacket(selected.getLocation(), rolledValue));
            player.level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
        });
        return true;
    }
}
