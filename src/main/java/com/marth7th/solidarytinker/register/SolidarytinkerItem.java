package com.marth7th.solidarytinker.register;

import com.marth7th.solidarytinker.Items.ChargedBread;
import com.marth7th.solidarytinker.Items.CrystalBrain;
import com.marth7th.solidarytinker.Items.ViolaneItem;
import com.marth7th.solidarytinker.Items.common.FirstAddItem;
import com.marth7th.solidarytinker.Items.ingot.*;
import com.marth7th.solidarytinker.tools.Stats.CoreBatteryMaterialStats;
import com.marth7th.solidarytinker.tools.Stats.PerceptionCoreStats;
import com.marth7th.solidarytinker.tools.Stats.SoulGeHeartMaterialStats;
import com.marth7th.solidarytinker.tools.tinkeritem.*;
import com.marth7th.solidarytinker.tools.tinkeritem.Rapier.PerceptionRapier;
import com.marth7th.solidarytinker.tools.tinkeritem.Soulge.SoulGe;
import com.marth7th.solidarytinker.tools.toolDefinitions;
import com.marth7th.solidarytinker.Util.Compound.DynamicComponentUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.tconstruct.common.registration.CastItemObject;
import slimeknights.tconstruct.common.registration.ItemDeferredRegisterExtension;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.item.armor.ModifiableArmorItem;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.tools.item.ArmorSlotType;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;
import slimeknights.tconstruct.tools.stats.StatlessMaterialStats;

import java.util.List;

import static com.marth7th.solidarytinker.Solidarytinker.MOD_ID;


public class SolidarytinkerItem {
    private static final ItemDeferredRegisterExtension OTHER_ITEM = new ItemDeferredRegisterExtension(MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final ItemDeferredRegisterExtension ModifiableArmor = new ItemDeferredRegisterExtension(MOD_ID);
    private static final Item.Properties INGOT = (new Item.Properties()).tab(SolidarytinkerTab.MATERIALS).stacksTo(64);
    private static final Item.Properties TOOL = (new Item.Properties()).tab(SolidarytinkerTab.TOOL).stacksTo(1);
    private static final Item.Properties PART = (new Item.Properties()).tab(SolidarytinkerTab.TOOL).stacksTo(64);
    private static final Item.Properties CASTS = (new Item.Properties()).tab(SolidarytinkerTab.CASTS).stacksTo(64);
    public static final CastItemObject trident_head_cast = OTHER_ITEM.registerCast("trident_head", CASTS);
    public static final CastItemObject key_cast = OTHER_ITEM.registerCast("key", CASTS);
    public static final RegistryObject<Item> leadamalgamation_ingot = ITEMS.register("leadamalgamation_ingot", () -> new Item(INGOT));
    public static final RegistryObject<ModifiableItem> trident = ITEMS.register("trident", () -> new Trident(TOOL, toolDefinitions.TRIDENT));
    public static final RegistryObject<ModifiableItem> soulge = ITEMS.register("soulge", () -> new SoulGe(TOOL, toolDefinitions.Soulge));
    public static final EnumObject<ArmorSlotType, ModifiableArmorItem> energy_plate = ModifiableArmor.registerEnum("energy_plate", ArmorSlotType.values(), type -> new EnergyPlateArmor(toolDefinitions.ENERGY_PLATE, type, TOOL));
    public static final RegistryObject<Item> takeru = ITEMS.register("takeru", () -> new takeru(INGOT));
    public static final RegistryObject<Item> dwarf_ingot = ITEMS.register("dwarf_ingot", () -> new dwarf_ingot(INGOT));
    public static final RegistryObject<Item> bloodmeat_ingot = ITEMS.register("bloodmeat_ingot", () -> new bloodmeat_ingot(INGOT));
    public static final RegistryObject<Item> hoshino_ingot = ITEMS.register("hoshino_ingot", () -> new HoshinoIngot(INGOT));
    public static final RegistryObject<ToolPartItem> mining_core = ITEMS.register("mining_core", () -> new ToolPartItem(PART, StatlessMaterialStats.BINDING.getIdentifier()));
    public static final RegistryObject<ToolPartItem> soulge_heart = ITEMS.register("soulge_heart", () -> new ToolPartItem(PART, SoulGeHeartMaterialStats.ID));
    public static final RegistryObject<ToolPartItem> core_battery = ITEMS.register("core_battery", () -> new ToolPartItem(PART, CoreBatteryMaterialStats.ID));
    public static final RegistryObject<ToolPartItem> perception_core = ITEMS.register("perception_core", () -> new ToolPartItem(PART, PerceptionCoreStats.ID));
    public static final RegistryObject<ToolPartItem> trident_head = ITEMS.register("trident_head", () -> new ToolPartItem(PART, HeadMaterialStats.ID));
    public static final RegistryObject<ModifiableItem> mekatool = ITEMS.register("mekatool", () -> new MekaTool(TOOL, toolDefinitions.MEKATOOL));
    public static final RegistryObject<ModifiableItem> ElectricBatons = ITEMS.register("electric_batons", () -> new ElectricBatons(TOOL, toolDefinitions.electric_batons));
    public static final RegistryObject<ModifiableItem> perception_rapier = ITEMS.register("perception_rapier", () -> new PerceptionRapier(TOOL, toolDefinitions.perception_rapier));
    public static final RegistryObject<Item> icefantasy_ingot = ITEMS.register("icefantasy_ingot", () -> new icefantasy_ingot(INGOT));
    public static final RegistryObject<Item> kemo33 = ITEMS.register("kemo33", () -> new kemo33(INGOT));
    public static final RegistryObject<Item> magicuranium_ingot = ITEMS.register("magicuranium_ingot", () -> new Item(INGOT));
    public static final RegistryObject<Item> heavy_armor_steel_ingot = ITEMS.register("heavy_armor_steel_ingot", () -> new Item(INGOT));
    public static final RegistryObject<Item> violane = ITEMS.register("violane", ViolaneItem::new);
    public static final RegistryObject<Item> crystal_brain = ITEMS.register("crystal_brain", CrystalBrain::new);
    public static final RegistryObject<Item> damascus_steel_ingot = ITEMS.register("damascus_steel_ingot", () -> new Item(INGOT));
    public static final RegistryObject<Item> saint_chief_ingot = ITEMS.register("saint_chief_ingot", () -> new Item(INGOT));
    public static final RegistryObject<Item> experience_steel_ingot = ITEMS.register("experience_steel_ingot", () -> new Item(INGOT));
    public static final RegistryObject<Item> extremelycoldsteel_ingot = ITEMS.register("extremelycoldsteel_ingot", () -> new Item(INGOT));
    public static final RegistryObject<BlockItem> dwarf_block = ITEMS.register("dwarf_block", () -> new BlockItem(SolidarytinkerBlock.dwarf_block.get(), INGOT));
    public static final RegistryObject<Item> cold_chroma_alloy_ingot = ITEMS.register("cold_chroma_alloy_ingot", () -> new Item(INGOT));
    public static final RegistryObject<Item> first_add_item = ITEMS.register("first_add_item", FirstAddItem::new);
    public static final RegistryObject<Item> basePattern = ITEMS.register("basepattern",()-> new Item(INGOT));
    public static final RegistryObject<Item> perception_gem = ITEMS.register("perception_gem",()-> new Item(INGOT));
    public static final RegistryObject<Item> alid_ingot = ITEMS.register("alid_ingot",()-> new Item(INGOT));
    public static final RegistryObject<Item> charged_bread = ITEMS.register("charged_bread", ChargedBread::new);
    public static final RegistryObject<Item> evilshine_ingot = ITEMS.register("evilshine_ingot",()-> new Item(INGOT));


    public static final RegistryObject<Item> blast_burner = ITEMS.register("blast_burner", () -> new Item(INGOT) {
        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(Component.translatable("text.solidarytinker.solidarytinkeritem.over_10_000_haavk").withStyle(style -> style.withColor(0xaa00ff)));
        }
    });
    public static final RegistryObject<Item> elysia = ITEMS.register("elysia_ingot", () -> new Item(INGOT) {
        @Override
        public Component getName(ItemStack p_41458_) {
            return Component.translatable("text.solidarytinker.solidarytinkeritem.elysia").withStyle(style -> style.withColor(0xffaaff));
        }

        @Override
        public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltipComponents, TooltipFlag pIsAdvanced) {
            pTooltipComponents.add(DynamicComponentUtil.scrollColorfulText.getColorfulText(Component.translatable("text.solidarytinker.solidarytinkeritem.a_gentle_hand_catches").getString(), null, new int[]{0xffd0f8, 0xffaaff, 0xed8eff}, 20, 20, false));
        }
    });
    public static final RegistryObject<ToolTipedIngot> lochi_mari_ingot = ITEMS.register("lochi_mari_ingot", () -> new ToolTipedIngot(INGOT, 0xffaa7f,
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.art_by").withStyle(style -> style.withColor(0x83ffff)),
                    Component.translatable("text.solidarytinker.solidarytinkeritem.hold_shift_for_acquisition").withStyle(style -> style.withColor(0x99ffb6))),
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.it_s_an_orange").withStyle(style -> style.withColor(0xffc89b)),
                    Component.translatable("text.solidarytinker.solidarytinkeritem.build_a_beacon_pyramid").withStyle(style -> style.withColor(0xffc89b))),
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.the_cat_is_only").withStyle(style -> style.withColor(0xcafbff))
            )));
    public static final RegistryObject<ToolTipedIngot> sport_lochi_mari_ingot = ITEMS.register("sport_lochi_mari_ingot", () -> new ToolTipedIngot(INGOT, 0xffaa7f,
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.art_by").withStyle(style -> style.withColor(0x83ffff)),
                    Component.translatable("text.solidarytinker.solidarytinkeritem.hold_shift_for_acquisition").withStyle(style -> style.withColor(0x99ffb6))),
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.sometimes_it_helps_to").withStyle(style -> style.withColor(0xffc89b))),
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.hm_what_were_you").withStyle(style -> style.withColor(0xcafbff))
            )));
    public static final RegistryObject<ToolTipedIngot> llk_ingot = ITEMS.register("llk_ingot", () -> new ToolTipedIngot(INGOT, 0xcb63ff,
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.art_by_su_chacha").withStyle(style -> style.withColor(0xcb63ff)),
                    Component.translatable("text.solidarytinker.solidarytinkeritem.hold_alt_for_an").withStyle(style -> style.withColor(0x99ffb6))),
            List.of(),
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.luluka_is_just_a").withStyle(style -> style.withColor(0xcb63ff))
            )));
    public static final RegistryObject<ToolTipedIngot> mika_ingot = ITEMS.register("mika_ingot", () -> new ToolTipedIngot(INGOT, 0xfbbeff,
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.contributor_material_by_su").withStyle(style -> style.withColor(0xfbbeff)),
                    Component.translatable("text.solidarytinker.solidarytinkeritem.hold_alt_for_an").withStyle(style -> style.withColor(0xfbbeff))),
            List.of(),
            List.of(Component.translatable("text.solidarytinker.solidarytinkeritem.this_contributor_is_an").withStyle(style -> style.withColor(0xfbbeff))
            )));

    public static void register(IEventBus bus){
        ITEMS.register(bus);
        OTHER_ITEM.register(bus);
    }
}
