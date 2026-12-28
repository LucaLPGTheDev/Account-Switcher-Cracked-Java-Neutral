package dev.thelucalpg.accountswitcher.mixin;

import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.screens.accounts.AccountsScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerScreen.class)
public abstract class MultiplayerScreenMixin {
    @Inject(method = "init", at = @At("TAIL"))
    private void accountSwitcher$addButton(CallbackInfo ci) {
        MultiplayerScreen screen = (MultiplayerScreen) (Object) this;
        screen.addDrawableChild(ButtonWidget.builder(Text.literal("Account Switcher"), button ->
            MeteorClient.mc.setScreen(new AccountsScreen(GuiThemes.get()))
        ).dimensions(screen.width - 112, 8, 104, 20).build());
    }
}
