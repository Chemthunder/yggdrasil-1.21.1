package org.chemthunder.yggdrasil.core.cca.world;

import com.nitron.nitrogen.util.interfaces.ScreenShaker;
import net.acoyt.acornlib.api.util.PortingUtils;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;

/**
 * @author Chemthunder
 * I'm so sorry I got so carried away with this class :sob:
 */
public class YggdrasilComponent implements AutoSyncedComponent, CommonTickingComponent {
    public static final ComponentKey<YggdrasilComponent> KEY = ComponentRegistry.getOrCreate(
            Yggdrasil.id("world"),
            YggdrasilComponent.class
    );
    private final World world;

    private static final float MAX_RADIUS = 50.0F;
    private static final float EXPAND_BY = MAX_RADIUS / 100.0F;

    private int age = 0, delayToExpand = (5 * 20);
    private static final String AGE_KEY = "Age", DELAY_TO_EXPAND_KEY = "DelayToExpand";

    private float radius = 0.0F;
    private static final String RADIUS_KEY = "Radius";

    private boolean burning = false, cracked = false;
    private static final String BURNING_KEY = "Burning", CRACKED_KEY = "Cracked";

    private BlockPos pos = null;
    private static final String POS_KEY = "Pos";

    public YggdrasilComponent(World world) {
        this.world = world;
    }

    public void tick() {
        if (pos != null) {
            age++;

            if (delayToExpand > 0) {
                delayToExpand--;
                if (delayToExpand == 0) {
                    sync();
                }
            }

            if (delayToExpand <= 0) {
                if (radius < MAX_RADIUS) {
                    radius += EXPAND_BY;

                    world.getPlayers().forEach(capture -> {
                        if (capture instanceof ScreenShaker shaker) {
                            shaker.addScreenShake(1.2F, 40);
                        }
                    });
                }
            }
        }
    }

    public void reset(boolean skip) {
        radius = 0.0F;
        if (!skip) delayToExpand = (5 * 20);
        age = 0;

        sync();
    }

    public void sync() {
        KEY.sync(world);
    }

    public void readFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        pos = PortingUtils.read(POS_KEY, BlockPos.CODEC, nbt, registries).orElse(null);

        age = nbt.getInt(AGE_KEY);
        delayToExpand = nbt.getInt(DELAY_TO_EXPAND_KEY);

        radius = nbt.getFloat(RADIUS_KEY);

        burning = nbt.getBoolean(BURNING_KEY);
        cracked = nbt.getBoolean(CRACKED_KEY);
    }

    public void writeToNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        if (pos != null) PortingUtils.store(POS_KEY, BlockPos.CODEC, pos, nbt, registries);

        nbt.putInt(AGE_KEY, age);
        nbt.putInt(DELAY_TO_EXPAND_KEY, delayToExpand);

        nbt.putFloat(RADIUS_KEY, radius);

        nbt.putBoolean(BURNING_KEY, burning);
        nbt.putBoolean(CRACKED_KEY, cracked);
    }

    public BlockPos getPos() {
        return pos;
    }

    public void setPos(BlockPos pos) {
        this.pos = pos;
        sync();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
        sync();
    }

    public float getRadius() {
        return radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
        sync();
    }

    public boolean isBurning() {
        return burning;
    }

    public void setBurning(boolean burning) {
        this.burning = burning;
        sync();
    }

    public boolean isCracked() {
        return cracked;
    }

    public void setCracked(boolean cracked) {
        this.cracked = cracked;
        sync();
    }
}
