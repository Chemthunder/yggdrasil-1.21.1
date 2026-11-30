package org.chemthunder.yggdrasil.core.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.api.render.Nitro;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.YggdrasilClient;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;

/**
 * @author AcoYT
 */
@Environment(EnvType.CLIENT)
public class YggdrasilRenderer {
    private static final Identifier TEXTURE = Yggdrasil.id("textures/render/yggdrasil_border.png");

    public static WorldRenderContext context;

    public static void init() {
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldContext -> {
            context = worldContext;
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
        if (!(distSq > maxDistanceSq)) {
            matrices.push();
            matrices.translate(-camPos.x, -camPos.y, -camPos.z);
            render(box, matrices, context.consumers());
            matrices.pop();
        }
    }

    public static void render(Box box, MatrixStack matrices, VertexConsumerProvider vertexConsumers) {
        if (box == null) return;

        MinecraftClient client = MinecraftClient.getInstance();

        VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityTranslucent(Yggdrasil.id("textures/render/yggdrasil_border.png")));

        float alpha = distanceAlpha(box, client.gameRenderer.getCamera().getPos());
        int color = ColorHelper.Argb.withAlpha((int) (alpha * 255), 0xFFFFFF);

        if (alpha > 0.0F) {
            Vec3d center = box.getCenter();

            Nitro.texCube(
                    matrices, buffer,
                    center.x, center.y, center.z,
                    ((float) box.getAverageSideLength() / 2.0F) - 0.5F,
                    new Vec2f(YggdrasilClient.GLOBAL_AGE / 700.0F, 0.0F), Math.round(box.getAverageSideLength()),
                    color
            );
        }
    }

    /**
     * Thanky Mokus :3
     */
    private static float distanceAlpha(Box box, Vec3d pos) {
        float maxDist = 5.0F;
        double outside = box.squaredMagnitude(pos);
        double borderDistance = outside > 0 ? Math.sqrt(outside) : Math.min(
                Math.min(pos.x - box.minX, box.maxX - pos.x),
                Math.min(Math.min(pos.y - box.minY, box.maxY - pos.y), Math.min(pos.z - box.minZ, box.maxZ - pos.z)));

        return MathHelper.clamp(1.0F - (float) ((borderDistance - maxDist) / maxDist), 0.0F, 1.0F);
    }
}
