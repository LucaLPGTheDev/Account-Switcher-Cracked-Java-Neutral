package dev.thelucalpg.accountswitcher;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;

public final class AccountSwitcherAddon implements ClientModInitializer {
    private static Session launcherSession;

    @Override
    public void onInitializeClient() {
        launcherSession = MinecraftClient.getInstance().getSession();
        ProfileStore.load();
    }

    public static Session getLauncherSession() {
        return launcherSession;
    }
}
