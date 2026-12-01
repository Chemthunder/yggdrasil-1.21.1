package org.chemthunder.yggdrasil.core;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.chemthunder.yggdrasil.api.ToxicationEffect;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.chemthunder.yggdrasil.core.client.event.ImpactFrameEvents;
import org.chemthunder.yggdrasil.core.client.event.ScreenflashEvents;
import org.chemthunder.yggdrasil.core.client.event.TaprootRenderEvent;
import org.chemthunder.yggdrasil.core.client.event.YggRenderEvent;
import org.chemthunder.yggdrasil.core.client.render.YggdrasilRenderer;
import org.chemthunder.yggdrasil.core.client.render.block.YggdrasilSaplingBlockEntityRenderer;
import org.chemthunder.yggdrasil.core.index.*;
import org.chemthunder.yggdrasil.core.networking.YggNetworking;
import org.chemthunder.yggdrasil.core.util.ToxicationEffectResourceReloadListener;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.Set;

public class YggdrasilClient implements ClientModInitializer {
    public static int GLOBAL_AGE = 0;
    public static int[] progression = new int[7];

    public static Set<BlockEntity> blockEntities = new HashSet<>();

    // Rendering shit so it doesn't lag as much
    public static Box localWorldBox;

    public void onInitializeClient() {
        YggModelLayers.clientInit();
        YggParticleTypes.clientInit();

        YggNetworking.s2c();

        WorldRenderEvents.LAST.register(new YggRenderEvent());
        WorldRenderEvents.LAST.register(new TaprootRenderEvent());

        YggdrasilRenderer.init();

        ClientTickEvents.START_WORLD_TICK.register(world -> {
            GLOBAL_AGE++;

            for (int i = 0; i < progression.length; i++) {
                if (progression[i] > 0) {
                    progression[i]--;
                }
            }

            MinecraftClient.getInstance().inGameHud.setOverlayMessage(Text.literal(blockEntities.stream().map(b -> Registries.BLOCK_ENTITY_TYPE.getId(b.getType())).toList().toString()), false);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientWorld world = client.world;
            if (world == null && !blockEntities.isEmpty()) {
                blockEntities.clear();
            }

            if (getWorldBox() != localWorldBox) {
                localWorldBox = getWorldBox();
            }
        });

        ImpactFrameEvents.init();
        ScreenflashEvents.init();

        BlockEntityRendererFactories.register(YggBlockEntities.YGGDRASIL_SAPLING, YggdrasilSaplingBlockEntityRenderer::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), YggBlocks.YGGDRASIL_SAPLING, YggBlocks.POTTED_YGGDRASIL_SAPLING);

        ColorProviderRegistry.ITEM.register((stack, tintIndex) -> {
            if (stack.contains(YggComponentTypes.TOXICATION_EFFECT)) {
                ToxicationEffect effect = stack.getOrDefault(YggComponentTypes.TOXICATION_EFFECT, ToxicationEffectResourceReloadListener.collectEffects().getFirst());

                if (effect != null && tintIndex == 1) {
                    return effect.color();
                }
            }

            return -1;
        }, YggItems.BOTTLED_SAP);
    }

    public static Box getWorldBox() {
        ClientWorld world = MinecraftClient.getInstance().world;
        if (world != null) {
            return SaplingComponent.KEY.get(world).getWorldBox();
        }

        return null;
    }

    public static Vector3f getBoxPos() {
        Box box = localWorldBox;
        if (box == null) return new Vector3f();

        Vec3d pos = box.getCenter();
        return new Vector3f((float) pos.x, (float) pos.y, (float) pos.z);
    }

    public static float getBoxRadius() {
        Box box = localWorldBox;
        if (box == null) return 0.0F;

        return (float) box.getAverageSideLength();
    }
}
