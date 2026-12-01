package org.chemthunder.yggdrasil.core.util.interfaces;

import net.minecraft.client.gl.GlUniform;

/**
 * @author AcoYT
 */
public interface YggUniformsAccessor {
    default GlUniform yggdrasil$getWorldBoxPosition() { return null; }
    default GlUniform yggdrasil$getWorldBoxRadius() { return null; }
}
