package it.hurts.shatterbyte.stellara.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.frontend.FrontendRenderPass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(FrontendRenderPass.class)
public class RenderPassMixin {
    @WrapOperation(
            method = "validateDraw",
            at = @At(value = "INVOKE", target = "Ljava/util/List;get(I)Ljava/lang/Object;")
    )
    private Object stellara$getVertexFormat(List<?> formats, int index, Operation<Object> original) {
        return index < formats.size() ? original.call(formats, index) : null;
    }
}
