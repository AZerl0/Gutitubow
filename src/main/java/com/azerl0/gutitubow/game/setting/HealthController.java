package com.azerl0.gutitubow.game.setting;

import com.azerl0.gutitubow.gui.guis.HealthControllerGUI;
import com.azerl0.gutitubow.util.PlayerUtil;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;

public class HealthController {
    private double defaultHealth = 6;
    private double bedrockOffset = 0;
    private Map<UUID, Double> healthOffset = new HashMap<>();
    private HealthControllerGUI gui = new HealthControllerGUI(this);

    public double getDefaultHealth() {
        return defaultHealth;
    }

    public void setDefaultHealth(double health) {
        this.defaultHealth = health;
    }

    public double getBedrockOffset() {
        return bedrockOffset;
    }

    public void setBedrockOffset(double health) {
        this.bedrockOffset = health;
    }

    public double getHealthOffset(@NotNull Player player) {
        return healthOffset.getOrDefault(player.getUniqueId(), 0.0);
    }

    public void cleanupPlayerOffset() {
        for (UUID uuid : new HashSet<>(healthOffset.keySet())) {
            if (healthOffset.get(uuid) == 0.0) healthOffset.remove(uuid);
        }
    }

    public void resetPlayerOffset(@NotNull Player player) {
        healthOffset.remove(player.getUniqueId());
    }

    public void setPlayerOffset(@NotNull Player player, double offsetHealth) {
        healthOffset.put(player.getUniqueId(), offsetHealth);
    }

    public double getHealth(Player player) {
        return defaultHealth + getHealthOffset(player) + (PlayerUtil.isBedrock(player) ? bedrockOffset : 0.0);
    }

    public Map<UUID, Double> healthOffsetMap() {
        return new HashMap<>(healthOffset);
    }

    public @NotNull HealthControllerGUI getGui() {
        return gui;
    }
}
