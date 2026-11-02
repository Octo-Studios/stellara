package it.hurts.shatterbyte.stellara.fabric;

import it.hurts.shatterbyte.stellara.client.compat.IrisCompatibility;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.packs.PackType;

public class StellaraFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new FabricSkyboxDataReloadListener());

        if (FabricLoader.getInstance().isModLoaded("iris"))
            IrisCompatibility.initialize();
    }
}
