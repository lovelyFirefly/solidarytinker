package com.marth7th.solidarytinker.Modifiers.armor;


import com.c2h6s.etshtinker.Modifiers.modifiers.etshmodifierfluxed;
import com.marth7th.solidarytinker.extend.superclass.FluxArmorModifier;
import com.marth7th.solidarytinker.register.SolidarytinkerToolstats;
import com.marth7th.solidarytinker.shelf.Network.Packet.EnergyChangePacket;
import com.marth7th.solidarytinker.shelf.Network.STChannel;
import com.marth7th.solidarytinker.shelf.energy.FluxStorage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.ArrayList;
import java.util.List;

public class FluxArmor extends FluxArmorModifier {
    public FluxArmor() {
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, this::LivingDamageEvent);
    }

    public void LivingDamageEvent(LivingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            var source=event.getSource();
            var sourceID=source.getMsgId();
            if(sourceID.equals("dementor")||sourceID.equals("dispell"))return;
            float originalDamage = event.getAmount();
            if (originalDamage <= 0) return;
            float originalMultiple = 1;
            float actuallyMultiple = 1;
            List<ToolStack> correctArmor = new ArrayList<>();
            for (ItemStack stack : player.getArmorSlots()) {
                if (stack.isEmpty() || !(stack.getItem() instanceof ModifiableArmorItem)) continue;
                if (ModifierUtil.getModifierLevel(stack, this.getId()) > 0) {
                    var tool = ToolStack.from(stack);
                    if (FluxStorage.getEnergyStored(tool) > 0) {
                        correctArmor.add(tool);
                    }
                }
            }
            if (correctArmor.isEmpty()) return;
            int armorCount = correctArmor.size();
            for (int i = 0; i < armorCount; i++) {
                originalMultiple *= 0.45f;
            }
            float absorbDamage = originalDamage * (1 - originalMultiple);
            int shouldCostFlux = (int) (absorbDamage / armorCount * 400f);
            for (ToolStack tool:correctArmor) {
                var currentStorage=FluxStorage.getEnergyStored(tool);
                if (currentStorage>= shouldCostFlux) {
                    actuallyMultiple*=0.45f;
                }
                else {
                    actuallyMultiple*=0.725f;
                }
                FluxStorage.removeEnergy(tool,shouldCostFlux,false,false);
            }
            event.setAmount(originalDamage * actuallyMultiple);
        }
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world, LivingEntity entity, int index, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        int etshEnergy = etshmodifierfluxed.getEnergyStored(tool);
        if (etshEnergy > 0 && notFull(tool)) {
            int trans = FluxStorage.checkTransport(tool);
            int currentStored = getEnergyStorage(tool);
            int maxStored = getMaxEnergyStorage(tool);
            int need = maxStored - currentStored;
            int maxTransfer = Math.min(need, trans);
            int actualTransfer = Math.min(maxTransfer, etshEnergy);
            if (actualTransfer > 0) {
                etshmodifierfluxed.removeEnergy(tool, actualTransfer, false, true);
                FluxStorage.receiveEnergy(tool, actualTransfer, false);
            }
        }
        if (entity instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.tickCount % 2 == 0) {
                IToolStackView helmet = ToolStack.from(serverPlayer.getItemBySlot(EquipmentSlot.HEAD));
                IToolStackView chest = ToolStack.from(serverPlayer.getItemBySlot(EquipmentSlot.CHEST));
                IToolStackView legs = ToolStack.from(serverPlayer.getItemBySlot(EquipmentSlot.LEGS));
                IToolStackView feet = ToolStack.from(serverPlayer.getItemBySlot(EquipmentSlot.FEET));
                float nowEnergy = FluxStorage.getEnergyStored(helmet) + FluxStorage.getEnergyStored(chest) + FluxStorage.getEnergyStored(legs) + FluxStorage.getEnergyStored(feet);
                float TotalEnergy = FluxStorage.getMaxEnergyStored(helmet) + FluxStorage.getMaxEnergyStored(chest) + FluxStorage.getMaxEnergyStored(legs) + FluxStorage.getMaxEnergyStored(feet);
                int EnergyLevel = Math.round(nowEnergy / TotalEnergy * 18F);
                STChannel.SendToPlayer(new EnergyChangePacket(EnergyLevel), serverPlayer);
            }
        }
    }

    private boolean notFull(IToolStackView view) {
        return getEnergyStorage(view) < getMaxEnergyStorage(view);
    }

    private int getEnergyStorage(IToolStackView view) {
        return view.getPersistentData().getInt(FluxStorage.STORED_ENERGY);
    }

    private int getMaxEnergyStorage(IToolStackView view) {
        int add = view.getStats().getInt(SolidarytinkerToolstats.ENERGY_CAPACITY);
        int base = view.getVolatileData().getInt(FluxStorage.MAX_ENERGY);
        return add + base;
    }

    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifierEntry, int amount, @Nullable LivingEntity livingEntity) {
        if (FluxStorage.getEnergyStored(tool) > 200 * amount) {
            return 0;
        }
        return amount;
    }
}
