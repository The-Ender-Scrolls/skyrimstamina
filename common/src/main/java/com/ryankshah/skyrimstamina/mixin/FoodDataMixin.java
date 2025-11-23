package com.ryankshah.skyrimstamina.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FoodData.class)
public abstract class FoodDataMixin {

    @Shadow
    private int foodLevel;

    @Shadow
    private float saturationLevel;

    @Inject(method = "needsFood", at = @At("HEAD"), cancellable = true)
    private void alwaysNeedFood(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }

    /**
     * Override tick to prevent hunger mechanics but keep food level stable
     */
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void disableHungerSystem(ServerPlayer player, CallbackInfo ci) {
        // Keep food level at max so player can always eat
        this.foodLevel = 20;
        this.saturationLevel = 5.0F;

        // Cancel the entire hunger system (no drain, no regen)
        ci.cancel();
    }

    /**
     * Allow eating regardless of hunger level
     */
    @Inject(method = "eat(IF)V", at = @At("HEAD"), cancellable = true)
    private void allowEating(int nutrition, float saturation, CallbackInfo ci) {
        // Do nothing - don't add to food level or saturation
        // This allows the eating animation to play without affecting hunger
        ci.cancel();
    }
}