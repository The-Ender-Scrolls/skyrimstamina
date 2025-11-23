package com.ryankshah.skyrimstamina.mixin;

import com.ryankshah.skyrimstamina.data.StaminaAccessor;
import com.ryankshah.skyrimstamina.data.StaminaData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin implements StaminaAccessor {

    @Unique
    private final StaminaData skyrimstamina$staminaData = new StaminaData();

    @Override
    public StaminaData skyrimstamina$getStaminaData() {
        return skyrimstamina$staminaData;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void saveStaminaData(ValueOutput output, CallbackInfo ci) {
        output.store("skyrimstamina", CompoundTag.CODEC, skyrimstamina$staminaData.save());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void loadStaminaData(ValueInput input, CallbackInfo ci) {
        input.read("skyrimstamina", CompoundTag.CODEC).ifPresent(tag -> {
            skyrimstamina$staminaData.load(tag);
        });
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void tickStamina(CallbackInfo ci) {
        skyrimstamina$staminaData.tick((Player)(Object)this);
    }

    @Inject(method = "canEat", at = @At("HEAD"), cancellable = true)
    private void alwaysCanEat(boolean ignoreHunger, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(true);
    }

//    @Unique
//    private static final ResourceLocation STAMINA_SPEED_MODIFIER_ID = ResourceLocation.parse("skyrimstamina:sprint_speed");
//
//    @Inject(method = "tick", at = @At("TAIL"))
//    private void applyStaminaSpeedModifier(CallbackInfo ci) {
//        Player player = (Player)(Object)this;
//        StaminaData staminaData = ((StaminaAccessor)player).skyrimstamina$getStaminaData();
//
//        AttributeInstance movementSpeed = player.getAttribute(Attributes.MOVEMENT_SPEED);
//        if (movementSpeed == null) return;
//
//        // Remove old modifier
//        movementSpeed.removeModifier(STAMINA_SPEED_MODIFIER_ID);
//
//        // Apply new modifier if sprinting
//        if (player.isSprinting() && staminaData.canSprint()) {
//            float multiplier = staminaData.getSprintSpeedMultiplier();
//            AttributeModifier modifier = new AttributeModifier(
//                    STAMINA_SPEED_MODIFIER_ID,
//                    multiplier - 1.0, // -1 because base sprint is already 1.3x
//                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
//            );
//            movementSpeed.addTransientModifier(modifier);
//        }
//    }
}