package com.marth7th.solidarytinker.register;

import com.marth7th.solidarytinker.entity.AdvancedTinkerStationContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class SolidarytinkerMenu {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, "solidarytinker");
    public static final RegistryObject<MenuType<AdvancedTinkerStationContainerMenu>> advancedTinkerStationContainer =
            MENUS.register("advanced_tinker_station", () -> IForgeMenuType.create(AdvancedTinkerStationContainerMenu::new));
    public static void register(IEventBus bus){
        MENUS.register(bus);
    }
}
