package it.hurts.shatterbyte.stellara.client.compat;

import it.hurts.shatterbyte.stellara.client.sky.render.StellaraPipelines;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.api.v0.IrisProgram;

public final class IrisCompatibility {
    private IrisCompatibility() {
    }

    public static void initialize() {
        var api = IrisApi.getInstance();

        api.assignPipeline(StellaraPipelines.POSITION_COLOR_SKY, IrisProgram.BASIC);
        api.assignPipeline(StellaraPipelines.POSITION_TEX_COLOR_SKY, IrisProgram.EMISSIVE_ENTITIES);
        api.assignPipeline(StellaraPipelines.PLANET_SKY, IrisProgram.EMISSIVE_ENTITIES);
    }
}
