package org.chemthunder.yggdrasil.core.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.math.Box;

/**
 * @author AcoYT
 */
public class YggCodecs {
    public static final Codec<Box> BOX_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.fieldOf("minX").forGetter(b -> b.getMinPos().x),
            Codec.DOUBLE.fieldOf("minY").forGetter(b -> b.getMinPos().y),
            Codec.DOUBLE.fieldOf("minZ").forGetter(b -> b.getMinPos().z),
            Codec.DOUBLE.fieldOf("maxX").forGetter(b -> b.getMaxPos().x),
            Codec.DOUBLE.fieldOf("maxY").forGetter(b -> b.getMaxPos().y),
            Codec.DOUBLE.fieldOf("maxZ").forGetter(b -> b.getMaxPos().z)
    ).apply(instance, Box::new));
}
