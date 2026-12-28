package dev.thelucalpg.accountswitcher.mixin;

import dev.thelucalpg.accountswitcher.AccountSwitcherScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin() {
        super(Text.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void accountSwitcher$addButton(CallbackInfo ci) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Account Switcher"), button ->
            MinecraftClient.getInstance().setScreen(new AccountSwitcherScreen((Screen) (Object) this))
        ).dimensions(this.width - 112, Math.max(8, this.height - 34), 104, 20).build());
    }
}
