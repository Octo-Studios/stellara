package it.hurts.shatterbyte.stellara.client.sky.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.StagedVertexBuffer;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;

import java.util.Optional;
import java.util.OptionalDouble;

public final class SkyboxDrawHelper {
    private static final StagedVertexBuffer VERTICES = new StagedVertexBuffer(() -> "Stellara sky", DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize() * 4);
    private static StagedVertexBuffer.Draw currentDraw;

    private SkyboxDrawHelper() {
    }

    public static VertexConsumer begin(PrimitiveTopology topology, VertexFormat format) {
        currentDraw = VERTICES.appendDraw(format, topology);
        return VERTICES.getVertexBuilder(currentDraw);
    }

    public static void drawPositionColor() {
        draw(StellaraPipelines.POSITION_COLOR_SKY, null, null);
    }

    public static void drawTextured(Identifier textureId) {
        drawTextured(textureId, StellaraPipelines.POSITION_TEX_COLOR_SKY);
    }

    public static void drawTextured(Identifier textureId, RenderPipeline pipeline) {
        var texture = Minecraft.getInstance().getTextureManager().getTexture(textureId);
        draw(pipeline, texture.getTextureView(), texture.getSampler());
    }

    private static void draw(RenderPipeline pipeline, GpuTextureView textureView, GpuSampler sampler) {
        VERTICES.upload();
        var draw = VERTICES.getExecuteInfo(currentDraw);

        if (draw != null) {
            var rt = Minecraft.getInstance().gameRenderer.mainRenderTarget();
            var transform = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrixCopy(), new Vector4f(1F, 1F, 1F, 1F));

            try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
                    () -> "StellaraSkybox",
                    rt.getColorTextureView(), Optional.empty(),
                    rt.getDepthTextureView(), OptionalDouble.empty())) {
                pass.setPipeline(RenderSystem.getCompiledPipeline(pipeline));
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transform);

                if (textureView != null)
                    pass.setUniform("Sampler0", textureView, sampler);

                pass.setVertexBuffer(0, draw.vertexBuffer().slice());
                pass.setIndexBuffer(draw.indexBuffer(), draw.indexType());
                pass.drawIndexed(draw.indexCount(), 1, draw.firstIndex(), draw.baseVertex(), 0);
            }
        }

        VERTICES.endDraw();
    }

    public static void endFrame() {
        VERTICES.endFrame();
    }

    public static void close() {
        VERTICES.close();
    }
}
