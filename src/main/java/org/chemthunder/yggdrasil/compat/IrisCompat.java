package org.chemthunder.yggdrasil.compat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.irisshaders.iris.Iris;
import net.minecraft.client.render.RenderLayer;

/**
 * @author AcoYT
 */
@Environment(EnvType.CLIENT)
public class IrisCompat {
    public static final boolean enabled = FabricLoader.getInstance().isModLoaded("iris");

    public static boolean shadersEnabled() {
        if (!enabled) return false;
        return Iris.getIrisConfig().areShadersEnabled();
    }

    public static RenderLayer getOrElse(RenderLayer original, RenderLayer fallback) {
        return shadersEnabled() ? fallback : original;
    }
}
