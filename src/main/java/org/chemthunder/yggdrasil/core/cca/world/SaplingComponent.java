package org.chemthunder.yggdrasil.core.cca.world;

import net.acoyt.acornlib.api.util.PortingUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

import java.util.Objects;

/**
 * @author AcoYT
 */
public class SaplingComponent implements AutoSyncedComponent {
    public static final ComponentKey<SaplingComponent> KEY = ComponentRegistry.getOrCreate(Yggdrasil.id("sapling"), SaplingComponent.class);
    private final World world;

    private BlockPos position = null;
    private static final String POSITION_KEY = "Position";

    // Non-synced variable
    private Box worldBox = null;

    public SaplingComponent(World world) {
        this.world = world;
    }

    public void sync() {
        KEY.sync(world);
    }

    public void readFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        position = PortingUtils.read(POSITION_KEY, BlockPos.CODEC, nbt, registries).orElse(null);
    }

    public void writeToNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        if (position != null) PortingUtils.store(POSITION_KEY, BlockPos.CODEC, position, nbt, registries);
    }

    public BlockPos getPosition() {
        return position;
    }

    public void setPosition(BlockPos position) {
        this.position = position;
        sync();
    }

    @Nullable
    public Box getWorldBox() {
        if (position == null) return null;
        if (worldBox == null) worldBox = recalculateBox();
        return worldBox;
    }

    public Box recalculateBox() {
        Objects.requireNonNull(position, "Box");
        return new Box(position).expand(40);
    }
}
