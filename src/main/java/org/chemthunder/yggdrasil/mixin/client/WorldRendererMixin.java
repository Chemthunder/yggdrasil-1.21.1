package org.chemthunder.yggdrasil.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.world.ClientWorld;
import org.chemthunder.yggdrasil.core.YggdrasilClient;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.chemthunder.yggdrasil.core.client.render.YggdrasilRenderer;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * @author AcoYT
 */
@Mixin(WorldRenderer.class)
public abstract class WorldRendererMixin {
    @Shadow private @Nullable ClientWorld world;

    @ModifyExpressionValue(
            method = "render",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/render/WorldRenderer;noCullingBlockEntities:Ljava/util/Set;"
            )
    )
    private Set<BlockEntity> yggdrasil$renderYggdrasilEverywhere(Set<BlockEntity> original) {
        if (!YggdrasilClient.blockEntities.isEmpty() && YggdrasilClient.cachedTime <= 0 && SaplingComponent.KEY.get(world).getPosition() != null) {
            for (BlockEntity entity : YggdrasilClient.blockEntities) {
                if (!world.isChunkLoaded(entity.getPos()) && entity.supports(world.getBlockState(entity.getPos()))) {
                    original.add(entity);
                }
            }
        }

        return original;
    }

    @Inject(
            method = "render",
            at = @At(
                    value = "INVOKE_STRING",
                    target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V",
                    args = "ldc=translucent"
            )
    )
    private void yggdrasil$renderBox(RenderTickCounter tickCounter, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightmapTextureManager, Matrix4f matrix4f, Matrix4f matrix4f2, CallbackInfo ci) {
        YggdrasilRenderer.preRender();
    }
}
