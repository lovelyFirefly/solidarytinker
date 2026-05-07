package com.marth7th.solidarytinker.entity;

import com.marth7th.solidarytinker.register.SolidarytinkerBlockEntity;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemHandlerHelper;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.helper.TooltipUtil;
import slimeknights.tconstruct.shared.inventory.ConfigurableInvWrapperCapability;
import slimeknights.tconstruct.tables.block.entity.inventory.LazyResultContainer;
import slimeknights.tconstruct.tables.block.entity.table.RetexturedTableBlockEntity;
import slimeknights.tconstruct.tables.network.UpdateTinkerStationRecipePacket;

import javax.annotation.Nullable;

public class AdvancedTinkerStationBlockEntity extends RetexturedTableBlockEntity implements LazyResultContainer.ILazyCrafter {
    public static final int TINKER_SLOT = 0;
    public static final int INPUT_SLOT_START = 1;

    private static final Component NAME = TConstruct.makeTranslation("gui", "advanced_tinker_station");

    @Nullable @Getter
    private ITinkerStationRecipe lastRecipe;
    @Getter
    private final LazyResultContainer craftingResult;
    private final AdvancedTinkerStationContainerWrapper inventoryWrapper;

    @Nullable @Getter
    private Component currentError = null;
    @Getter
    private String itemName = "";

    public AdvancedTinkerStationBlockEntity(BlockPos pos, BlockState state, int slots) {
        super(SolidarytinkerBlockEntity.ADVANCED_TINKER_STATION_TITLE.get(), pos, state, NAME, slots);

        this.inventoryWrapper = new AdvancedTinkerStationContainerWrapper(this);
        this.craftingResult = new LazyResultContainer(this);

        this.itemHandler = new ConfigurableInvWrapperCapability(this, false, false);
    }

    public int getInputCount() {
        return getContainerSize() - 3;
    }

    public int getPatternSlotIndex() {
        return INPUT_SLOT_START + getInputCount();
    }

    /** 获取结果槽的物理索引（用于数据存储，逻辑上由 craftingResult 处理） */
    public int getResultSlotIndex() {
        return getPatternSlotIndex() + 1;
    }

    @Override
    public AbstractContainerMenu createMenu(int menuId, Inventory playerInventory, Player playerEntity) {
        return new AdvancedTinkerStationContainerMenu(menuId, playerInventory, this);
    }

    @Override
    public @NotNull ItemStack calcResult(@Nullable Player player) {
        // 移除 isClientSide 的拦截，允许客户端计算预览
        if (this.level == null) return ItemStack.EMPTY;

        ItemStack result = ItemStack.EMPTY;
        this.currentError = null;

        RecipeManager manager = this.level.getRecipeManager();
        ITinkerStationRecipe recipe = lastRecipe;

        // 1. 配方匹配逻辑
        // 注意：inventoryWrapper 必须确保在客户端也能读取到正确的 Container 内容
        if (recipe == null || !recipe.matches(this.inventoryWrapper, this.level)) {
            recipe = manager.getRecipeFor(TinkerRecipeTypes.TINKER_STATION.get(), this.inventoryWrapper, this.level).orElse(null);
        }

        if (recipe != null) {
            // 只有在服务端才执行同步包的发送
            if (!this.level.isClientSide && lastRecipe != recipe) {
                this.lastRecipe = recipe;
                this.syncToRelevantPlayers(this::syncRecipe);
            } else if (this.level.isClientSide) {
                // 客户端记录当前匹配的配方，用于渲染
                this.lastRecipe = recipe;
            }

            RecipeResult<ItemStack> validatedResult = recipe.getValidatedResult(this.inventoryWrapper);
            if (validatedResult.isSuccess()) {
                result = validatedResult.getResult().copy();
            } else if (validatedResult.hasError()) {
                this.currentError = validatedResult.getMessage();
            }
        } else {
            this.lastRecipe = null;
        }

        // 2. 处理重命名预览
        if (!result.isEmpty() && !itemName.isEmpty()) {
            TooltipUtil.setDisplayName(result, itemName);
        }

        return result;
    }

    @Override
    public void onCraft(Player player, ItemStack result, int amount) {
        if (amount == 0 || this.lastRecipe == null || this.level == null) return;
        // 播放声音
        this.playCraftSound(player);

        // 更新输入物品（扣除材料）
        this.inventoryWrapper.setPlayer(player);
        this.lastRecipe.updateInputs(result, inventoryWrapper, !level.isClientSide);
        this.inventoryWrapper.setPlayer(null);

        // 特殊处理工具槽的消耗逻辑
        ItemStack tinkerable = this.getItem(TINKER_SLOT);
        if (!tinkerable.isEmpty()) {
            int shrink = lastRecipe.shrinkToolSlotBy();
            if (tinkerable.getCount() <= shrink) {
                this.setItem(TINKER_SLOT, ItemStack.EMPTY);
            } else {
                this.setItem(TINKER_SLOT, ItemHandlerHelper.copyStackWithSize(tinkerable, tinkerable.getCount() - shrink));
            }
        }

        // 每次合成完成后清空自定义名称
        this.itemName = "";
    }

    @Override
    public void setItem(int slot, ItemStack itemstack) {
        super.setItem(slot, itemstack);
        // 当槽位改变时，清空结果缓存并刷新包装器
        this.craftingResult.clearContent();
        this.inventoryWrapper.refreshInput(slot);
    }

    /** 同步配方给玩家 */
    public void syncRecipe(Player player) {
        if (this.lastRecipe != null && this.level != null && !this.level.isClientSide && player instanceof ServerPlayer server) {
            TinkerNetwork.getInstance().sendTo(new UpdateTinkerStationRecipePacket(this.worldPosition, this.lastRecipe), server);
        }
    }

    public void setItemName(String name) {
        this.itemName = name;
        this.craftingResult.clearContent();
        if (this.level != null && this.level.isClientSide) {
            // 这一步能确保 UI 上的物品名字立刻变动
            this.calcResult(null);
        }
    }
}

