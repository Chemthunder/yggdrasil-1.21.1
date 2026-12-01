package org.chemthunder.yggdrasil.core.cca.entity;

import net.minecraft.entity.LivingEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.Box;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.cca.world.YggdrasilComponent;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;

/**
 * @author Chemthunder
 */
public class BoxComponent implements AutoSyncedComponent, CommonTickingComponent {
    public static final ComponentKey<BoxComponent> KEY = ComponentRegistry.getOrCreate(
            Yggdrasil.id("enclosed"),
            BoxComponent.class
    );
    private final LivingEntity living;

    private boolean inBox = false;
    private static final String IN_BOX = "InBox";

    public BoxComponent(LivingEntity living) {
        this.living = living;
    }

    public void tick() {
        YggdrasilComponent component = YggdrasilComponent.KEY.get(living.getWorld());

        if (component.getPos() != null) {
            Box collider = new Box(component.getPos()).expand(component.getRadius());
            boolean isInBox = collider.contains(living.getPos());

            if (isInBox != inBox) {
                setInBox(isInBox);
            }
        } else {
            if (inBox) {
                setInBox(false);
            }
        }
    }

    public void sync() {
        KEY.sync(living);
    }

    public void readFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup wrapperLookup) {
        inBox = nbt.getBoolean(IN_BOX);
    }

    public void writeToNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup wrapperLookup) {
        nbt.putBoolean(IN_BOX, inBox);
    }

    public boolean isInBox() {
        return inBox;
    }

    public void setInBox(boolean inBox) {
        this.inBox = inBox;
        sync();
    }
}
