package org.chemthunder.yggdrasil.core.networking.c2s;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;

/**
 * @author AcoYT
 */
public record AngerYggdrasilPayload(int maxAngerTime) implements CustomPayload {
    public static final Id<AngerYggdrasilPayload> ID = new Id<>(Yggdrasil.id("anger_yggdrasil"));

    public static final PacketCodec<ByteBuf, AngerYggdrasilPayload> CODEC = PacketCodec.tuple(
            PacketCodecs.INTEGER, AngerYggdrasilPayload::maxAngerTime,
            AngerYggdrasilPayload::new
    );

    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static class Receiver implements ServerPlayNetworking.PlayPayloadHandler<AngerYggdrasilPayload> {
        public void receive(AngerYggdrasilPayload payload, ServerPlayNetworking.Context context) {
            ServerPlayerEntity player = context.player();

            SaplingComponent component = SaplingComponent.KEY.get(player.getServerWorld());
            if (component.getAngeredTime() > 0) {
                component.setMaxAngerTime(0);
            } else {
                component.setMaxAngerTime(payload.maxAngerTime);
            }
        }
    }
}
