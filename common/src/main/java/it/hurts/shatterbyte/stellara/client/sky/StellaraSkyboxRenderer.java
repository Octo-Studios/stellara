package it.hurts.shatterbyte.stellara.client.sky;

import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import it.hurts.shatterbyte.stellara.client.sky.api.SkyboxEntry;
import it.hurts.shatterbyte.stellara.client.sky.api.SkyboxRegistry;
import it.hurts.shatterbyte.stellara.client.sky.api.SkyboxRenderContext;
import it.hurts.shatterbyte.stellara.client.sky.render.SkyboxDrawHelper;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FogType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class StellaraSkyboxRenderer {
    private static final Minecraft MC = Minecraft.getInstance();
    private static final Map<String, Float> ALPHAS = new HashMap<>();

    private static ClientLevel lastLevel;
    private static List<SkyboxEntry> lastEntries;
    private static long animationStartTick;
    private static double lastRenderTime;

    private StellaraSkyboxRenderer() {
    }

    public static void addSkyPass(FrameGraphBuilder frame, LevelTargetBundle targets) {
        var pass = frame.addPass("stellara_sky");
        targets.main = pass.readsAndWrites(targets.main);
        pass.executes(() -> render(new PoseStack(), MC.gameRenderer.mainCamera(), MC.getDeltaTracker().getGameTimeDeltaPartialTick(false)));
    }

    public static void render(PoseStack poseStack, Camera camera, float partialTick) {
        var context = makeContext(poseStack, camera, partialTick);

        if (context == null)
            return;

        render(poseStack, context);
    }

    public static boolean shouldSuppressVanillaStars(PoseStack poseStack, Camera camera, float partialTick) {
        var context = makeContext(poseStack, camera, partialTick);

        if (context == null)
            return false;

        var entries = SkyboxRegistry.entries();

        for (var entry : entries) {
            var id = entry.content().id().toString();

            if (ALPHAS.getOrDefault(id, 0F) > 0.003F)
                return true;
        }

        return false;
    }

    private static void render(PoseStack poseStack, SkyboxRenderContext context) {
        poseStack.pushPose();
        poseStack.rotateDegrees(com.mojang.math.Axis.YP, -90F);
        poseStack.rotateDegrees(com.mojang.math.Axis.XP, context.skyAngle());

        var entries = SkyboxRegistry.entries();
        var selectedCandidate = rawCandidate(entries, context);
        var renderTime = context.level().getGameTime() + (double) context.partialTick();
        var elapsedTicks = Math.max(0D, renderTime - lastRenderTime);
        lastRenderTime = renderTime;

        for (var entry : entries) {
            var id = entry.content().id().toString();
            var currentAlpha = ALPHAS.getOrDefault(id, 0F);
            var targetAlpha = matchesCandidate(entry, selectedCandidate) && entry.condition().matches(context) ? entry.content().targetAlpha(context) : 0F;
            var nextAlpha = Mth.approach(currentAlpha, targetAlpha, (float) (entry.fadeSpeed() * elapsedTicks));

            ALPHAS.put(id, nextAlpha);

            if (nextAlpha > 0F)
                entry.content().render(context, nextAlpha);
        }

        SkyboxDrawHelper.endFrame();
        poseStack.popPose();
    }

    private static Candidate rawCandidate(List<SkyboxEntry> entries, SkyboxRenderContext context) {
        Candidate candidate = null;

        for (var entry : entries)
            if (entry.condition().matches(context) && entry.content().targetAlpha(context) > 0.003F)
                if (candidate == null || entry.weight() > candidate.weight())
                    candidate = new Candidate(skyboxKey(entry.content().id()), entry.weight());

        return candidate;
    }

    private static boolean matchesCandidate(SkyboxEntry entry, Candidate candidate) {
        return candidate != null && entry.weight() == candidate.weight() && skyboxKey(entry.content().id()).equals(candidate.key());
    }

    private static String skyboxKey(Identifier id) {
        var path = id.getPath();
        var slashIndex = path.lastIndexOf("/layer_");

        if (slashIndex >= 0)
            path = path.substring(0, slashIndex);

        return id.getNamespace() + ":" + path;
    }

    private static SkyboxRenderContext makeContext(PoseStack poseStack, Camera camera, float partialTick) {
        if (MC.level == null || MC.player == null)
            return null;

        var entries = SkyboxRegistry.entries();

        if (lastLevel != MC.level || lastEntries != entries) {
            lastLevel = MC.level;
            lastEntries = entries;
            animationStartTick = MC.level.getGameTime();
            lastRenderTime = animationStartTick + (double) partialTick;
            ALPHAS.clear();
        }

        var occlusion = getSkyOcclusion(camera);

        if (occlusion <= 0F)
            return null;

        var position = camera.blockPosition();
        var biome = MC.level.getBiome(position);
        var biomeKey = biome.unwrapKey().orElse(null);
        var nightFactor = getNightFactor(camera, partialTick);
        var weatherFactor = getWeatherFactor(partialTick);
        var visibility = Mth.clamp(weatherFactor * occlusion, 0F, 1F);
        var renderTime = MC.level.getGameTime() - animationStartTick + partialTick;
        var skyAngle = camera.attributeProbe().getValue(EnvironmentAttributes.SUN_ANGLE, partialTick);
        var dayTime = Math.floorMod(MC.level.getOverworldClockTime(), 24000) + partialTick;

        if (dayTime >= 24000F)
            dayTime -= 24000F;

        return new SkyboxRenderContext(MC, MC.level, camera, poseStack, partialTick, renderTime, skyAngle, dayTime, visibility, nightFactor, weatherFactor, biome, biomeKey);
    }

    private static float getSkyOcclusion(Camera camera) {
        var fogType = camera.getFluidInCamera();

        if (fogType == FogType.LAVA || fogType == FogType.POWDER_SNOW || fogType == FogType.WATER)
            return 0F;

        if (camera.entity() instanceof LivingEntity entity
                && (entity.hasEffect(MobEffects.BLINDNESS) || entity.hasEffect(MobEffects.DARKNESS)))
            return 0F;

        return 1F;
    }

    private static float getNightFactor(Camera camera, float partialTick) {
        if (MC.level.dimensionType().skybox() != DimensionType.Skybox.OVERWORLD)
            return 1F;

        return Mth.clamp(camera.attributeProbe().getValue(EnvironmentAttributes.STAR_BRIGHTNESS, partialTick) * 2F, 0F, 1F);
    }

    private static float getWeatherFactor(float partialTick) {
        return 1F - MC.level.getRainLevel(partialTick) * 0.65F;
    }

    private record Candidate(String key, int weight) {

    }
}
