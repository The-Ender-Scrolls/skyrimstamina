package com.ryankshah.skyrimstamina.mixin.client;

import com.ryankshah.skyrimstamina.data.StaminaAccessor;
import com.ryankshah.skyrimstamina.data.StaminaData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {

    @Shadow @Final private RandomSource random;
    @Shadow @Final private Minecraft minecraft;

    private static final ResourceLocation FOOD_EMPTY_SPRITE =
            ResourceLocation.withDefaultNamespace("hud/food_empty");
    private static final ResourceLocation FOOD_HALF_SPRITE =
            ResourceLocation.withDefaultNamespace("hud/food_half");
    private static final ResourceLocation FOOD_FULL_SPRITE =
            ResourceLocation.withDefaultNamespace("hud/food_full");

    /**
     * Replace the food rendering with stamina visualization using vanilla food icons
     */
    @Inject(
            method = "renderFood",
            at = @At("HEAD"),
            cancellable = true
    )
    private void renderStaminaBar(GuiGraphics guiGraphics, Player player, int y, int x, CallbackInfo ci) {
        // Get stamina data
        StaminaData staminaData = ((StaminaAccessor)player).skyrimstamina$getStaminaData();

        float currentStamina = staminaData.getStamina();
        float maxStamina = staminaData.getMaxStamina();
        boolean isExhausted = staminaData.isExhausted();

        // Convert stamina to food-level equivalent (0-20)
        // maxStamina (100) -> 20 food points
        // Each food icon represents 5 stamina points
        int staminaLevel = Math.round((currentStamina / maxStamina) * 20.0F);

        // Render 10 food icons (20 half-icons total)
        for (int i = 0; i < 10; i++) {
            int posX = x - i * 8 - 9;
            int posY = y;

            // Add shake effect when exhausted
            if (isExhausted && this.minecraft.gui.getGuiTicks() % 2 == 0) {
                posY += this.random.nextInt(3) - 1;
            }

            // Empty icon background
            guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, FOOD_EMPTY_SPRITE, posX, posY, 9, 9);

            // Determine which sprite to render based on stamina level
            int iconValue = i * 2; // Each icon represents 2 food points (10 stamina)

            if (iconValue + 1 < staminaLevel) {
                // Full icon
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, FOOD_FULL_SPRITE, posX, posY, 9, 9);
            } else if (iconValue + 1 == staminaLevel) {
                // Half icon
                guiGraphics.blitSprite(RenderPipelines.GUI_TEXTURED, FOOD_HALF_SPRITE, posX, posY, 9, 9);
            }
            // Otherwise, only the empty background shows
        }

        // Cancel the original food rendering
        ci.cancel();
    }
}