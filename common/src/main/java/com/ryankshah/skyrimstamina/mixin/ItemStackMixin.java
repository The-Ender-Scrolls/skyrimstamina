package com.ryankshah.skyrimstamina.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    
    /**
     * Intercept when food is finished being consumed and apply healing
     */
    @Inject(method = "finishUsingItem", at = @At("RETURN"))
    private void onFoodConsumed(Level level, LivingEntity entity, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack stack = (ItemStack)(Object)this;
        
        // Check if this item is food
        FoodProperties foodProperties = stack.get(DataComponents.FOOD);
        
        if (foodProperties != null && entity instanceof Player player && !level.isClientSide()) {
            // Calculate healing from nutrition value
            // Each nutrition point = 0.5 hearts (1 HP)
            float healAmount = foodProperties.nutrition() * 0.5F;
            
            // Heal the player directly
            player.heal(healAmount);
        }
    }
}