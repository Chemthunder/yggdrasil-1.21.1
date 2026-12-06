package org.chemthunder.yggdrasil.core.block.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.core.index.YggBlockEntities;
import org.chemthunder.yggdrasil.mixin.access.BeaconBlockEntityAccessor;
import org.jetbrains.annotations.Nullable;

/**
 * @author AcoYT
 */
public class YggdrasilSaplingBlockEntity extends BlockEntity {
    private String ownerUuid = "";
    private static final String OWNER_UUID_KEY = "OwnerUuid";

    public YggdrasilSaplingBlockEntity(BlockPos pos, BlockState state) {
        super(YggBlockEntities.YGGDRASIL_SAPLING, pos, state);
    }

    public void tick(World world, BlockPos pos, BlockState state) {}

    public void sendBlockUpdated() {
        this.markDirty();
        if (this.world != null) {
            this.world.updateListeners(this.pos, this.getCachedState(), this.getCachedState(), Block.NOTIFY_LISTENERS);
        }
    }

    public void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        ownerUuid = nbt.getString(OWNER_UUID_KEY);
    }

    public void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putString(OWNER_UUID_KEY, ownerUuid);
    }

    public String getOwnerUuid() {
        return ownerUuid;
    }

    public void setOwnerUuid(Entity entity) {
        if (!(entity instanceof PlayerEntity player)) return;
        this.ownerUuid = player.getUuidAsString();
        sendBlockUpdated();
    }

    public boolean isOwner(Entity entity) {
        if (!(entity instanceof PlayerEntity player) || ownerUuid == null || ownerUuid.isEmpty()) return false;
        return player.getUuidAsString().equals(ownerUuid);
    }

    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registries) {
        return createNbt(registries);
    }

    @Nullable
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    public static BlockPos getBlockAbove(BeaconBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getPos();
        int minY = ((BeaconBlockEntityAccessor) blockEntity).yggdrasil$getMinY();

        if (minY < pos.getY()) {
            return pos;
        } else {
            return new BlockPos(pos.getX(), minY + 1, pos.getZ());
        }
    }
}
