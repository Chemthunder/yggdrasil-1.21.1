package org.chemthunder.yggdrasil.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.core.index.YggItems;
import org.chemthunder.yggdrasil.core.index.YggParticleTypes;
import org.chemthunder.yggdrasil.core.item.SylvaticusItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * @author Chemthunder
 */
@Mixin(value = LivingEntity.class)
public abstract class LivingEntityMixin {
    @Shadow public abstract ItemStack getMainHandStack();

    @WrapOperation(
            method = "spawnItemParticles",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)V"
            )
    )
    private void yggdrasil$customEatParticle(World instance, ParticleEffect particleOptions, double d, double e, double f, double g, double h, double i, Operation<Void> original) {
        original.call(
                instance,
                this.getMainHandStack().isOf(YggItems.BOTTLED_SAP) ? (ParticleEffect) YggParticleTypes.CONSUME : particleOptions,
                d, e, f,
                g, h, i
        );
    }

    @WrapMethod(method = "damage")
    private boolean yggdrasil$sylvaticusBlock(DamageSource source, float amount, Operation<Boolean> original) {
        LivingEntity self = (LivingEntity) (Object) this;
        Entity entity = source.getAttacker();

        if (entity instanceof LivingEntity target) {
            if (self instanceof PlayerEntity player) {
                if (self.isUsingItem() && self.getStackInHand(self.getActiveHand()).getItem() instanceof SylvaticusItem sylvaticusItem) {
                    sylvaticusItem.absorbDamage(player, target);
                    self.stopUsingItem();
                    return false;
                }
            }
        }

        return original.call(source, amount);
    }
}
