package org.chemthunder.yggdrasil.datagen.providers;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.client.*;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.index.YggBlocks;
import org.chemthunder.yggdrasil.core.index.YggItems;

/**
 * @author Chemthunder
 */
public class YggModelProvider extends FabricModelProvider {
    public YggModelProvider(FabricDataOutput output) {
        super(output);
    }

    public void generateBlockStateModels(BlockStateModelGenerator generator) {
        generator.registerSimpleState(YggBlocks.TAPROOT);
        generator.registerFlowerPotPlant(YggBlocks.YGGDRASIL_SAPLING, YggBlocks.POTTED_YGGDRASIL_SAPLING, BlockStateModelGenerator.TintType.NOT_TINTED);
    }

    public void generateItemModels(ItemModelGenerator generator) {
        generator.register(YggItems.BOTTLED_SAP, Models.GENERATED);

        Models.GENERATED.upload(
                Yggdrasil.id("item/sap_mixture"),
                TextureMap.layer0(Yggdrasil.id("item/sap_mixture"))
                        .register(TextureKey.LAYER1, Yggdrasil.id("item/sap_mixture_overlay")),
                generator.writer
        );

        generator.register(YggItems.SYLVATICUS, Models.HANDHELD);
    }
}
