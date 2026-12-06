package org.chemthunder.yggdrasil.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import foundry.veil.api.client.render.rendertype.VeilRenderType;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BeaconBlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.YggdrasilClient;
import org.chemthunder.yggdrasil.core.block.entity.YggdrasilSaplingBlockEntity;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.chemthunder.yggdrasil.core.index.YggBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * @author AcoYT
 */
@Mixin(BeaconBlockEntityRenderer.class)
public abstract class BeaconBlockEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/block/entity/BeaconBlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;II)V", at = @At("HEAD"))
    private void yggdrasil$saveBeacon(BeaconBlockEntity beaconBlockEntity, float f, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, int j, CallbackInfo ci) {
        BlockPos pos = YggdrasilSaplingBlockEntity.getBlockAbove(beaconBlockEntity).up();
        World world = beaconBlockEntity.getWorld();

        if (world != null && world.getBlockState(pos).isOf(YggBlocks.YGGDRASIL_SAPLING)) {
            YggdrasilClient.blockEntities.removeIf(e -> e instanceof BeaconBlockEntity);
            if (YggdrasilClient.cachedTime <= 0 && SaplingComponent.KEY.get(world).getPosition() != null) {
                YggdrasilClient.blockEntities.add(beaconBlockEntity);
            }
        }
    }

    @WrapOperation(
            method = "renderBeam(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;Lnet/minecraft/util/Identifier;FFJIIIFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/VertexConsumerProvider;getBuffer(Lnet/minecraft/client/render/RenderLayer;)Lnet/minecraft/client/render/VertexConsumer;"
            )
    )
    private static VertexConsumer yggdrasil$renderBeaconsEverywhere(VertexConsumerProvider instance, RenderLayer renderLayer, Operation<VertexConsumer> original, @Local(argsOnly = true) Identifier textureId) {
        return original.call(instance, VeilRenderType.get(Yggdrasil.id("beam"), textureId));
    }

    @WrapMethod(method = "isInRenderDistance(Lnet/minecraft/block/entity/BeaconBlockEntity;Lnet/minecraft/util/math/Vec3d;)Z")
    private boolean yggdrasil$renderBeaconsEverywhere(BeaconBlockEntity beaconBlockEntity, Vec3d vec3d, Operation<Boolean> original) {
        return true;
    }
}
