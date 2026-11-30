package org.chemthunder.yggdrasil.core.networking.s2c;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.networking.YggPacketCodecs;

/**
 * @author AcoYT
 */
public record YggdrasilStartAnimationPayload(BlockPos pos, int[] progression) implements CustomPayload {
    public static final Id<YggdrasilStartAnimationPayload> ID = new Id<>(Yggdrasil.id("start_animation"));

    public static final PacketCodec<RegistryByteBuf, YggdrasilStartAnimationPayload> CODEC = PacketCodec.tuple(
            BlockPos.PACKET_CODEC, YggdrasilStartAnimationPayload::pos,
            YggPacketCodecs.INT_ARRAY, YggdrasilStartAnimationPayload::progression,
            YggdrasilStartAnimationPayload::new
    );

    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public static class Receiver implements ClientPlayNetworking.PlayPayloadHandler<YggdrasilStartAnimationPayload> {
        public void receive(YggdrasilStartAnimationPayload payload, ClientPlayNetworking.Context context) {
            //
        }
    }
}
