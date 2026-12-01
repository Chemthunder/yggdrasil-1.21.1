package org.chemthunder.yggdrasil.mixin.compat.sodium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.caffeinemc.mods.sodium.client.render.immediate.CloudRenderer;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.chemthunder.yggdrasil.core.YggdrasilClient;
import org.chemthunder.yggdrasil.core.util.interfaces.YggUniformsAccessor;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * @author AcoYT
 */
@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin {
    @Shadow private @Nullable ShaderProgram shaderProgram;

    @WrapOperation(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/joml/Matrix4f;translate(FFF)Lorg/joml/Matrix4f;"
            )
    )
    private Matrix4f yggdrasil$savePosition(Matrix4f instance, float x, float y, float z, Operation<Matrix4f> original,
                                            Camera camera, ClientWorld level, Matrix4f projectionMatrix, MatrixStack poseStack, float ticks, float tickDelta) {
//        if (this.shaderProgram instanceof YggUniformsAccessor accessor) {
//            try (GlUniform uniform = accessor.yggdrasil$getWorldBoxPosition()) {
//                if (uniform != null) {
//                    Vec3d cameraPos = camera.getPos();
//
//                    double cloudTime = (ticks + tickDelta) * 0.03F;
//                    float worldX = (float)(cameraPos.getX() + cloudTime);
//                    float worldZ = (float)(cameraPos.getZ() + 0.33);
//
//                    uniform.set(YggdrasilClient.getBoxPos().add(x, y, z).sub(worldX, 0, worldZ));
//                }
//            } catch (Exception e) {
//                throw new RuntimeException(e);
//            }
//        }

        return original.call(instance, x, y, z);
    }
}
