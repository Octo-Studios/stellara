package it.hurts.shatterbyte.stellara.neoforge;

import it.hurts.shatterbyte.stellara.Stellara;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = Stellara.MODID, dist = Dist.CLIENT)
public class StellaraNeoForge {
    public StellaraNeoForge(IEventBus modBus) {
        modBus.register(StellaraNeoForgeReloadEvents.class);
    }
}
