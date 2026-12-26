package com.premiumlook.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.pack.PackListWidget;
import net.minecraft.client.gui.screen.pack.PackScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Mixin(PackScreen.class)
public abstract class PackScreenMixin extends Screen {
    private PackScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void premiumlook$deleteButton(CallbackInfo ci) {
        addDrawableChild(ButtonWidget.builder(Text.literal("Delete Pack"), b -> premiumlook$ask())
                .dimensions(8, 8, 90, 20).build());
    }

    // Jis pack par click kiya hai us ko confirm karke delete karna
    @Unique
    private void premiumlook$ask() {
        for (Element child : children()) {
            if (!(child instanceof EntryListWidget<?> list)) continue;
            Object entry = list.getSelectedOrNull();
            if (entry == null) entry = list.getFocused();
            if (!(entry instanceof PackListWidget.ResourcePackEntry pack)) continue;
            String name = pack.getName();
            if (!name.startsWith("file/")) continue; // default packs delete nahi hote

            MinecraftClient mc = MinecraftClient.getInstance();
            Screen back = this;
            Path file = mc.getResourcePackDir().resolve(name.substring(5));
            mc.setScreen(new ConfirmScreen(yes -> {
                if (yes) premiumlook$delete(file);
                mc.setScreen(back);
            }, Text.literal("Yeh pack delete karein?"), Text.literal(name.substring(5))));
            return;
        }
    }

    @Unique
    private static void premiumlook$delete(Path root) {
        try (Stream<Path> walk = Files.walk(root)) {
            List<Path> all = walk.sorted(Comparator.reverseOrder()).toList();
            for (Path p : all) Files.delete(p);
        } catch (IOException e) {
            System.err.println("Premium Look: delete nahi hua: " + e.getMessage());
        }
    }
}
