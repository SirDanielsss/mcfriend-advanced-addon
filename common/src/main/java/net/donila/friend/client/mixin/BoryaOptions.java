package net.donila.friend.client.mixin;

import net.donila.friend.client.ModSettingsScreen;
import net.donila.friend.platform.ClientOnly;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@ClientOnly
@Mixin(OptionsScreen.class)
public abstract class BoryaOptions extends Screen {
    protected BoryaOptions(Component title) {
        super(title);
    }

    @ModifyArg(
        method = "init",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToFooter(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;")
    )
    private LayoutElement mcfriend$addSettings(LayoutElement footer) {
        if (!(footer instanceof Button done)) {
            return footer;
        }

        done.setWidth(150);
        LinearLayout row = LinearLayout.horizontal().spacing(8);
        row.addChild(Button.builder(Component.translatable("mcfriend.settings.title"),
            button -> minecraft.setScreen(new ModSettingsScreen(this))).width(150).build());
        row.addChild(done);
        return row;
    }
}
