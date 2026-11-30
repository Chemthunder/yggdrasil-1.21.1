package org.chemthunder.yggdrasil.core.index;

import net.acoyt.acornlib.api.registrants.CreativeModeTabRegistrant;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import org.chemthunder.yggdrasil.api.ToxicationEffect;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.util.ToxicationEffectResourceReloadListener;

/**
 * @author Chemthunder
 */
public interface YggItemGroups {
    CreativeModeTabRegistrant GROUPS = new CreativeModeTabRegistrant(Yggdrasil.MOD_ID);

    RegistryKey<ItemGroup> GROUP_KEY = RegistryKey.of(RegistryKeys.ITEM_GROUP, Yggdrasil.id(Yggdrasil.MOD_ID));
    ItemGroup ITEM_GROUP = GROUPS.register(GROUP_KEY.getValue().getPath(), FabricItemGroup.builder()
            .icon(() -> new ItemStack(YggItems.BOTTLED_SAP))
            .displayName(Text.translatable("itemGroup." + Yggdrasil.MOD_ID).withColor(0xFFfff3bd)) // 0xFF611437
            .entries(YggItemGroups::addEntries)
            .build());

    static void init() {}

    private static void addEntries(ItemGroup.DisplayContext displayContext, ItemGroup.Entries entries) {
        entries.add(YggItems.BOTTLED_SAP);

        for (ToxicationEffect effect : ToxicationEffectResourceReloadListener.collectEffects()) {
            ItemStack stack = new ItemStack(YggItems.BOTTLED_SAP);

            stack.set(YggComponentTypes.TOXICATION_EFFECT, effect);
            entries.add(stack);
        }
    }
}
