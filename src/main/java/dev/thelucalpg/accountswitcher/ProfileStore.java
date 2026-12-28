package dev.thelucalpg.accountswitcher;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;

public final class ProfileStore {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("account-switcher.properties");
    private static final List<String> PROFILES = new ArrayList<>();
    private static String activeProfile;

    private ProfileStore() {}

    public static synchronized void load() {
        PROFILES.clear();
        Properties properties = new Properties();
        if (Files.isRegularFile(FILE)) {
            try (Reader reader = Files.newBufferedReader(FILE)) {
                properties.load(reader);
            } catch (IOException exception) {
                System.err.println("[Account Switcher] Could not read profiles: " + exception.getMessage());
            }
        }

        int count;
        try {
            count = Math.max(0, Math.min(100, Integer.parseInt(properties.getProperty("count", "0"))));
        } catch (NumberFormatException exception) {
            count = 0;
        }

        Set<String> unique = new LinkedHashSet<>();
        for (int i = 0; i < count; i++) {
            String name = properties.getProperty("profile." + i, "");
            if (isValidUsername(name)) unique.add(name);
        }
        PROFILES.addAll(unique);

        activeProfile = properties.getProperty("active", "");
        if (!isValidUsername(activeProfile) || !PROFILES.contains(activeProfile)) {
            activeProfile = PROFILES.isEmpty() ? null : PROFILES.get(0);
        }

        if (PROFILES.isEmpty()) {
            String current = net.minecraft.client.MinecraftClient.getInstance().getSession().getUsername();
            if (isValidUsername(current)) {
                PROFILES.add(current);
                activeProfile = current;
            }
        }
        save();
    }

    public static synchronized List<String> getProfiles() {
        return List.copyOf(PROFILES);
    }

    public static synchronized String getActiveProfile() {
        return activeProfile;
    }

    public static synchronized boolean add(String username) {
        if (!isValidUsername(username) || PROFILES.contains(username)) return false;
        PROFILES.add(username);
        if (activeProfile == null) activeProfile = username;
        save();
        return true;
    }

    public static synchronized boolean remove(String username) {
        if (!PROFILES.remove(username)) return false;
        if (username.equals(activeProfile)) activeProfile = PROFILES.isEmpty() ? null : PROFILES.get(0);
        save();
        return true;
    }

    public static synchronized void setActive(String username) {
        if (PROFILES.contains(username)) {
            activeProfile = username;
            save();
        }
    }

    public static boolean isValidUsername(String username) {
        return username != null && username.matches("[A-Za-z0-9_]{3,16}");
    }

    private static synchronized void save() {
        Properties properties = new Properties();
        properties.setProperty("count", Integer.toString(PROFILES.size()));
        for (int i = 0; i < PROFILES.size(); i++) {
            properties.setProperty("profile." + i, PROFILES.get(i));
        }
        if (activeProfile != null) properties.setProperty("active", activeProfile);

        try {
            Files.createDirectories(FILE.getParent());
            Path temporary = FILE.resolveSibling(FILE.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary)) {
                properties.store(writer, "Local profile names only. No credentials or tokens are stored.");
            }
            try {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicMoveFailure) {
                Files.move(temporary, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            System.err.println("[Account Switcher] Could not save profiles: " + exception.getMessage());
        }
    }
}
