package it.hurts.shatterbyte.stellara.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;

@Pseudo
@Mixin(targets = {"net.irisshaders.iris.pathways.CenterDepthSampler", "net.irisshaders.iris.pipeline.FinalPassRenderer"}, remap = false)
public class IrisRenderPassMixin {
    @Redirect(
            method = {"sampleCenterDepth", "renderFinalPass"},
            at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Ljava/util/Optional;)Lcom/mojang/renderpearl/api/commands/RenderPass;"),
            require = 0
    )
    private RenderPass stellara$attachDepth(CommandEncoder encoder, Supplier<String> label, GpuTextureView color, Optional<Vector4fc> clearColor) {
        return encoder.createRenderPass(label, color, clearColor, Minecraft.getInstance().gameRenderer.mainRenderTarget().getDepthTextureView(), OptionalDouble.empty());
    }

    @WrapOperation(
            method = {"sampleCenterDepth", "renderFinalPass"},
            at = @At(value = "INVOKE", target = "Lcom/mojang/renderpearl/api/commands/RenderPass;setPipeline(Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline;)V"),
            require = 0
    )
    private void stellara$bindSampler(RenderPass pass, CompiledRenderPipeline pipeline, Operation<Void> original) {
        original.call(pass, pipeline);
        pass.setUniform("InSampler", Minecraft.getInstance().gameRenderer.mainRenderTarget().getDepthTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST));
    }
}
