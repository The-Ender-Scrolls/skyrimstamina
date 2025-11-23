package com.ryankshah.skyrimstamina.mixin;

import com.ryankshah.skyrimstamina.data.StaminaAccessor;
import com.ryankshah.skyrimstamina.data.StaminaData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    
    /**
     * Force stop sprinting when stamina is depleted
     */
    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void preventSprintingWithoutStamina(boolean sprinting, CallbackInfo ci) {
        LivingEntity entity = (LivingEntity)(Object)this;
        
        if (entity instanceof Player player && sprinting) {
            StaminaData staminaData = ((StaminaAccessor)player).skyrimstamina$getStaminaData();
            
            // Prevent sprinting if no stamina or exhausted
            if (!staminaData.canSprint()) {
                ci.cancel();
            }
        }
    }
}