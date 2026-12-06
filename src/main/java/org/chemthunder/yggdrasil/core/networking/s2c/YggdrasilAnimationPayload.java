package org.chemthunder.yggdrasil.core.networking.s2c;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.YggdrasilClient;

import java.util.Map;

/**
 * @author AcoYT
 */
public record YggdrasilAnimationPayload(int action) implements CustomPayload {
    public static final Id<YggdrasilAnimationPayload> ID = new Id<>(Yggdrasil.id("animation"));

    public static final PacketCodec<ByteBuf, YggdrasilAnimationPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER, YggdrasilAnimationPayload::action,
            YggdrasilAnimationPayload::new
    );

    public static final int BEGIN = 0;
    public static final int BREAK = 1;

    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static class Receiver implements ClientPlayNetworking.PlayPayloadHandler<YggdrasilAnimationPayload> {
        public void receive(YggdrasilAnimationPayload payload, ClientPlayNetworking.Context context) {
            //YggdrasilClient.blockEntities.clear();

            switch (payload.action) {
                case BEGIN -> {
                    YggdrasilClient.progressEntries.clear();
                    YggdrasilClient.progressEntries.putAll(Map.of(
                            0, new YggdrasilClient.Entry(10, 20, 30),
                            1, new YggdrasilClient.Entry(10, 20, 30),
                            2, new YggdrasilClient.Entry(10, 20, 30),
                            3, new YggdrasilClient.Entry(10, 20, 25),
                            4, new YggdrasilClient.Entry(10, 20, 20),
                            5, new YggdrasilClient.Entry(10, 20, 15),
                            6, new YggdrasilClient.Entry(10, 20, 10),
                            7, new YggdrasilClient.Entry(10, 20, 5)
                    ));
                }
                case BREAK -> {
                    YggdrasilClient.cachedTime = 25;
                    YggdrasilClient.progressEntries.clear();
                }
            }
        }
    }
}
