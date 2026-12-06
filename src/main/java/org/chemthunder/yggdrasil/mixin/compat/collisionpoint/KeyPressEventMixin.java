package org.chemthunder.yggdrasil.mixin.compat.collisionpoint;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import org.bouncingelf10.collisionpoint.event.KeyPressEvent;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.networking.c2s.AngerYggdrasilPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * @author AcoYT
 */
@Environment(EnvType.CLIENT)
@Mixin(KeyPressEvent.class)
public abstract class KeyPressEventMixin {
    @WrapOperation(
            method = "lambda$registerKeyBindingEvents$1",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/bouncingelf10/collisionpoint/event/KeyPressEvent;raycastBlock(Lnet/minecraft/entity/player/PlayerEntity;D)Lnet/minecraft/util/hit/BlockHitResult;"
            )
    )
    private static BlockHitResult yggdrasil$handleBorder(PlayerEntity player, double reach, Operation<BlockHitResult> original) {
        if (Yggdrasil.isInYggdrasil(player) && player.isSneaking()) {
            ClientPlayNetworking.send(new AngerYggdrasilPayload(15));
            return BlockHitResult.createMissed(null, null, null);
        }

        return original.call(player, reach);
    }
}
