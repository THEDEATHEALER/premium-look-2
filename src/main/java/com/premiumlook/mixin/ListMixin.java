package com.premiumlook.mixin;

import com.premiumlook.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.Widget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntryListWidget.class)
public abstract class ListMixin {
    // World / server list mein selected item ka box gol
    @Inject(method = "drawSelectionHighlight", at = @At("HEAD"), cancellable = true)
    private void premiumlook$selected(CallbackInfo ci,
            @com.llamalad7.mixinextras.sugar.Local(argsOnly = true) DrawContext ctx) {
        Object selected = ((EntryListWidget<?>) (Object) this).getSelectedOrNull();
        if (selected instanceof Widget e) {
            int x = e.getX(), y = e.getY(), w = e.getWidth(), h = e.getHeight();
            Theme.roundRect(ctx, x, y, w, h, 8, 0xFFFFFFFF, 0xFF9A9AA2);
            Theme.roundRect(ctx, x + 1, y + 1, w - 2, h - 2, 7, 0xFF38383E, 0xFF141417);
            ci.cancel();
        }
    }
}
