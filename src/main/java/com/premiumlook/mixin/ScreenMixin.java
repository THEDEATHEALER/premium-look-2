package com.premiumlook.mixin;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Shadow public int width;
    @Shadow public int height;

    @Unique private static final Identifier BG = Identifier.of("premiumlook", "background.png");

    // Ghoomne wale panorama ki jagah ek ruki hui picture
    @Inject(method = "renderPanoramaBackground", at = @At("HEAD"), cancellable = true)
    private void premiumlook$draw(DrawContext ctx, float delta, CallbackInfo ci) {
        // 16:9 picture ko stretch kiye baghair poori screen par phailana
        float scale = Math.max(width / 1920f, height / 1080f);
        int w = (int) Math.ceil(1920 * scale);
        int h = (int) Math.ceil(1080 * scale);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, BG,
                (width - w) / 2, (height - h) / 2, 0f, 0f, w, h, w, h);
        ci.cancel();
    }
}
