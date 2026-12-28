package dev.thelucalpg.accountswitcher.mixin;

import dev.thelucalpg.accountswitcher.AccountSwitcherScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiplayerScreen.class)
public abstract class MultiplayerScreenMixin extends Screen {
    protected MultiplayerScreenMixin() {
        super(Text.empty());
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void accountSwitcher$addButton(CallbackInfo ci) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Account Switcher"), button ->
            MinecraftClient.getInstance().setScreen(new AccountSwitcherScreen((Screen) (Object) this))
        ).dimensions(this.width - 112, 8, 104, 20).build());
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void accountSwitcher$renderCredit(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        context.drawCenteredTextWithShadow(this.textRenderer,
            Text.literal("Account Switcher Made By -TheLucaLPG"), this.width / 2, this.height - 12, 0xFFFFFF);
    }
}
