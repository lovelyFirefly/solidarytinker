package com.marth7th.solidarytinker.etshtinker;

import static com.c2h6s.etshtinker.Mapping.ionizerFluidMap.*;
import static com.c2h6s.etshtinker.init.etshtinkerParticleType.*;
import static com.marth7th.solidarytinker.register.SolidarytinkerFluid.*;
import com.c2h6s.etshtinker.tools.FluidSpecial;
import com.c2h6s.etshtinker.tools.FluidSpecialManager;

public class EtshinkerCarbon {
    public static void extendMap() {
        fluidParts.put(molten_dwarf.get(), plasmaexplosioncyan.get());
        fluidDmg.put(molten_dwarf.get(), 18F);
        fluidSpecial.put(molten_dwarf.get(), "burn");
        FluidSpecialManager.addFluidSpecial(molten_dwarf.get(), FluidSpecial.FIERY);

        fluidParts.put(super_dt.get(), plasmaexplosionpurple.get());
        fluidDmg.put(super_dt.get(), 12F);
        fluidSpecial.put(super_dt.get(), "explosion");
        FluidSpecialManager.addFluidSpecial(super_dt.get(), FluidSpecial.EXPLOSION);

        fluidParts.put(molten_hoshino.get(), plasmaexplosionpurple.get());
        fluidDmg.put(molten_hoshino.get(), 14.5F);
        fluidSpecial.put(molten_hoshino.get(), "magic_damage");
        FluidSpecialManager.addFluidSpecial(molten_hoshino.get(), FluidSpecial.MAGIC_DAMAGE);

        fluidParts.put(molten_icefantasy.get(), plasmaexplosionpurple.get());
        fluidDmg.put(molten_icefantasy.get(), 10F);
        fluidSpecial.put(molten_icefantasy.get(), "magic_damage");
        FluidSpecialManager.addFluidSpecial(molten_icefantasy.get(), FluidSpecial.MAGIC_DAMAGE);

        fluidParts.put(molten_damascus_steel.get(), plasmaexplosionlime.get());
        fluidDmg.put(molten_damascus_steel.get(), 3f);
        fluidSpecial.put(molten_damascus_steel.get(), "explosion");
        FluidSpecialManager.addFluidSpecial(molten_damascus_steel.get(), FluidSpecial.EXPLOSION);

        fluidParts.put(molten_experience_steel.get(), plasmaexplosiongreen.get());
        fluidDmg.put(molten_experience_steel.get(), 5f);
        fluidSpecial.put(molten_experience_steel.get(), "burn");
        FluidSpecialManager.addFluidSpecial(molten_experience_steel.get(), FluidSpecial.FIERY);
    }
}
