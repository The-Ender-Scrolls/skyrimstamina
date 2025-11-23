package com.ryankshah.skyrimstamina.mixin.client;

import com.ryankshah.skyrimstamina.data.StaminaAccessor;
import com.ryankshah.skyrimstamina.data.StaminaData;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
    
    /**
     * Replace the food level check with stamina check
     */
    @Inject(method = "hasEnoughFoodToSprint", at = @At("HEAD"), cancellable = true)
    private void checkStaminaForSprint(CallbackInfoReturnable<Boolean> cir) {
        LocalPlayer player = (LocalPlayer)(Object)this;
        
        // Always allow sprinting if mounted or can fly
        if (player.isPassenger() || player.getAbilities().mayfly) {
            cir.setReturnValue(true);
            return;
        }
        
        // Check stamina instead of food
        StaminaData staminaData = ((StaminaAccessor)player).skyrimstamina$getStaminaData();
        cir.setReturnValue(staminaData.canSprint());
    }
}