package org.chemthunder.yggdrasil.core.cca.entity;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;

/**
 * @author AcoYT
 */
public class BypassComponent implements AutoSyncedComponent {
    public static final ComponentKey<BypassComponent> KEY = ComponentRegistry.getOrCreate(Yggdrasil.id("bypass"), BypassComponent.class);
    private final PlayerEntity player;

    private boolean allowed = true;
    private static final String ALLOWED_KEY = "Allowed";

    public BypassComponent(PlayerEntity player) {
        this.player = player;
    }

    public void sync() {
        KEY.sync(player);
    }

    public void readFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        allowed = nbt.getBoolean(ALLOWED_KEY);
    }

    public void writeToNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registries) {
        nbt.putBoolean(ALLOWED_KEY, allowed);
    }

    public boolean isAllowed() {
        return allowed;
    }

    public void setAllowed(boolean allowed) {
        this.allowed = allowed;
        sync();
    }
}
