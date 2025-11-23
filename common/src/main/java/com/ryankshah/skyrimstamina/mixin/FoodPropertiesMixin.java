package com.ryankshah.skyrimstamina.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodProperties.class)
public class FoodPropertiesMixin {

    /**
     * Add healing after food is consumed, but let vanilla handle the eating process
     */
    @Inject(method = "onConsume", at = @At("TAIL"))
    private void addHealingAfterConsume(Level level, LivingEntity entity, ItemStack stack,
                                        Consumable consumable, CallbackInfo ci) {
        FoodProperties properties = (FoodProperties)(Object)this;

        // Only heal players on server side
        if (entity instanceof Player player && !level.isClientSide()) {
            // Calculate healing from nutrition value
            // Each nutrition point = 0.5 hearts (1 HP)
            float healAmount = properties.nutrition() * 0.5F;

            // Heal the player directly
            player.heal(healAmount);
        }
    }
}