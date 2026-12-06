package org.chemthunder.yggdrasil.compat;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.bouncingelf10.collisionpoint.items.ModItems;
import org.jetbrains.annotations.Nullable;

/**
 * @author AcoYT
 */
public class CollisionPointCompat {
    public static final boolean enabled = FabricLoader.getInstance().isModLoaded("collision-point");

    public static boolean isExorcist(@Nullable Entity entity) {
        if (!enabled || !(entity instanceof PlayerEntity player)) return false;
        return player.getInventory().contains(stack -> stack.isOf(ModItems.LUMINARK));
    }
}
