package org.chemthunder.yggdrasil.core.client.render;

import foundry.veil.api.client.render.rendertype.VeilRenderType;
import net.acoyt.acornlib.impl.client.model.PlaneModel;
import net.acoyt.acornlib.impl.index.client.AcornModelLayerLocations;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.api.render.Nitro;
import org.chemthunder.yggdrasil.compat.IrisCompat;
import org.chemthunder.yggdrasil.compat.YggConfig;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.YggdrasilClient;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.joml.Vector3f;

/**
 * @author AcoYT
 */
@Environment(EnvType.CLIENT)
public class YggdrasilRenderer {
    private static final Identifier BORDER_TEXTURE = Yggdrasil.id("textures/render/yggdrasil_border.png");
    private static final Identifier RING_TEXTURE = Yggdrasil.id("textures/render/yggdrasil_beam.png");

    public static WorldRenderContext context;
    public static PlaneModel model;

    public static void init() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldContext -> {
            context = worldContext;
            model = new PlaneModel(MinecraftClient.getInstance().getEntityModelLoader().getModelPart(AcornModelLayerLocations.PLANE));
        });
    }

    public static void preRender() {
        if (context == null) return;

        MatrixStack matrices = context.matrixStack();
        Camera camera = context.camera();
        World world = context.world();
        if (matrices == null || camera == null || world == null) return;

        int renderDistance = MinecraftClient.getInstance().options.getViewDistance().getValue();
        double maxDistance = renderDistance * 16.0;
        double maxDistanceSq = maxDistance * maxDistance;

        Vec3d camPos = camera.getPos();
        Box box = SaplingComponent.KEY.get(world).getWorldBox();
        if (box == null) return;

        double dx = Math.max(0.0, Math.max(box.minX - camPos.x, camPos.x - box.maxX));
        double dy = Math.max(0.0, Math.max(box.minY - camPos.y, camPos.y - box.maxY));
        double dz = Math.max(0.0, Math.max(box.minZ - camPos.z, camPos.z - box.maxZ));
        double distSq = dx * dx + dy * dy + dz * dz;

        matrices.push();
        matrices.translate(-camPos.x, -camPos.y, -camPos.z);
        if (!(distSq > maxDistanceSq)) render(box, matrices, context.consumers());
        renderRings(context.tickCounter().getTickDelta(false), matrices, context.consumers());
        matrices.pop();
    }

    public static void render(Box box, MatrixStack matrices, VertexConsumerProvider vertexConsumers) {
        if (box == null) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return;
        SaplingComponent component = SaplingComponent.KEY.get(client.world);

        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(BORDER_TEXTURE));

        float alpha = distanceAlpha(box, client.gameRenderer.getCamera().getPos());
        int blended = ColorHelper.Argb.lerp((float) component.getAngeredTime() / component.getMaxAngerTime(), 0xAAffffff, 0xFFff0000);
        int color = ColorHelper.Argb.withAlpha((int) (alpha * ColorHelper.Argb.getAlpha(blended)), blended);

        if (alpha > 0.0F) {
            Vec3d center = box.getCenter();

            Nitro.texCube(
                    matrices, buffer,
                    center.x - 0.5, center.y - 0.5, center.z - 0.5,
                    ((float) box.getAverageSideLength() / 2.0F) - 0.001F,
                    new Vec2f(YggdrasilClient.GLOBAL_AGE / 700.0F, 0.0F), Math.round(box.getAverageSideLength()),
                    color
            );
        }
    }

    public static void renderRings(float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers) {
        if (YggdrasilClient.saplingComponent == null) return;

        Vector3f pos = YggdrasilClient.saplingComponent.getPosition().toCenterPos().toVector3f();
        if (pos == null) return;

        matrices.translate(pos.x - 0.5, pos.y - 0.5, pos.z - 0.5);

        for (int i = -6; i < 7; i++) {
            matrices.push();

            int i2 = i < 0 ? -i : i;

            //YggdrasilClient.Entry entry = YggdrasilClient.progressEntries.get(i2);
            //YggdrasilClient.Entry defaultEntry = YggdrasilClient.Entry.DEFAULTS.get(i2);

            YggdrasilClient.Entry entry = null;
            YggdrasilClient.Entry defaultEntry = null;

            float scaling = entry != null && !entry.isDone() ? 1.0F - ((float) entry.grow / defaultEntry.grow) : 1.0F;
            float up = entry != null && !entry.isDone() ? 1.0F - ((float) entry.ascent / defaultEntry.ascent) : 1.0F;

            float scale = (1.2F * ((i2 + 1) * i2 * i2) + (i2 == 1 ? 3 : 0)) * scaling;

            matrices.translate(0.5, (7 * i) * up + 0.5, 0.5);
            matrices.scale(scale, scale, scale);

            RotationAxis axis = i2 % 2 == 0 ? RotationAxis.POSITIVE_Y : RotationAxis.NEGATIVE_Y;
            matrices.multiply(axis.rotationDegrees((YggdrasilClient.GLOBAL_AGE + tickDelta) / (1.5F * i2)));

            model.render(
                    matrices,
                    vertexConsumers.getBuffer(IrisCompat.getOrElse(
                            VeilRenderType.get(Yggdrasil.id("beam"), RING_TEXTURE),
                            RenderLayer.getBeaconBeam(RING_TEXTURE, true))
                    ),
                    LightmapTextureManager.pack(15, 15), OverlayTexture.DEFAULT_UV,
                    ColorHelper.Argb.withAlpha(255 - (38 * i2), 0xFFFFFF)
            );

            matrices.pop();
        }
    }

    /**
     * Thanky Mokus :3
     */
    private static float distanceAlpha(Box box, Vec3d pos) {
        float maxDist = YggConfig.yggRenderDistance;
        double outside = box.squaredMagnitude(pos);
        double borderDistance = outside > 0 ? Math.sqrt(outside) : Math.min(
                Math.min(pos.x - box.minX, box.maxX - pos.x),
                Math.min(Math.min(pos.y - box.minY, box.maxY - pos.y), Math.min(pos.z - box.minZ, box.maxZ - pos.z)));

        return MathHelper.clamp(1.0F - (float) ((borderDistance - maxDist) / maxDist), 0.0F, 1.0F);
    }
}
