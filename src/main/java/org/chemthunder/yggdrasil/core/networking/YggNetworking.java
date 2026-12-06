package org.chemthunder.yggdrasil.core.networking;

import net.acoyt.acornlib.api.NetworkingInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.chemthunder.yggdrasil.core.networking.c2s.AngerYggdrasilPayload;
import org.chemthunder.yggdrasil.core.networking.c2s.SylvaticusDashPayload;
import org.chemthunder.yggdrasil.core.networking.s2c.SpawnImpactFramePayload;
import org.chemthunder.yggdrasil.core.networking.s2c.SpawnScreenflashPayload;
import org.chemthunder.yggdrasil.core.networking.s2c.YggdrasilAnimationPayload;

/**
 * @author Chemthunder
 */
public interface YggNetworking {
    Impl IMPL = new Impl();

    static void registerCommon() {
        IMPL.registerTypes();
        IMPL.registerServerboundPackets();
    }

    @Environment(EnvType.CLIENT)
    static void registerClient() {
        IMPL.registerClientboundPackets();
    }

    class Impl implements NetworkingInitializer {
        public void registerTypes() {
            PayloadTypeRegistry.playC2S().register(SylvaticusDashPayload.ID, SylvaticusDashPayload.CODEC);
            PayloadTypeRegistry.playC2S().register(AngerYggdrasilPayload.ID, AngerYggdrasilPayload.CODEC);

            PayloadTypeRegistry.playS2C().register(SpawnImpactFramePayload.ID, SpawnImpactFramePayload.CODEC);
            PayloadTypeRegistry.playS2C().register(SpawnScreenflashPayload.ID, SpawnScreenflashPayload.CODEC);
            PayloadTypeRegistry.playS2C().register(YggdrasilAnimationPayload.ID, YggdrasilAnimationPayload.CODEC);
        }

        public void registerServerboundPackets() {
            ServerPlayNetworking.registerGlobalReceiver(SylvaticusDashPayload.ID, new SylvaticusDashPayload.Receiver());
            ServerPlayNetworking.registerGlobalReceiver(AngerYggdrasilPayload.ID, new AngerYggdrasilPayload.Receiver());
        }

        @Environment(EnvType.CLIENT)
        public void registerClientboundPackets() {
            ClientPlayNetworking.registerGlobalReceiver(SpawnImpactFramePayload.ID, new SpawnImpactFramePayload.Receiver());
            ClientPlayNetworking.registerGlobalReceiver(SpawnScreenflashPayload.ID, new SpawnScreenflashPayload.Receiver());
            ClientPlayNetworking.registerGlobalReceiver(YggdrasilAnimationPayload.ID, new YggdrasilAnimationPayload.Receiver());
        }
    }
}
