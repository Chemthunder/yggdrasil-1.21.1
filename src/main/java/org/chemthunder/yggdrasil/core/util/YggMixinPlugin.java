package org.chemthunder.yggdrasil.core.util;

import net.acoyt.acornlib.api.template.CompatMixinPlugin;
import org.chemthunder.yggdrasil.compat.CollisionPointCompat;

/**
 * @author AcoYT
 */
public class YggMixinPlugin extends CompatMixinPlugin {
    public YggMixinPlugin() {
        super("org.chemthunder.yggdrasil.mixin.");
    }

    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String compat = formatCompat(mixinClassName);
        if (compat.equals("collisionpoint")) {
            return CollisionPointCompat.enabled;
        }

        return super.shouldApplyMixin(targetClassName, mixinClassName);
    }
}
