package org.chemthunder.yggdrasil.core.networking;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;

/**
 * @author AcoYT
 */
public interface YggPacketCodecs {
    PacketCodec<ByteBuf, int[]> INT_ARRAY = new PacketCodec<>() {
        public int[] decode(ByteBuf buf) {
            int[] ints = new int[buf.capacity()];
            for (int i = 0; i < buf.capacity(); i++) {
                ints[i] = buf.readInt();
            }

            return ints;
        }

        public void encode(ByteBuf buf, int[] value) {
            for (int j : value) {
                buf.writeInt(j);
            }
        }
    };
}
