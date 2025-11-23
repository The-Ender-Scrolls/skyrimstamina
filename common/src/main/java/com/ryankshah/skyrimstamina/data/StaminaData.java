package com.ryankshah.skyrimstamina.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

public class StaminaData {
    private static final float MAX_STAMINA = 100.0F;
    private static final float STAMINA_REGEN_RATE = 1.0F; // per tick when not sprinting
    private static final float SPRINT_DRAIN_RATE = 0.5F; // per tick while sprinting
    private static final int EXHAUSTION_DURATION = 60; // 3 seconds at 20 tps

    private float stamina;
    private boolean isExhausted;
    private int exhaustionTicks;

    public StaminaData() {
        this.stamina = MAX_STAMINA;
        this.isExhausted = false;
        this.exhaustionTicks = 0;
    }

    public void tick(Player player) {
        // Handle exhaustion
        if (isExhausted) {
            exhaustionTicks--;
            if (exhaustionTicks <= 0) {
                isExhausted = false;
            }
            // Slower regen during exhaustion
            addStamina(STAMINA_REGEN_RATE * 0.3F);
            return;
        }

        // Drain stamina while sprinting
        if (player.isSprinting()) {
            drainStamina(SPRINT_DRAIN_RATE);

            // Check if stamina depleted
            if (stamina <= 0) {
                stamina = 0;
                isExhausted = true;
                exhaustionTicks = EXHAUSTION_DURATION;
                // Force stop sprinting
                player.setSprinting(false);
            }
        } else {
            // Regenerate stamina when not sprinting
            addStamina(STAMINA_REGEN_RATE);
        }
    }

    public void drainStamina(float amount) {
        stamina = Math.max(0, stamina - amount);
    }

    public void addStamina(float amount) {
        stamina = Math.min(MAX_STAMINA, stamina + amount);
    }

    public float getStamina() {
        return stamina;
    }

    public float getMaxStamina() {
        return MAX_STAMINA;
    }

    public boolean isExhausted() {
        return isExhausted;
    }

    public boolean canSprint() {
        return stamina > 0 && !isExhausted;
    }

    public int getExhaustionTicks() {
        return exhaustionTicks;
    }

    public void setStamina(float stamina) {
        this.stamina = Math.max(0, Math.min(MAX_STAMINA, stamina));
    }

    /**
     * Get sprint speed multiplier based on stamina (1.0 = normal sprint speed)
     */
    public float getSprintSpeedMultiplier() {
        if (stamina <= 0 || isExhausted) {
            return 0.0F; // Can't sprint
        }

        float staminaPercent = stamina / MAX_STAMINA;

        if (staminaPercent > 0.3F) {
            // Above 30% stamina: full speed (1.3x normal sprint)
            return 1.3F;
        } else {
            // Below 30%: linearly decrease from 1.3x to 0.8x (slower than walking)
            // At 30%: 1.3x speed
            // At 0%: 0.8x speed
            return 0.8F + (staminaPercent / 0.3F) * 0.5F;
        }
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putFloat("stamina", stamina);
        tag.putBoolean("exhausted", isExhausted);
        tag.putInt("exhaustionTicks", exhaustionTicks);
        return tag;
    }

    public void load(CompoundTag tag) {
        stamina = tag.getFloat("stamina").get();
        isExhausted = tag.getBoolean("exhausted").get();
        exhaustionTicks = tag.getInt("exhaustionTicks").get();
    }
}