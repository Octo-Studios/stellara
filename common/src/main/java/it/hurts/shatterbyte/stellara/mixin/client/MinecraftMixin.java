package it.hurts.shatterbyte.stellara.mixin.client;

import it.hurts.shatterbyte.stellara.client.sky.render.SkyboxDrawHelper;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "close", at = @At("HEAD"))
    private void stellara$closeSkyBuffers(CallbackInfo ci) {
        SkyboxDrawHelper.close();
    }
}
