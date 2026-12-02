package com.azerl0.gutitubow.profiler;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public class ProfileManager {
    private final Map<UUID, Profile> playerProfiles = new HashMap<>();
    private final SkinDataManager skinDataManager;

    public ProfileManager(SkinDataManager skinDataManager) {
        this.skinDataManager = skinDataManager;
    }

    public @Nullable Profile getProfile(UUID uuid) {
        return playerProfiles.get(uuid);
    }

    public @NotNull Profile getProfile(Player player) {
        if (playerProfiles.containsKey(player.getUniqueId())) {
            return playerProfiles.get(player.getUniqueId());
        } else {
            Profile profile = new Profile(player, skinDataManager);
            playerProfiles.put(player.getUniqueId(), profile);
            return profile;
        }
    }

    public void allProfileConsumer(Consumer<Profile> profile) {
        for (Profile profileValue : playerProfiles.values()) {
            profile.accept(profileValue);
        }
    }
}
