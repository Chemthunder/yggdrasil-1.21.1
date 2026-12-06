package org.chemthunder.yggdrasil.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.world.World;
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
@Mixin(BeaconBlockEntity.class)
public abstract class BeaconBlockEntityMixin {
    @WrapOperation(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/DyeColor;getEntityColor()I"
            )
    )
    private static int yggdrasil$changeSaplingColor(DyeColor instance, Operation<Integer> original, World world, BlockPos pos, BlockState state, BeaconBlockEntity blockEntity) {
        BlockPos blockPos = YggdrasilSaplingBlockEntity.getBlockAbove(blockEntity);
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.isOf(YggBlocks.YGGDRASIL_SAPLING)) {
            SaplingComponent component = SaplingComponent.KEY.get(world);
            return ColorHelper.Argb.lerp((float) component.getAngeredTime() / component.getMaxAngerTime(), 0xfad64a, 0x7e101a);
        }

        return original.call(instance);
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/entity/BeaconBlockEntity;playSound(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/sound/SoundEvent;)V"
            )
    )
    private static void yggdrasil$beginStartAnimation(World world, BlockPos pos, BlockState state, BeaconBlockEntity blockEntity, CallbackInfo ci) {
        BlockPos blockPos = YggdrasilSaplingBlockEntity.getBlockAbove(blockEntity);
        if (world.getBlockEntity(blockPos) instanceof YggdrasilSaplingBlockEntity saplingBlock) {
            //saplingBlock.setAnimationTicks(50);
        }
    }
}
