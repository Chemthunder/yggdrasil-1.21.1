package org.chemthunder.yggdrasil.core;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.chemthunder.yggdrasil.api.ToxicationEffect;
import org.chemthunder.yggdrasil.api.event.BypassTickrateTickEvent;
import org.chemthunder.yggdrasil.core.cca.world.SaplingComponent;
import org.chemthunder.yggdrasil.core.client.event.ImpactFrameEvents;
import org.chemthunder.yggdrasil.core.client.event.ScreenflashEvents;
import org.chemthunder.yggdrasil.core.client.event.TaprootRenderEvent;
import org.chemthunder.yggdrasil.core.client.event.YggRenderEvent;
import org.chemthunder.yggdrasil.core.client.render.YggdrasilRenderer;
import org.chemthunder.yggdrasil.core.index.*;
import org.chemthunder.yggdrasil.core.networking.YggNetworking;
import org.chemthunder.yggdrasil.core.util.ToxicationEffectResourceReloadListener;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class YggdrasilClient implements ClientModInitializer {
    public static final Identifier HOPE = Yggdrasil.id("hope");

    public static int GLOBAL_AGE = 0;
    public static int[][][] progression = new int[7][7][7]; // ring grow, wait time, ring ascent
    public static final ConcurrentHashMap<Integer, Entry> progressEntries = new ConcurrentHashMap<>();

    public static Set<BlockEntity> blockEntities = new HashSet<>();

    // Rendering shit so it doesn't lag as much
    public static Box localWorldBox;
    public static int cachedTime = 0;

    public void onInitializeClient() {
        YggModelLayers.clientInit();
        YggParticleTypes.clientInit();

        YggNetworking.registerClient();

        WorldRenderEvents.LAST.register(new YggRenderEvent());
        WorldRenderEvents.LAST.register(new TaprootRenderEvent());

        YggdrasilRenderer.init();

        ModelPredicateProviderRegistry.register(Items.CROSSBOW, HOPE, (stack, world, entity, seed) -> stack.contains(YggComponentTypes.HOPE) ? 1 : 0);

        BypassTickrateTickEvent.TICK.register(world -> {
            GLOBAL_AGE++;

            for (int i = 0; i < progressEntries.size(); i++) {
                Entry entry = progressEntries.get(i);
                if (i > 0) {
                    if (progressEntries.get(i - 1).isDone()) {
                        entry.tick();
                    }
                } else {
                    entry.tick();
                }
            }

            if (cachedTime > 0) {
                cachedTime--;
            }

//            List<String> values = new ArrayList<>();
//            if (!blockEntities.isEmpty()) {
//                for (BlockEntity entity : blockEntities) {
//                    Identifier id = Registries.BLOCK_ENTITY_TYPE.getId(entity.getType());
//                    if (id != null) values.add(id.toString());
//
//                    if (world == null || world.isChunkLoaded(entity.getPos()) && world.getBlockEntity(entity.getPos()) != entity) {
//                        blockEntities.remove(entity);
//                        break;
//                    }
//                }
//            }
//
//            MinecraftClient.getInstance().inGameHud.setOverlayMessage(Text.literal(values.toString()), false);

//            List<String> values = new ArrayList<>();
//            if (!progressEntries.isEmpty()) {
//                for (int i = 0; i < progressEntries.size(); i++) {
//                    Entry entry = progressEntries.get(i);
//                    values.add(i + ": [" + entry.grow + ", " + entry.wait + ", " + entry.ascent + "]");
//                }
//            }
//
//            MinecraftClient.getInstance().inGameHud.setOverlayMessage(Text.literal("present: " + (SaplingComponent.KEY.get(world).getPosition() != null) + ", " + values), false);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ClientWorld world = client.world;
            //if (world == null && !blockEntities.isEmpty()) {
            //    blockEntities.clear();
            //}

            if (getWorldBox() != localWorldBox) {
                localWorldBox = getWorldBox();
            }
        });

        ImpactFrameEvents.init();
        ScreenflashEvents.init();

        //BlockEntityRendererFactories.register(YggBlockEntities.YGGDRASIL_SAPLING, YggdrasilSaplingBlockEntityRenderer::new);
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
        if (box == null) return null;

        Vec3d pos = box.getCenter();
        return new Vector3f((float) pos.x, (float) pos.y, (float) pos.z);
    }

    public static float getBoxRadius() {
        Box box = localWorldBox;
        if (box == null) return 0.0F;

        return (float) box.getAverageSideLength();
    }

    public static class Entry {
        // NEVER reference
        public static final Map<Integer, Entry> DEFAULTS = new HashMap<>(Map.of(
                0, new Entry(10, 20, 30),
                1, new Entry(10, 20, 30),
                2, new Entry(10, 20, 30),
                3, new Entry(10, 20, 25),
                4, new Entry(10, 20, 20),
                5, new Entry(10, 20, 15),
                6, new Entry(10, 20, 10),
                7, new Entry(10, 20, 5)
        ));

        public int grow;
        public int wait;
        public int ascent;

        public Entry(int grow, int wait, int ascent) {
            this.grow = grow;
            this.wait = wait;
            this.ascent = ascent;
        }

        public void tick() {
            if (isDone()) return;
            if (grow > 0) {
                grow--;
            } else if (wait > 0) {
                wait--;
            } else if (ascent > 0) {
                ascent--;
            }
        }

        public boolean isDone() {
            return grow == 0 && wait == 0 && ascent == 0;
        }
    }
}
