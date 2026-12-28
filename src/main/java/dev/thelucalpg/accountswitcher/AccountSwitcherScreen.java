package dev.thelucalpg.accountswitcher;

import dev.thelucalpg.accountswitcher.mixin.MinecraftClientSessionAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.session.Session;
import net.minecraft.text.Text;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

public final class AccountSwitcherScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget usernameField;
    private String status = "Local profiles only. No Microsoft credentials are stored.";

    public AccountSwitcherScreen(Screen parent) {
        super(Text.literal("Account Switcher"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int center = width / 2;
        usernameField = new TextFieldWidget(textRenderer, center - 100, 54, 200, 20, Text.literal("Username"));
        usernameField.setMaxLength(16);
        usernameField.setTextPredicate(value -> value.matches("[A-Za-z0-9_]*"));
        addDrawableChild(usernameField);

        addDrawableChild(ButtonWidget.builder(Text.literal("Add profile"), button -> addProfile())
            .dimensions(center + 105, 54, 90, 20).build());

        int rowY = 91;
        for (String profile : ProfileStore.getProfiles()) {
            String label = profile.equals(ProfileStore.getActiveProfile()) ? profile + "  [active]" : profile;
            addDrawableChild(ButtonWidget.builder(Text.literal(label), button -> applyProfile(profile))
                .dimensions(center - 100, rowY, 145, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Delete"), button -> {
                ProfileStore.remove(profile);
                MinecraftClient.getInstance().setScreen(new AccountSwitcherScreen(parent));
            }).dimensions(center + 50, rowY, 60, 20).build());
            rowY += 25;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Restore launcher session"), button -> restoreLauncherSession())
            .dimensions(center - 100, Math.min(height - 55, rowY + 8), 200, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), button -> close())
            .dimensions(center - 100, height - 30, 200, 20).build());
    }

    private void addProfile() {
        String username = usernameField.getText().trim();
        if (!ProfileStore.isValidUsername(username)) {
            status = "Username must be 3–16 letters, numbers or underscores.";
            return;
        }
        if (!ProfileStore.add(username)) {
            status = "That profile already exists.";
            return;
        }
        MinecraftClient.getInstance().setScreen(new AccountSwitcherScreen(parent));
    }

    private void applyProfile(String username) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() != null) {
            status = "Disconnect from the current server before switching profiles.";
            return;
        }

        UUID offlineUuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
        Session localSession = new Session(username, offlineUuid, "", Optional.empty(), Optional.empty());
        ((MinecraftClientSessionAccessor) client).accountSwitcher$setSession(localSession);
        ProfileStore.setActive(username);
        status = "Switched to " + username + ". This is not an authenticated online account.";
    }

    private void restoreLauncherSession() {
        Session original = AccountSwitcherAddon.getLauncherSession();
        if (original == null) {
            status = "Original launcher session is unavailable.";
            return;
        }
        ((MinecraftClientSessionAccessor) MinecraftClient.getInstance()).accountSwitcher$setSession(original);
        status = "Restored the session supplied by the launcher.";
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Avoid Screen's blur pass: other client mods may already have blurred this frame.
        context.fill(0, 0, width, height, 0xC0101010);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
            Text.literal("Choose a saved profile or add a local username."), width / 2, 39, 0xAAAAAA);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(status), width / 2, height - 43, 0xFFFF55);
        super.render(context, mouseX, mouseY, delta);
    }
}
