package org.chemthunder.yggdrasil.compat;

import net.fabricmc.loader.api.FabricLoader;

/**
 * @author AcoYT
 */
public class CollisionPointCompat {
    public static final boolean enabled = FabricLoader.getInstance().isModLoaded("collision-point");
}
