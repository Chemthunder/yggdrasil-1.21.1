package org.chemthunder.yggdrasil.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.core.cca.entity.BypassComponent;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

/**
 * @author AcoYT
 */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @WrapOperation(
            method = "adjustMovementForCollisions(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;getEntityCollisions(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Box;)Ljava/util/List;"
            )
    )
    private List<VoxelShape> mindsEye$addCustomCollisions(World instance, Entity entity, Box box, Operation<List<VoxelShape>> original) {
        List<VoxelShape> base = original.call(instance, entity, box);
        List<VoxelShape> mutable = new ArrayList<>(base);

        Box worldBox = SaplingComponent.KEY.get(instance).getWorldBox();
        boolean notAllowed = true;
        if (entity instanceof PlayerEntity player) {
            if (BypassComponent.KEY.get(player).isAllowed()) {
                notAllowed = false;
            }
        }

        if (worldBox != null && notAllowed) {
            mutable.add(VoxelShapes.cuboid(worldBox));
        }

        return mutable;
    }
}
