package com.marth7th.solidarytinker.Util.Method;

import com.xiaoyue.tinkers_ingenuity.register.TIItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.LazyOptional;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import java.util.ArrayList;
import java.util.List;


public class ModifierLevel {

    public static int getSlotModifierLevel(LivingEntity entity, ModifierId modifierId,EquipmentSlot slot) {
        if (entity instanceof Player) {
            var stack = entity.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) return 0;
            ToolStack tool = ToolStack.from(stack);
            if (!tool.isBroken()) {
                return tool.getModifierLevel(modifierId);
            }
        }
        return 0;
    }

    public static int getEachHandsTotalModifierlevel(LivingEntity entity, ModifierId modifierId) {
       return getSlotModifierLevel(entity,modifierId,EquipmentSlot.MAINHAND)+getSlotModifierLevel(entity,modifierId,EquipmentSlot.OFFHAND);
    }

    public static boolean handsHaveModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return ModifierLevel.getEachHandsTotalModifierlevel(entity, modifierId) > 0;
    }


    public static boolean inventoryHasThisModifier(LivingEntity entity, ModifierId modifierId) {
        if (entity instanceof Player player) {
            for (ItemStack stack : player.getInventory().items) {
                if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE))continue;
                if (ModifierUtil.getModifierLevel(stack, modifierId) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    public static int getTotalArmorModifierlevel(LivingEntity entity, ModifierId modifierId) {
        int total =0;
        if (entity instanceof Player player) {
            for (ItemStack stack : player.getInventory().armor) {
                if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE))continue;
                var level=ModifierUtil.getModifierLevel(stack,modifierId);
                    total +=level;
            }
        }
        return total;
    }

    public static int getAllSlotModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return getTotalArmorModifierlevel(entity, modifierId) + getEachHandsTotalModifierlevel(entity, modifierId);
    }

    public static boolean eachArmorHasModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return ModifierLevel.getSlotModifierLevel(entity, modifierId,EquipmentSlot.HEAD) > 0
                && ModifierLevel.getSlotModifierLevel(entity, modifierId,EquipmentSlot.CHEST) > 0
                && ModifierLevel.getSlotModifierLevel(entity, modifierId,EquipmentSlot.LEGS) > 0
                && ModifierLevel.getSlotModifierLevel(entity, modifierId,EquipmentSlot.FEET) > 0;
    }

    public static boolean equipHasModifierLevel(LivingEntity entity, ModifierId modifierId) {
        return ModifierLevel.getTotalArmorModifierlevel(entity, modifierId) > 0 || ModifierLevel.handsHaveModifierLevel(entity, modifierId);
    }

    // Never keep a player alive through their capability. Logical client and server
    // use different threads. Read live slots and modifier NBT even within one tick.
    private static final ThreadLocal<WeakHashMap<Player, WeakReference<LazyOptional<ICuriosItemHandler>>>> CURIO_HANDLERS =
            ThreadLocal.withInitial(WeakHashMap::new);

    private static ICuriosItemHandler curios(Player player) {
        var cache = CURIO_HANDLERS.get();
        var reference = cache.get(player);
        var capability = reference == null ? null : reference.get();
        if (capability == null || !capability.isPresent()) {
            capability = CuriosApi.getCuriosHelper().getCuriosHandler(player);
            if (!capability.isPresent()) return null;
            cache.put(player, new WeakReference<>(capability));
        }
        return capability.resolve().orElse(null);
    }

    public static List<Modifier> getCurioModifierInstanceList(Player player, ModifierId modifier) {
        List<Modifier> modifiers = new ArrayList<>();
        var handler = curios(player);
        if (handler == null) return modifiers;
        for (ICurioStacksHandler slot : handler.getCurios().values()) {
            var stacks = slot.getStacks();
            for (int i = 0; i < slot.getSlots(); i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (!stack.isEmpty() && stack.is(TinkerTags.Items.MODIFIABLE)) {
                    modifiers.add(ToolStack.from(stack).getModifier(modifier).getModifier());
                }
            }
        }
        return modifiers;
    }

    public static int curioModifierLevel(LivingEntity entity, ModifierId modifierId) {
        if (!(entity instanceof Player player)) return 0;
        var handler = curios(player);
        if (handler == null) return 0;
        for (ICurioStacksHandler slot : handler.getCurios().values()) {
            var stacks = slot.getStacks();
            for (int i = 0; i < slot.getSlots(); i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                // Only the first ring counts, including when its level is zero.
                if (!stack.isEmpty() && stack.is(TIItems.TINKER_RING.get())) {
                    return ModifierUtil.getModifierLevel(stack, modifierId);
                }
            }
        }
        return 0;
    }
}
