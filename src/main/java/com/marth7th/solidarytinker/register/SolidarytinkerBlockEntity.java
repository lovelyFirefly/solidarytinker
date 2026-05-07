package com.marth7th.solidarytinker.register;

import com.marth7th.solidarytinker.entity.AdvancedTinkerStationBlock;
import com.marth7th.solidarytinker.entity.AdvancedTinkerStationBlockEntity;
import com.marth7th.solidarytinker.solidarytinker;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.item.RetexturedBlockItem;
import slimeknights.mantle.registration.deferred.BlockEntityTypeDeferredRegister;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.config.Config;
import slimeknights.tconstruct.common.registration.BlockDeferredRegisterExtension;
import slimeknights.tconstruct.shared.block.TableBlock;
import slimeknights.tconstruct.tables.item.TableBlockItem;

import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

import static slimeknights.tconstruct.common.TinkerModule.TAB_GENERAL;

public class SolidarytinkerBlockEntity {

    protected static final BlockDeferredRegisterExtension BLOCKS = new BlockDeferredRegisterExtension(solidarytinker.MOD_ID);
    protected static final BlockEntityTypeDeferredRegister BLOCK_ENTITIES = new BlockEntityTypeDeferredRegister(solidarytinker.MOD_ID);

    protected static BlockBehaviour.Properties builder(Material material, SoundType soundType) {
        return Block.Properties.of(material).sound(soundType);
    }
    private static final Block.Properties METAL_TABLE = builder(Material.HEAVY_METAL, SoundType.ANVIL).requiresCorrectToolForDrops().strength(5.0F, 1200.0F).noOcclusion();
    protected static final Item.Properties GENERAL_PROPS = new Item.Properties().tab(TAB_GENERAL);

    private static final BiFunction<TagKey<Item>, BooleanSupplier, Function<Block, RetexturedBlockItem>> RETEXTURED_BLOCK_ITEM = (tag, cond) -> block -> new TableBlockItem(block, tag, GENERAL_PROPS, cond);

    public static final ItemObject<TableBlock> ADVANCED_TINKER_STATION = BLOCKS.register("advanced_tinkers_anvil", () -> new AdvancedTinkerStationBlock(METAL_TABLE, 6), RETEXTURED_BLOCK_ITEM.apply(TinkerTags.Items.ANVIL_METAL, Config.COMMON.showAllAnvilVariants::get));
    public static final RegistryObject<BlockEntityType<AdvancedTinkerStationBlockEntity>> ADVANCED_TINKER_STATION_TITLE =
            BLOCK_ENTITIES.register("advanced_tinker_station",
                    (pos, state) -> new AdvancedTinkerStationBlockEntity(pos, state, 8),
                    builder -> builder.add(ADVANCED_TINKER_STATION.get())
            );
    public static void register(IEventBus bus){
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
    }
}
