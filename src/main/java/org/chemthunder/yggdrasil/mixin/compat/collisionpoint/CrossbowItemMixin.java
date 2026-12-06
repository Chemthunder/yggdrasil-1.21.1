package org.chemthunder.yggdrasil.mixin.compat.collisionpoint;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.StackReference;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.ClickType;
import net.minecraft.util.Unit;
import net.minecraft.world.World;
import org.chemthunder.yggdrasil.compat.CollisionPointCompat;
import org.chemthunder.yggdrasil.core.index.YggComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * @author AcoYT
 */
@Mixin(CrossbowItem.class)
public abstract class CrossbowItemMixin extends Item {
    public CrossbowItemMixin(Settings settings) {
        super(settings);
    }

    @Inject(
            method = "onStoppedUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/item/CrossbowItem;getLoadingSounds(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/CrossbowItem$LoadingSounds;"
            )
    )
    private void yggdrasil$loadWithHope(ItemStack stack, World world, LivingEntity user, int remainingUseTicks, CallbackInfo ci) {
        if (stack.getOrDefault(YggComponentTypes.TEMP, false)) {
            stack.set(YggComponentTypes.HOPE, Unit.INSTANCE);
        }
    }

    @Inject(method = "appendTooltip", at = @At("HEAD"))
    private void yggdrasil$hopeTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type, CallbackInfo ci) {
        if (stack.getOrDefault(YggComponentTypes.TEMP, false)) {
            tooltip.add(Text.translatable("tooltip.yggdrasil.hopeful").withColor(0x7e101a));
        }
    }

    @Override
    public boolean onClicked(ItemStack stack, ItemStack otherStack, Slot slot, ClickType clickType, PlayerEntity player, StackReference reference) {
        if (clickType == ClickType.RIGHT && stack.contains(YggComponentTypes.TEMP) && !stack.contains(YggComponentTypes.HOPE) && CollisionPointCompat.isExorcist(player)) {
            stack.set(YggComponentTypes.TEMP, !stack.getOrDefault(YggComponentTypes.TEMP, false));
            return true;
        }

        return false;
    }
}
