package org.chemthunder.yggdrasil.datagen.providers;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.registry.RegistryWrapper;
import org.chemthunder.yggdrasil.core.index.YggBlocks;

import java.util.concurrent.CompletableFuture;

/**
 * @author AcoYT
 */
public class YggBlockLootTableProvider extends FabricBlockLootTableProvider {
    public YggBlockLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, registryLookup);
    }

    public void generate() {
        addDrop(YggBlocks.YGGDRASIL_SAPLING);
        addPottedPlantDrops(YggBlocks.POTTED_YGGDRASIL_SAPLING);
    }
}
