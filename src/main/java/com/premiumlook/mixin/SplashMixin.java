package com.premiumlook.mixin;

import com.premiumlook.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.InputStream;

@Mixin(SplashOverlay.class)
public abstract class SplashMixin {
    @Shadow private float progress;
    @Shadow private long reloadCompleteTime;

    @Unique private static final Identifier PIC = Identifier.of("premiumlook", "splash");
    @Unique private static boolean loaded;

    @Inject(method = "render", at = @At("RETURN"))
    private void premiumlook$splash(DrawContext ctx, int mouseX, int mouseY,
                                    float delta, CallbackInfo ci) {
        // Loading ke waqt resources tayyar nahi hote, is liye picture jar se seedha parhte hain
        if (!loaded) {
            try (InputStream in = SplashMixin.class
                    .getResourceAsStream("/assets/premiumlook/background.png")) {
                NativeImage image = NativeImage.read(in);
                MinecraftClient.getInstance().getTextureManager().registerTexture(
                        PIC, new NativeImageBackedTexture(() -> "premiumlook splash", image));
                loaded = true;
            } catch (Exception e) {
                return;
            }
        }
        float alpha = 1f;
        if (reloadCompleteTime > -1L) {
            alpha = 1f - (Util.getMeasuringTimeMs() - reloadCompleteTime) / 1000f;
            alpha = Math.max(0f, Math.min(1f, alpha));
        }
        if (alpha <= 0.02f) return;

        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();
        float scale = Math.max(sw / 1920f, sh / 1080f);
        int w = (int) Math.ceil(1920 * scale), h = (int) Math.ceil(1080 * scale);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, PIC, (sw - w) / 2, (sh - h) / 2,
                0f, 0f, w, h, w, h, ((int) (alpha * 255) << 24) | 0xFFFFFF);

        // neeche gol loading bar
        int bw = sw / 2, bx = (sw - bw) / 2, by = sh - 30;
        int back = Theme.fade(0xCC000000, alpha);
        Theme.roundRect(ctx, bx, by, bw, 10, 5, back, back);
        int fill = Math.max(8, (int) ((bw - 2) * Math.min(1f, progress)));
        int white = Theme.fade(0xFFFFFFFF, alpha);
        Theme.roundRect(ctx, bx + 1, by + 1, fill, 8, 4, white, white);
    }
}
