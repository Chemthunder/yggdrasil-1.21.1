package org.chemthunder.yggdrasil.datagen.providers;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.registry.RegistryWrapper;
import org.chemthunder.yggdrasil.core.index.YggBlocks;
import org.chemthunder.yggdrasil.core.index.YggItems;

import java.util.concurrent.CompletableFuture;

/**
 * @author Chemthunder
 */
public class YggLanguageProvider extends FabricLanguageProvider {
    public YggLanguageProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, registryLookup);
    }

    public void generateTranslations(RegistryWrapper.WrapperLookup registries, TranslationBuilder builder) {
        YggItems.rant.registerLang(registries, builder);
        YggBlocks.rant.registerLang(registries, builder);

        builder.add("itemGroup.yggdrasil", "Yggdrasil");

        builder.add("tooltip.yggdrasil.hopeful", "You are §lhopeful§r of the future.");
    }
}
