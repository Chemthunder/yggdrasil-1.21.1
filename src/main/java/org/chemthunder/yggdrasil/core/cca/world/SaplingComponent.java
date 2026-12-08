package org.chemthunder.yggdrasil.core.cca.world;

import net.acoyt.acornlib.api.util.PortingUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.block.entity.YggdrasilSaplingBlockEntity;
import org.chemthunder.yggdrasil.core.util.YggCodecs;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;

/**
 * @author AcoYT
 */
public class SaplingComponent implements AutoSyncedComponent, CommonTickingComponent {
    public static final ComponentKey<SaplingComponent> KEY = ComponentRegistry.getOrCreate(Yggdrasil.id("sapling"), SaplingComponent.class);
    private final World world;

    private BlockPos position = null;
    private static final String POSITION_KEY = "Position";

    private float radius = 50.0F;
    private static final String RADIUS_KEY = "Radius";

    private Box worldBox = null;
    private static final String WORLD_BOX_KEY = "WorldBox";

    private int angeredTime = 0;
    private static final String ANGERED_TIME_KEY = "AngeredTime";

    private int maxAngerTime = 0;
    private static final String MAX_ANGER_TIME_KEY = "MaxAngerTime";

    public SaplingComponent(World world) {
        this.world = world;
    }

    public void sync() {
        KEY.sync(world);
    }

    public void tick() {
        if (angeredTime != maxAngerTime) {
            if (angeredTime > maxAngerTime) {
                angeredTime--;
            }

            if (angeredTime < maxAngerTime) {
                angeredTime++;
            }

            if (angeredTime == maxAngerTime) {
                sync();
            }
        }

        if (!world.isClient && position != null && !(world.getBlockEntity(position) instanceof YggdrasilSaplingBlockEntity)) {
            position = null;
            sync();
        }

        if (position == null) {
            if (worldBox != null) {
                setWorldBox(null);
            }
        } else {
            if (worldBox == null) {
                setWorldBox(recalculateBox());
            }
        }
    }

    public void readFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        position = PortingUtils.read(POSITION_KEY, BlockPos.CODEC, nbt, registries).orElse(null);
        radius = nbt.getFloat(RADIUS_KEY);

        worldBox = PortingUtils.read(WORLD_BOX_KEY, YggCodecs.BOX_CODEC, nbt, registries).orElse(null);

        angeredTime = nbt.getInt(ANGERED_TIME_KEY);
        maxAngerTime = nbt.getInt(MAX_ANGER_TIME_KEY);
    }

    public void writeToNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        if (position != null) PortingUtils.store(POSITION_KEY, BlockPos.CODEC, position, nbt, registries);
        nbt.putFloat(RADIUS_KEY, radius);

        if (worldBox != null) PortingUtils.store(WORLD_BOX_KEY, YggCodecs.BOX_CODEC, worldBox, nbt, registries);

        nbt.putInt(ANGERED_TIME_KEY, angeredTime);
        nbt.putInt(MAX_ANGER_TIME_KEY, maxAngerTime);
    }

    public BlockPos getPosition() {
        return position;
    }

    public void setPosition(BlockPos position) {
        this.position = position;
        this.worldBox = recalculateBox();
        sync();
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
        this.worldBox = recalculateBox();
        sync();
    }

    @Nullable
    public Box getWorldBox() {
        return worldBox;
    }

    public void setWorldBox(Box worldBox) {
        this.worldBox = worldBox;
        sync();
    }

    public int getAngeredTime() {
        return angeredTime;
    }

    public void setAngeredTime(int angeredTime) {
        this.angeredTime = angeredTime;
        sync();
    }

    public int getMaxAngerTime() {
        return maxAngerTime;
    }

    public void setMaxAngerTime(int maxAngerTime) {
        this.maxAngerTime = maxAngerTime;
        sync();
    }

    private Box recalculateBox() {
        if (position == null) return null;
        return new Box(position).expand(radius);
    }

    public boolean isInBox(BlockPos pos) {
        if (pos == null || position == null || worldBox == null) return false;
        return worldBox.contains(pos.toCenterPos());
    }
}
