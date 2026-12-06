package org.chemthunder.yggdrasil.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import org.chemthunder.yggdrasil.core.cca.entity.BypassComponent;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * @author AcoYT
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @ModifyReturnValue(method = "ensureTargetInRange", at = @At(value = "RETURN", ordinal = 1))
    private static HitResult yggdrasil$dontTargetInsideBox(HitResult original, @Local(argsOnly = true) Vec3d cameraPos) {
        MinecraftClient client = MinecraftClient.getInstance();
        ClientWorld world = client.world;
        ClientPlayerEntity player = client.player;

        if (world != null && player != null) {
            Box box = SaplingComponent.KEY.get(world).getWorldBox();
            if (box != null && !BypassComponent.KEY.get(player).isAllowed()) {
                Vec3d pos = original.getPos();

                if (box.contains(pos)) {
                    Direction direction = Direction.getFacing(pos.x - cameraPos.x, pos.y - cameraPos.y, pos.z - cameraPos.z);
                    return BlockHitResult.createMissed(pos, direction, BlockPos.ofFloored(pos));
                }
            }
        }

        return original;
    }
}
