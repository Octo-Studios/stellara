package it.hurts.shatterbyte.stellara.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.stellara.client.sky.StellaraSkyboxRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public class SkyRendererMixin {
    @Inject(method = "renderStars", at = @At("HEAD"), cancellable = true)
    private void stellara$suppressVanillaStars(float starBrightness, PoseStack poseStack, CallbackInfo ci) {
        var mc = Minecraft.getInstance();
        var partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);

        if (StellaraSkyboxRenderer.shouldSuppressVanillaStars(poseStack, mc.gameRenderer.getMainCamera(), partialTick))
            ci.cancel();
    }
}
