package net.donila.friend.client.mixin;

import net.donila.friend.client.ModSettingsScreen;
import net.donila.friend.platform.ClientOnly;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@ClientOnly
@Mixin(OptionsScreen.class)
public abstract class BoryaOptions extends Screen {
    protected BoryaOptions(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void mcfriend$addSettings(CallbackInfo ci) {
        Text doneLabel = new TranslatableText("gui.done");
        for (Element widget : children()) {
            if (widget instanceof ButtonWidget) {
                ButtonWidget done = (ButtonWidget) widget;
                if (doneLabel.equals(done.getMessage())) {
                    int buttonWidth = Math.min(150, (width - 16) / 2);
                    done.setWidth(buttonWidth);
                    done.x = width / 2 + 4;
                    addButton(new ButtonWidget(width / 2 - 4 - buttonWidth, done.y, buttonWidth, done.getHeight(),
                        new TranslatableText("mcfriend.settings.title"),
                        button -> client.openScreen(new ModSettingsScreen(this))));
                    return;
                }
            }
        }
    }
}
