package org.chemthunder.yggdrasil.mixin.compat.collisionpoint;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.bouncingelf10.collisionpoint.event.events.afterlight.HeavenLaserBeamServerEvent;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * @author AcoYT
 */
@Mixin(HeavenLaserBeamServerEvent.class)
public abstract class HeavenLaserBeamServerEventMixin {
    @WrapOperation(
            method = "lambda$burn$0",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/Entity;isAlive()Z"
            )
    )
    private static boolean yggdrasil$dontHurtIfInBox(Entity instance, Operation<Boolean> original) {
        return original.call(instance) && !Yggdrasil.isInYggdrasil(instance);
    }

    @WrapMethod(method = "isCarvable")
    private static boolean yggdrasil$preventCarvingYggdrasil(ServerWorld world, BlockPos pos, Operation<Boolean> original) {
        if (SaplingComponent.KEY.get(world).isInBox(pos)) return false;
        return original.call(world, pos);
    }
}
