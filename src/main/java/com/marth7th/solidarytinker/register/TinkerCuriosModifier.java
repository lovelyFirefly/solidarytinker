package com.marth7th.solidarytinker.register;

import com.marth7th.solidarytinker.Modifiers.curios.*;
import slimeknights.tconstruct.library.modifiers.util.ModifierDeferredRegister;
import slimeknights.tconstruct.library.modifiers.util.StaticModifier;

import static com.marth7th.solidarytinker.solidarytinker.MOD_ID;

public class TinkerCuriosModifier {
    public static ModifierDeferredRegister MODIFIERS = ModifierDeferredRegister.create(MOD_ID);
    public static final StaticModifier<AngelProtect> ANGELPROTECT_STATIC_MODIFIER = MODIFIERS.register("angelprotect", AngelProtect::new);
    public static final StaticModifier<DeepOceanChew> DEEPOCEANCHEW_STATIC_MODIFIER = MODIFIERS.register("deepoceanchew", DeepOceanChew::new);
    public static final StaticModifier<Natived> NATIVED_STATIC_MODIFIER = MODIFIERS.register("natived", Natived::new);
    public static final StaticModifier<Watery> WATERY_STATIC_MODIFIER = MODIFIERS.register("watery", Watery::new);
    public static final StaticModifier<bha> BHA_STATIC_MODIFIER = MODIFIERS.register("bha", bha::new);
    public static final StaticModifier<PoisonProtect> poisonprotect = MODIFIERS.register("poisonprotect", PoisonProtect::new);
    public static final StaticModifier<CleanCurio> CleanCurio = MODIFIERS.register("cleancurio", CleanCurio::new);
    public static final StaticModifier<PeriodicPulsation> PERIODIC_PULSATION_STATIC_MODIFIER = MODIFIERS.register("periodicpulsation", PeriodicPulsation::new);
    public static final StaticModifier<OverLoadCurio> OVER_LOAD_CURIO_STATIC_MODIFIER = MODIFIERS.register("overloadcurio", OverLoadCurio::new);
    public static final StaticModifier<Ether> ETHER_STATIC_MODIFIER = MODIFIERS.register("ether", Ether::new);

}
