package com.premiumlook.mixin;

import com.premiumlook.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin extends ClickableWidget {
    @Unique private float hover;
    @Unique private long last;

    private PressableWidgetMixin(int x, int y, int w, int h, Text message) {
        super(x, y, w, h, message);
    }

    // Poore button (box, text, icon) ko hover par zoom karna
    @Inject(method = "renderWidget", at = @At("HEAD"))
    private void premiumlook$zoomStart(DrawContext ctx, int mouseX, int mouseY,
                                       float delta, CallbackInfo ci) {
        long now = Util.getMeasuringTimeMs();
        float step = Math.min((now - last) / 120f, 1f);
        last = now;
        float target = this.active && this.isSelected() ? 1f : 0f;
        hover += (target - hover) * step;

        float cx = getX() + getWidth() / 2f, cy = getY() + getHeight() / 2f;
        float scale = 1f + Theme.ZOOM * hover;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(cx, cy);
        ctx.getMatrices().scale(scale, scale);
        ctx.getMatrices().translate(-cx, -cy);
    }

    @Inject(method = "renderWidget", at = @At("RETURN"))
    private void premiumlook$zoomEnd(DrawContext ctx, int mouseX, int mouseY,
                                     float delta, CallbackInfo ci) {
        ctx.getMatrices().popMatrix();
    }

    // Vanilla button texture ki jagah gol premium box
    @Inject(method = "drawButton", at = @At("HEAD"), cancellable = true)
    private void premiumlook$box(DrawContext ctx, CallbackInfo ci) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();
        int shadow = Theme.fade(0x55000000, alpha);
        Theme.roundRect(ctx, x, y + 2, w, h, Theme.RADIUS, shadow, shadow);
        int border = Theme.fade(Theme.mix(Theme.BORDER, Theme.HOVER_BORDER, hover), alpha);
        Theme.roundRect(ctx, x, y, w, h, Theme.RADIUS, border, border);
        Theme.roundRect(ctx, x + 1, y + 1, w - 2, h - 2, Theme.RADIUS - 1,
                Theme.fade(Theme.mix(Theme.TOP, Theme.HOVER_TOP, hover), alpha),
                Theme.fade(Theme.mix(Theme.BOTTOM, Theme.HOVER_BOTTOM, hover), alpha));
        ci.cancel();
    }
}
