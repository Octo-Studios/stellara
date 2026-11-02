package it.hurts.shatterbyte.stellara.neoforge;

import it.hurts.shatterbyte.stellara.client.sky.data.SkyboxDataReloadListener;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;

public final class StellaraNeoForgeReloadEvents {
    private StellaraNeoForgeReloadEvents() {
    }

    @SubscribeEvent
    public static void onAddClientReloadListeners(AddClientReloadListenersEvent event) {
        event.addListener(SkyboxDataReloadListener.ID, new SkyboxDataReloadListener());
    }
}
