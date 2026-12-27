package com.marth7th.solidarytinker.register;

import com.marth7th.solidarytinker.Modifiers.Both.*;
import com.marth7th.solidarytinker.Modifiers.Tool.*;
import com.marth7th.solidarytinker.Modifiers.Tool.OrdinaryEssence;
import com.marth7th.solidarytinker.Modifiers.Tool.Soulge.*;
import com.marth7th.solidarytinker.Modifiers.armor.*;
import com.marth7th.solidarytinker.Modifiers.battle.Uncategorized.Pilgrimage;
import com.marth7th.solidarytinker.Modifiers.battle.biomancy.Corrode;
import com.marth7th.solidarytinker.Modifiers.battle.biomancy.Swell;
import com.marth7th.solidarytinker.Modifiers.battle.common.*;
import com.marth7th.solidarytinker.Modifiers.battle.hidden.Release;
import com.marth7th.solidarytinker.Modifiers.battle.hidden.nos;
import com.marth7th.solidarytinker.Modifiers.battle.hidden.test;
import com.marth7th.solidarytinker.Modifiers.battle.mme.*;
import com.marth7th.solidarytinker.Modifiers.battle.technology.*;
import com.marth7th.solidarytinker.Util.ModloadCotext;
import net.minecraftforge.eventbus.api.IEventBus;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

import static com.marth7th.solidarytinker.Solidarytinker.MOD_ID;

public class SolidarytinkerModifiers {
    private static final ModifierDeferredRegister COMMON_MODIFIERS = ModifierDeferredRegister.create(MOD_ID);
    private static final ModifierDeferredRegister L2 = ModifierDeferredRegister.create(MOD_ID);
    public static final StaticModifier<nos> NOS_STATIC_MODIFIER = COMMON_MODIFIERS.register("nos", nos::new);   //测试
    public static final StaticModifier<Protonation> PROTONATION_STATIC_MODIFIER = COMMON_MODIFIERS.register("protonation", Protonation::new);   //测试
    public static final StaticModifier<DarkStar> DARKSTAR_STATIC_MODIFIER = COMMON_MODIFIERS.register("darkstar", DarkStar::new);   //暗星
    public static final StaticModifier<SuperBlazing> SUPERBLAZING_STATIC_MODIFIER = COMMON_MODIFIERS.register("superblazing", SuperBlazing::new);   //炽焰
    public static final StaticModifier<Collapse> COLLAPSE_STATIC_MODIFIER = COMMON_MODIFIERS.register("collapse", Collapse::new);   //坍缩
    public static final StaticModifier<NeverEnd> NEVEREND_STATIC_MODIFIER = COMMON_MODIFIERS.register("neverend", NeverEnd::new);   //永不休止
    public static final StaticModifier<Reliable> RELIABLE_STATIC_MODIFIER = COMMON_MODIFIERS.register("reliable", Reliable::new);   //可靠
    public static final StaticModifier<SandBless> SAND_BLESS_STATIC_MODIFIER = COMMON_MODIFIERS.register("sandbless", SandBless::new);//沙海祝福
    public static final StaticModifier<SandStrom> SANDSTROM_STATIC_MODIFIER = COMMON_MODIFIERS.register("sandstrom", SandStrom::new);   //沙海守望
    public static final StaticModifier<AbsoluteJustice> ABSOLUTEJUSTICE_STATIC_MODIFIER = COMMON_MODIFIERS.register("absolutejustice", AbsoluteJustice::new);   //绝对正义
    public static final StaticModifier<TacticsProtect> TACTICSPROTECT_STATIC_MODIFIER = COMMON_MODIFIERS.register("tacticsprotect", TacticsProtect::new);   //战术防御
    public static final StaticModifier<Ancientocean> ANCIENTOCEAN_STATIC_MODIFIER = COMMON_MODIFIERS.register("ancientocean", Ancientocean::new);   //古海孑遗
    public static final StaticModifier<DeepOceanBlessing> DEEPOCEANBLESSING_STATIC_MODIFIER = COMMON_MODIFIERS.register("deepoceanblessing", DeepOceanBlessing::new);   //深海恩惠
    public static final StaticModifier<DeepOceanEcho> DEEPOCEANECHO_STATIC_MODIFIER = COMMON_MODIFIERS.register("deepoceanecho", DeepOceanEcho::new);   //深海回声
    public static final StaticModifier<DeepOceanProtect> DEEPOCEANPROTECT_STATIC_MODIFIER = COMMON_MODIFIERS.register("deepoceanprotect", DeepOceanProtect::new);   //深海加护
    public static final StaticModifier<TheFood> THEFOOD_STATIC_MODIFIER = COMMON_MODIFIERS.register("thefood", TheFood::new);   //厨神
    public static final StaticModifier<InHeart> INHEART_STATIC_MODIFIER = COMMON_MODIFIERS.register("inheart", InHeart::new);   //本心
    public static final StaticModifier<RemoveRadition> REMOVERADITION_STATIC_MODIFIER = COMMON_MODIFIERS.register("removeradition", RemoveRadition::new);//变辐侠
    public static final StaticModifier<Clean> CLEAN_STATIC_MODIFIER = COMMON_MODIFIERS.register("clean", Clean::new);   //净化
    public static final StaticModifier<UncannyValley> UNCANNYVALLEY_STATIC_MODIFIER = COMMON_MODIFIERS.register("uncannyvalley", UncannyValley::new);//恐怖谷效应
    public static final StaticModifier<AngelFox> ANGELFOX_STATIC_MODIFIER = COMMON_MODIFIERS.register("angelfox", AngelFox::new);   //天使狐
    public static final StaticModifier<VoraciousFox> VORACIOUSFOX_STATIC_MODIFIER = COMMON_MODIFIERS.register("voraciousfox", VoraciousFox::new);   //贪吃狐
    public static final StaticModifier<ExperienceKiller> EXPRIENCEKILLER_STATIC_MODIFIER = COMMON_MODIFIERS.register("experiencekiller", ExperienceKiller::new);   //经验杀手
    public static final StaticModifier<ExperienceProtect> EXPERIENCEPROTECT_STATIC_MODIFIER = COMMON_MODIFIERS.register("experienceprotect", ExperienceProtect::new);   //经验防护
    public static final StaticModifier<Crushing> CRUSHING_STATIC_MODIFIER = COMMON_MODIFIERS.register("crushing", Crushing::new);   //碾压
    public static final StaticModifier<Ignore> IGNORE_STATIC_MODIFIER = COMMON_MODIFIERS.register("ignore", Ignore::new);   //无视
    public static final StaticModifier<Swell> SWELL_STATIC_MODIFIER = COMMON_MODIFIERS.register("swell", Swell::new);   //膨胀
    public static final StaticModifier<Corrode> CORRODE_STATIC_MODIFIER = COMMON_MODIFIERS.register("corrode", Corrode::new);   //侵蚀
    public static final StaticModifier<Elasticity> ELASTICITY_STATIC_MODIFIER = COMMON_MODIFIERS.register("elasticity", Elasticity::new);//弹性
    public static final StaticModifier<Release> RELEASE_STATIC_MODIFIER = COMMON_MODIFIERS.register("release", Release::new);   //弹性
    public static final StaticModifier<SeaBless> SEABLESS_STATIC_MODIFIER = COMMON_MODIFIERS.register("seabless", SeaBless::new);   //海神赐福
    public static final StaticModifier<Riptide> RIPTIDE_STATIC_MODIFIER = COMMON_MODIFIERS.register("riptide", Riptide::new);   //激流
    public static final StaticModifier<crcs> CRCS_STATIC_MODIFIER = COMMON_MODIFIERS.register("crcs", crcs::new);   //风雨无阻
    public static final StaticModifier<Injured> INJURED_STATIC_MODIFIER = COMMON_MODIFIERS.register("injured", Injured::new);   //重伤
    public static final StaticModifier<ExtremelyCold> EXTREMELYCOLD_STATIC_MODIFIER = COMMON_MODIFIERS.register("extremelycold", ExtremelyCold::new);   //极寒
    public static final StaticModifier<Brittle> BRITTLE_STATIC_MODIFIER = COMMON_MODIFIERS.register("brittle", Brittle::new);   //脆质化
    public static final StaticModifier<ColdFetters> COLDFETTERS_STATIC_MODIFIER = COMMON_MODIFIERS.register("coldfetters", ColdFetters::new);
    public static final StaticModifier<ColdShield> COLD_SHIELD_STATIC_MODIFIER = COMMON_MODIFIERS.register("coldshield", ColdShield::new);
    public static final StaticModifier<Loyal> LOYAL_STATIC_MODIFIER = COMMON_MODIFIERS.register("loyal", Loyal::new);   //忠诚
    public static final StaticModifier<Lightningbolt> LIGHTNINGBOLT_STATIC_MODIFIER = COMMON_MODIFIERS.register("lightningbolt", Lightningbolt::new);   //引雷
    public static final StaticModifier<test> TEST_STATIC_MODIFIER = COMMON_MODIFIERS.register("test", test::new);   //测试
    public static final StaticModifier<Swift> Swift = COMMON_MODIFIERS.register("swift", Swift::new);   //迅捷
    public static final StaticModifier<SwiftArmor> SWIFT_ARMOR_STATIC_MODIFIER = COMMON_MODIFIERS.register("swiftarmor", SwiftArmor::new);   //迅捷
    public static final StaticModifier<HighCa> HighCa = COMMON_MODIFIERS.register("highca", HighCa::new);   //迅捷
    public static final StaticModifier<Pilgrimage> pilgrimage = COMMON_MODIFIERS.register("pilgrimage", Pilgrimage::new);
    public static final StaticModifier<ArmorCoating> armorcoating = COMMON_MODIFIERS.register("armorcoating", ArmorCoating::new);
    public static final StaticModifier<Sophisticated> sophisticated = COMMON_MODIFIERS.register("sophisticated", Sophisticated::new);//精良
    public static final StaticModifier<ElectricBatonsCore> electricBatonsCoreStaticModifier = COMMON_MODIFIERS.register("electricbatonscore", ElectricBatonsCore::new);//能量核心
    public static final StaticModifier<EnergyPowerFul> ENERGY_POWER_FUL_STATIC_MODIFIER = COMMON_MODIFIERS.register("energypowerful", EnergyPowerFul::new);//能量充沛
    public static final StaticModifier<FastCharge> FAST_CHARGE_STATIC_MODIFIER = COMMON_MODIFIERS.register("fastcharge", FastCharge::new);//快速蓄能
    public static final StaticModifier<DeadlyRhythm> DEADLY_RHYTHM_STATIC_MODIFIER = COMMON_MODIFIERS.register("deadlyrhythm", DeadlyRhythm::new);//致命节奏
    public static final StaticModifier<NoLevelsModifier> reisaHaloStaticModifier = COMMON_MODIFIERS.register("reisahalo", NoLevelsModifier::new);//光环
    public static final StaticModifier<NoLevelsModifier> azusaHaloStaticModifier = COMMON_MODIFIERS.register("azusahalo", NoLevelsModifier::new);//光环
    public static final StaticModifier<NoLevelsModifier> natsuHaloStaticModifier = COMMON_MODIFIERS.register("natsuhalo", NoLevelsModifier::new);//光环
    public static final StaticModifier<NoLevelsModifier> al1sHaloStaticModifier = COMMON_MODIFIERS.register("al1shalo", NoLevelsModifier::new);//光环
    public static final StaticModifier<ElysiaMagic> ELYSIA_MAGIC_STATIC_MODIFIER = COMMON_MODIFIERS.register("elysiamagic", ElysiaMagic::new);
    public static final StaticModifier<Wtf> WTF_STATIC_MODIFIER = COMMON_MODIFIERS.register("wtf", Wtf::new);
    public static final StaticModifier<StartEnd> START_END_STATIC_MODIFIER = COMMON_MODIFIERS.register("startend", StartEnd::new);
    public static final StaticModifier<Hve> HVE_STATIC_MODIFIER = COMMON_MODIFIERS.register("hve", Hve::new);

    public static final StaticModifier<Detective> DETECTIVE_STATIC_MODIFIER = COMMON_MODIFIERS.register("detective", Detective::new);
    public static final StaticModifier<MagicShield> MAGIC_SHIELD_STATIC_MODIFIER = COMMON_MODIFIERS.register("magicshield", MagicShield::new);
    public static final StaticModifier<HealHalo> HEAL_HALO_STATIC_MODIFIER = COMMON_MODIFIERS.register("healhalo", HealHalo::new);
    public static final StaticModifier<OverLoadHeal> OVER_LOAD_HEAL_STATIC_MODIFIER = COMMON_MODIFIERS.register("overloadheal", OverLoadHeal::new);
    public static final StaticModifier<Liberation> LIBERATION_STATIC_MODIFIER = COMMON_MODIFIERS.register("liberation", Liberation::new);
    public static final StaticModifier<LightShield> LIGHT_SHIELD_STATIC_MODIFIER = COMMON_MODIFIERS.register("lightshield", LightShield::new);
    public static final StaticModifier<LittleCat> LITTLE_CAT_STATIC_MODIFIER = COMMON_MODIFIERS.register("littlecat", LittleCat::new);

    public static final StaticModifier<VoidTouch> VOID_TOUCH_STATIC_MODIFIER = COMMON_MODIFIERS.register("voidtouch", VoidTouch::new);
    public static final StaticModifier<MikaStar> MIKA_STAR_STATIC_MODIFIER = COMMON_MODIFIERS.register("mikastar", MikaStar::new);
    public static final StaticModifier<StarTec> STAR_TEC_STATIC_MODIFIER = COMMON_MODIFIERS.register("startec", StarTec::new);
    public static final StaticModifier<Benedictio> BENEDICTIO_STATIC_MODIFIER = COMMON_MODIFIERS.register("benedictio", Benedictio::new);
    public static final StaticModifier<MikaArmor> MIKA_ARMOR_STATIC_MODIFIER = COMMON_MODIFIERS.register("mikaarmor", MikaArmor::new);
    public static final StaticModifier<TrinityWitch> TRINITY_WITCH_STATIC_MODIFIER = COMMON_MODIFIERS.register("trinitywitch", TrinityWitch::new);
    public static final StaticModifier<OrdinaryEssence> ORDINARY_ESSENCE_STATIC_MODIFIER = COMMON_MODIFIERS.register("ordinaryessence", OrdinaryEssence::new);
    public static final StaticModifier<Corruption> corruption = COMMON_MODIFIERS.register("corruption", Corruption::new);
    public static final StaticModifier<Thorough> THOROUGH_STATIC_MODIFIER = COMMON_MODIFIERS.register("thorough", Thorough::new);

    public static final StaticModifier<LurkAction> LURK_ACTION_STATIC_MODIFIER = COMMON_MODIFIERS.register("lurkaction", LurkAction::new);
    public static final StaticModifier<HealHysteresis> HEAL_HYSTERESIS_STATIC_MODIFIER = COMMON_MODIFIERS.register("healhysteresis", HealHysteresis::new);
    public static final StaticModifier<SharpBlade> SHARP_BLADE_STATIC_MODIFIER = COMMON_MODIFIERS.register("sharpblade", SharpBlade::new);
    public static final StaticModifier<HunterPlay> HUNTER_PLAY_STATIC_MODIFIER = COMMON_MODIFIERS.register("hunterplay", HunterPlay::new);
    public static final StaticModifier<NikoPlay> NIKO_PLAY_STATIC_MODIFIER = L2.register("nikoplay", NikoPlay::new);
    public static final StaticModifier<Vitality> VITALITY_STATIC_MODIFIER = COMMON_MODIFIERS.register("vitality", Vitality::new);
    public static final StaticModifier<LuckMari> LUCK_MARI_STATIC_MODIFIER = COMMON_MODIFIERS.register("luckmari", LuckMari::new);
    public static final StaticModifier<DeepFear> DEEP_FEAR_STATIC_MODIFIER = COMMON_MODIFIERS.register("deepfear", DeepFear::new);
    public static final StaticModifier<DeathDeclare> DEATH_DECLARE_STATIC_MODIFIER = COMMON_MODIFIERS.register("deathdeclare", DeathDeclare::new);
    public static final StaticModifier<Witherium> WITHERIUM_STATIC_MODIFIER = COMMON_MODIFIERS.register("witherium", Witherium::new);
    public static final StaticModifier<Fresh> FRESH_STATIC_MODIFIER = COMMON_MODIFIERS.register("fresh", Fresh::new);
    public static final StaticModifier<THTWE> THTWE_STATIC_MODIFIER = COMMON_MODIFIERS.register("thtwe", THTWE::new);
    public static final StaticModifier<Modifier> BONE_CHILLING_STATIC_MODIFIER = COMMON_MODIFIERS.register("bonechilling", Modifier::new);
    public static final StaticModifier<GlassProtect> GLASS_PROTECT_STATIC_MODIFIER = COMMON_MODIFIERS.register("glassprotect", GlassProtect::new);
    public static final StaticModifier<Filament> FILAMENT_STATIC_MODIFIER = COMMON_MODIFIERS.register("filament", Filament::new);
    public static final StaticModifier<NoLevelsModifier> CHASING_SHADOW = COMMON_MODIFIERS.register("chasing_shadow", NoLevelsModifier::new);
    public static final StaticModifier<NoLevelsModifier> comfortablehold = COMMON_MODIFIERS.register("comfortablehold", NoLevelsModifier::new);
    public static final StaticModifier<NoLevelsModifier> VERDICT = COMMON_MODIFIERS.register("verdict", NoLevelsModifier::new);

    public static final StaticModifier<Warped> WARPED_STATIC_MODIFIER = COMMON_MODIFIERS.register("warped", Warped::new);
    public static final StaticModifier<NiaoMa> NIAO_MA_STATIC_MODIFIER = COMMON_MODIFIERS.register("niaoma", NiaoMa::new);
    public static final StaticModifier<HeadShot> HEAD_SHOT_STATIC_MODIFIER = COMMON_MODIFIERS.register("headshot", HeadShot::new);
    public static final StaticModifier<SomatizationDemon> SOMATIZATION_DEMON_STATIC_MODIFIER = COMMON_MODIFIERS.register("somatizationdemon", SomatizationDemon::new);
    public static final StaticModifier<CologneMajor> COLOGNE_MAJOR_STATIC_MODIFIER = COMMON_MODIFIERS.register("cologne_major", CologneMajor::new);

    public static final StaticModifier<ZywooPlay> ZYWOOPLAY_STATIC_MODIFIER = COMMON_MODIFIERS.register("zywooplay", ZywooPlay::new);
    public static final StaticModifier<Soulback> SOULBACK_STATIC_MODIFIER = COMMON_MODIFIERS.register("soulback", Soulback::new);
    public static final StaticModifier<InfernoCore> INFERNO_CORE_STATIC_MODIFIER = COMMON_MODIFIERS.register("inferno_core", InfernoCore::new);
    public static final StaticModifier<TrembleStaff> TREMBLE_STAFF_STATIC_MODIFIER = COMMON_MODIFIERS.register("tremblestaff", TrembleStaff::new);
    public static final StaticModifier<RealityRuler> REALITY_RULER_STATIC_MODIFIER = COMMON_MODIFIERS.register("reality_ruler", RealityRuler::new);
    public static final StaticModifier<AnymoreMode> ANYMORE_MODE_STATIC_MODIFIER = COMMON_MODIFIERS.register("anymoremode", AnymoreMode::new);
    public static final StaticModifier<OverloadBurn> OVERLOAD_BURN_STATIC_MODIFIER = COMMON_MODIFIERS.register("overloadburn", OverloadBurn::new);
    public static final StaticModifier<ExtraBurn> EXTRA_BURN_STATIC_MODIFIER = COMMON_MODIFIERS.register("extraburn", ExtraBurn::new);
    public static final StaticModifier<NoLevelsModifier> FOCUS_STATIC_MODIFIER = COMMON_MODIFIERS.register("focus", NoLevelsModifier::new);
    public static final StaticModifier<LifeFormCollapseRay> LIFE_FORM_COLLAPSE_RAY_STATIC_MODIFIER = COMMON_MODIFIERS.register("life_form_collapse_ray", LifeFormCollapseRay::new);
    public static final StaticModifier<LeftDragon> LEFT_DRAGON_STATIC_MODIFIER = COMMON_MODIFIERS.register("left_dragon", LeftDragon::new);
    public static final StaticModifier<Modifier> TREADING_THE_WAVES = COMMON_MODIFIERS.register("treading_the_waves", Modifier::new);
    public static final StaticModifier<NeverEndWaves> NEVER_END_WAVES_STATIC_MODIFIER = COMMON_MODIFIERS.register("never_end_waves", NeverEndWaves::new);

    public static final StaticModifier<Sin> SIN_STATIC_MODIFIER = L2.register("sin", Sin::new);
    public static final StaticModifier<SoulSublimate> SOUL_SUBLIMATE_STATIC_MODIFIER = L2.register("soul_sublimate", SoulSublimate::new);
    public static final StaticModifier<ChangKaiShen> CHANGKAI_SHEN_STATIC_MODIFIER = L2.register("kaishen_chang", ChangKaiShen::new);

    public static final StaticModifier<ImmersedInSin> IMMERSED_IN_SIN_STATIC_MODIFIER  = COMMON_MODIFIERS.register("immersed_in_sin", ImmersedInSin::new);
    public static final StaticModifier<AutoHealthInject> AUTO_HEALTH_INJECT_STATIC_MODIFIER  = COMMON_MODIFIERS.register("auto_health_inject", AutoHealthInject::new);

    public static final StaticModifier<Refraction> REFRACTION_STATIC_MODIFIER = COMMON_MODIFIERS.register("refraction", Refraction::new);
    public static final StaticModifier<CrystalResonance> CRYSTAL_RESONANCE_STATIC_MODIFIER = COMMON_MODIFIERS.register("crystal_resonance", CrystalResonance::new);
    public static final StaticModifier<Lighting> LIGHTING_STATIC_MODIFIER = COMMON_MODIFIERS.register("lighting", Lighting::new);

    public static final StaticModifier<DeepDiving> DEEP_DIVING_STATIC_MODIFIER = COMMON_MODIFIERS.register("deep_diving", DeepDiving::new);
    public static final StaticModifier<LongTimeShape> LONG_TIME_SHAPE_STATIC_MODIFIER = COMMON_MODIFIERS.register("long_time_shape", LongTimeShape::new);
    public static void register(IEventBus bus){
        COMMON_MODIFIERS.register(bus);
        if(ModloadCotext.isLoadedL2){
            L2.register(bus);
        }
    }
}
