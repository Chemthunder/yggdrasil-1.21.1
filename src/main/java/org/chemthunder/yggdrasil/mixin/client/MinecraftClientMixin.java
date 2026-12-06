package org.chemthunder.yggdrasil.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import org.chemthunder.yggdrasil.api.event.BypassTickrateTickEvent;
import org.chemthunder.yggdrasil.core.item.SylvaticusItem;
import org.chemthunder.yggdrasil.core.networking.c2s.SylvaticusDashPayload;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * @author Chemthunder
 */
@Mixin(value = MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow @Nullable public ClientPlayerEntity player;
    @Shadow @Nullable public ClientWorld world;

    @Shadow @Final public GameOptions options;

    @WrapOperation(
            method = "handleInputEvents",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/MinecraftClient;handleBlockBreaking(Z)V"
            )
    )
    private void yggdrasil$sylvaticusDash(MinecraftClient instance, boolean breaking, Operation<Void> original) {
        PlayerEntity player = this.player;

        if (player != null) {
            if (this.options.attackKey.isPressed()) {
                if (player.getOffHandStack().getItem() instanceof SylvaticusItem sylvaticusItem) {
                    if (sylvaticusItem.canDash(player)) {
                        ClientPlayNetworking.send(new SylvaticusDashPayload());
                        sylvaticusItem.clientOnUse(player.getOffHandStack(), player);
                        return;
                    }
                }
            }
        }

        original.call(instance, breaking);
    }

    @Inject(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/world/ClientWorld;tick(Ljava/util/function/BooleanSupplier;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void yggdrasil$tickAnywaysBecauseStupid(CallbackInfo ci) {
        BypassTickrateTickEvent.TICK.invoker().tick(this.world);
    }
}
