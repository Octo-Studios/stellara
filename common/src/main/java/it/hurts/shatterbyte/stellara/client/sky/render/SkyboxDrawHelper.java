package it.hurts.shatterbyte.stellara.client.sky.render;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.joml.Vector4fc;

import java.util.OptionalDouble;
import java.util.OptionalInt;

public final class SkyboxDrawHelper {
    private SkyboxDrawHelper() {
    }

    public static void drawPositionColor(MeshData mesh) {
        draw(mesh, StellaraPipelines.POSITION_COLOR_SKY, new Vector4f(1F, 1F, 1F, 1F), null, null);
    }

    public static void drawPositionColor(MeshData mesh, Vector4fc colorModulator) {
        draw(mesh, StellaraPipelines.POSITION_COLOR_SKY, colorModulator, null, null);
    }

    public static void drawTextured(MeshData mesh, Identifier textureId) {
        drawTextured(mesh, textureId, StellaraPipelines.POSITION_TEX_COLOR_SKY);
    }

    public static void drawTextured(MeshData mesh, Identifier textureId, RenderPipeline pipeline) {
        if (mesh == null) return;
        var texture = Minecraft.getInstance().getTextureManager().getTexture(textureId);
        draw(mesh, pipeline, new Vector4f(1F, 1F, 1F, 1F), texture.getTextureView(), texture.getSampler());
    }

    public static void draw(MeshData mesh, RenderPipeline pipeline) {
        draw(mesh, pipeline, new Vector4f(1F, 1F, 1F, 1F), null, null);
    }

    private static void draw(MeshData mesh, RenderPipeline pipeline, Vector4fc colorModulator, GpuTextureView textureView, GpuSampler sampler) {
        if (mesh == null) return;

        var rt = Minecraft.getInstance().getMainRenderTarget();
        var device = RenderSystem.getDevice();
        var drawState = mesh.drawState();
        var indexCount = drawState.indexCount();

        var seqBuf = RenderSystem.getSequentialBuffer(drawState.mode());
        var indexGpuBuf = seqBuf.getBuffer(indexCount);

        var transformSlice = RenderSystem.getDynamicUniforms().writeTransform(
                RenderSystem.getModelViewMatrix(), colorModulator, new Vector3f(0F, 0F, 0F), new Matrix4f());

        try (mesh) {
            var vertexBuf = drawState.format().uploadImmediateVertexBuffer(mesh.vertexBuffer());

            var encoder = device.createCommandEncoder();
            try (var pass = encoder.createRenderPass(
                    () -> "StellaraSkybox",
                    rt.getColorTextureView(), OptionalInt.empty(),
                    rt.getDepthTextureView(), OptionalDouble.empty())) {

                pass.setPipeline(pipeline);
                RenderSystem.bindDefaultUniforms(pass);
                pass.setUniform("DynamicTransforms", transformSlice);

                if (textureView != null && sampler != null)
                    pass.bindTexture("Sampler0", textureView, sampler);

                pass.setVertexBuffer(0, vertexBuf);

                pass.setIndexBuffer(indexGpuBuf, seqBuf.type());
                pass.drawIndexed(0, 0, indexCount, 1);
            }
        }
    }
}
