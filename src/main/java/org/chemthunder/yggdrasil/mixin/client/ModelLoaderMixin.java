package org.chemthunder.yggdrasil.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.render.model.json.JsonUnbakedModel;
import net.minecraft.client.render.model.json.ModelOverride;
import net.minecraft.util.Identifier;
import org.chemthunder.yggdrasil.core.Yggdrasil;
import org.chemthunder.yggdrasil.core.YggdrasilClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;
import java.util.List;

/**
 * @author AcoYT
 */
@Mixin(ModelLoader.class)
public abstract class ModelLoaderMixin {
    @ModifyReturnValue(method = "loadModelFromJson", at = @At("RETURN"))
    private JsonUnbakedModel yggdrasil$useHopeCrossbow(JsonUnbakedModel original, Identifier id) {
        if (id.equals(Identifier.ofVanilla("item/crossbow"))) {
            List<ModelOverride.Condition> conditions = new ArrayList<>();
            conditions.add(new ModelOverride.Condition(Identifier.of("charged"), 1));
            conditions.add(new ModelOverride.Condition(YggdrasilClient.HOPE, 1));
            original.getOverrides().add(new ModelOverride(Yggdrasil.id("item/crossbow_hope"), conditions));
        }

        return original;
    }
}
