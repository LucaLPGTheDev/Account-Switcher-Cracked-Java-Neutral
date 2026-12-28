package dev.thelucalpg.accountswitcher.mixin;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.screens.accounts.AccountsScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void accountSwitcher$addButton(CallbackInfo ci) {
        TitleScreen screen = (TitleScreen) (Object) this;
        screen.addDrawableChild(ButtonWidget.builder(Text.literal("Account Switcher"), button ->
            MeteorClient.mc.setScreen(new AccountsScreen(GuiThemes.get()))
        ).dimensions(screen.width - 112, Math.max(8, screen.height - 34), 104, 20).build());
    }
}
