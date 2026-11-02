package it.hurts.shatterbyte.stellara.neoforge;

import it.hurts.shatterbyte.stellara.client.compat.IrisCompatibility;
import it.hurts.shatterbyte.stellara.client.sky.data.SkyboxDataReloadListener;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;

public final class StellaraNeoForgeReloadEvents {
    private StellaraNeoForgeReloadEvents() {
    }

    @SubscribeEvent
    public static void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(SkyboxDataReloadListener.ID, new SkyboxDataReloadListener());
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("iris"))
            event.enqueueWork(IrisCompatibility::initialize);
    }
}
