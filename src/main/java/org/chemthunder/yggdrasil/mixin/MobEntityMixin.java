package org.chemthunder.yggdrasil.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.chemthunder.yggdrasil.core.cca.entity.BoxComponent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = MobEntity.class)
public abstract class MobEntityMixin {
    @Shadow private @Nullable LivingEntity target;

    @WrapMethod(method = "getTarget")
    private LivingEntity yggdrasil$dontTargetPlayers(Operation<LivingEntity> original) {
        if (BoxComponent.KEY.get(this).isInBox()) {
            if (this.target instanceof PlayerEntity) {
                return null;
            } else {
                return original.call();
            }
        }

        return original.call();
    }

    @WrapMethod(method = "getTargetInBrain")
    private LivingEntity yggdrasil$dontTargetPlayers2(Operation<LivingEntity> original) {
        if (BoxComponent.KEY.get(this).isInBox()) {
            if (this.target instanceof PlayerEntity) {
                return null;
            } else {
                return original.call();
            }
        }

        return original.call();
    }
}
