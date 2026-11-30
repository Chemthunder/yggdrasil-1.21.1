package org.chemthunder.yggdrasil.core.client.render.block;

import foundry.veil.api.client.render.rendertype.VeilRenderType;
import net.acoyt.acornlib.impl.client.model.PlaneModel;
import net.acoyt.acornlib.impl.index.client.AcornModelLayerLocations;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.chemthunder.yggdrasil.compat.IrisCompat;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.YggdrasilClient;
import org.chemthunder.yggdrasil.core.block.entity.YggdrasilSaplingBlockEntity;

/**
 * @author AcoYT
 */
@Environment(EnvType.CLIENT)
public class YggdrasilSaplingBlockEntityRenderer implements BlockEntityRenderer<YggdrasilSaplingBlockEntity> {
    public static final Identifier TEXTURE = Yggdrasil.id("textures/entity/yggdrasil_beam.png");
    private final PlaneModel model;

    public YggdrasilSaplingBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this.model = new PlaneModel(context.getLayerModelPart(AcornModelLayerLocations.PLANE));
    }

    public void render(YggdrasilSaplingBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        YggdrasilClient.blockEntities.removeIf(e -> e instanceof YggdrasilSaplingBlockEntity);
        YggdrasilClient.blockEntities.add(entity);

        int animationTicks = entity.getAnimationTicks(); // ticks down from 50
        float progress = animationTicks / 50.0F; // 1.0 - 0.0

        for (int i = -6; i < YggdrasilClient.progression.length; i++) {
            matrices.push();

            int i2 = i < 0 ? -i : i;

            int iProgress = YggdrasilClient.progression[i2];

            float scale = 1.2F * ((i2 + 1) * i2 * i2) + (i2 == 1 ? 3 : 0);

            matrices.translate(0.5, 7 * i + 0.5, 0.5);
            matrices.scale(scale, scale, scale);

            RotationAxis axis = i2 % 2 == 0 ? RotationAxis.POSITIVE_Y : RotationAxis.NEGATIVE_Y;
            matrices.multiply(axis.rotationDegrees((YggdrasilClient.GLOBAL_AGE + tickDelta) / (1.5F * i2)));

            model.render(
                    matrices,
                    vertexConsumers.getBuffer(IrisCompat.getOrElse(VeilRenderType.get(Yggdrasil.id("beam"), TEXTURE), RenderLayer.getBeaconBeam(TEXTURE, true))),
                    light, overlay,
                    ColorHelper.Argb.withAlpha(255 - (38 * i2), 0xFFFFFF)
            );

            matrices.pop();
        }
    }

    public boolean isInRenderDistance(YggdrasilSaplingBlockEntity blockEntity, Vec3d pos) {
        return true;
    }

    public boolean rendersOutsideBoundingBox(YggdrasilSaplingBlockEntity blockEntity) {
        return true;
    }
}
