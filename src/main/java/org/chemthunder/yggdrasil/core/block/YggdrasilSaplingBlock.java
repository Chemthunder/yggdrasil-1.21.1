package org.chemthunder.yggdrasil.core.block;

import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.chemthunder.yggdrasil.core.block.entity.YggdrasilSaplingBlockEntity;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.chemthunder.yggdrasil.core.networking.s2c.YggdrasilAnimationPayload;
import org.jetbrains.annotations.Nullable;

/**
 * @author AcoYT
 */
public class YggdrasilSaplingBlock extends BlockWithEntity implements Stainable {
    private static final VoxelShape SHAPE = Block.createCuboidShape(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);
    public static final MapCodec<YggdrasilSaplingBlock> CODEC = createCodec(YggdrasilSaplingBlock::new);

    public YggdrasilSaplingBlock(Settings settings) {
        super(settings.breakInstantly());
    }

    public MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    public boolean canPlaceAt(BlockState state, WorldView view, BlockPos pos) {
        boolean canTry = false; // brb walking dog
        if (view instanceof World world) {
            if (SaplingComponent.KEY.get(world).getPosition() == null) {
                canTry = true;
            }
        }

        return canTry && view.getBlockState(pos.down()).isOf(Blocks.BEACON) && super.canPlaceAt(state, view, pos);
    }

    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        if (context instanceof EntityShapeContext entityContext) {
            Entity entity = entityContext.getEntity();
            if (world.getBlockEntity(pos) instanceof YggdrasilSaplingBlockEntity saplingBlock && entity instanceof PlayerEntity player) {
                return saplingBlock.isOwner(player) || player.hasPermissionLevel(2) ? SHAPE : VoxelShapes.empty();
            }
        }

        return SHAPE;
    }

    @Nullable
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new YggdrasilSaplingBlockEntity(pos, state);
    }

    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World ignoredWorld, BlockState ignoredState, BlockEntityType<T> type) {
        return (world, pos, state, blockEntity) -> {
            if (blockEntity instanceof YggdrasilSaplingBlockEntity saplingBlock) {
                saplingBlock.tick(world, pos, state);
            }
        };
    }

    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    public void onPlaced(World world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.onPlaced(world, pos, state, placer, itemStack);
        if (world.getBlockEntity(pos) instanceof YggdrasilSaplingBlockEntity blockEntity) {
            blockEntity.setOwnerUuid(placer);
            SaplingComponent.KEY.maybeGet(world).ifPresent(c -> c.setPosition(pos));
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.getPlayers().forEach(
                        player -> ServerPlayNetworking.send(player,
                                new YggdrasilAnimationPayload(YggdrasilAnimationPayload.BEGIN)
                        )
                );
            }
        }
    }

    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        SaplingComponent.KEY.maybeGet(world).ifPresent(c -> c.setPosition(null));
        if (world instanceof ServerWorld serverWorld) {
            serverWorld.getPlayers().forEach(
                    player -> ServerPlayNetworking.send(player,
                            new YggdrasilAnimationPayload(YggdrasilAnimationPayload.BREAK)
                    )
            );
        }
    }

    public DyeColor getColor() {
        return null;
    }
}
