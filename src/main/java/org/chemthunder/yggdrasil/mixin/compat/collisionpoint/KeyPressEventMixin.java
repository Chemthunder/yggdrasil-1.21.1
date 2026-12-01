/*package org.chemthunder.yggdrasil.mixin.compat.collisionpoint;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.bouncingelf10.collisionpoint.event.KeyPressEvent;
import org.bouncingelf10.collisionpoint.event.system.data.codec.EventData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
*/

/**
 * @author AcoYT
 */
/*@Environment(EnvType.CLIENT)
@Mixin(KeyPressEvent.class)
public abstract class KeyPressEventMixin {
    @WrapOperation(
            method = "lambda$registerKeyBindingEvents$1",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/bouncingelf10/collisionpoint/event/system/managers/EventSystem;startClientEvent(Lnet/minecraft/util/Identifier;Lorg/bouncingelf10/collisionpoint/event/system/data/codec/EventData;)V"
            )
    )
    private static void yggdrasil$handleBorder(Identifier id, EventData eventData, Operation<Void> original) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player != null && client.player.isSneaking()) {
            return;
        }

        original.call(id, eventData);
    }
}
*/