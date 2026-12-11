package com.azerl0.gutitubow.ability.abilities;

import com.azerl0.gutitubow.ability.Ability;
import com.azerl0.gutitubow.ability.AbilityContext;
import com.azerl0.gutitubow.ability.AbilityType;
import com.azerl0.gutitubow.game.GamePhase;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class MindsEyeAbility extends Ability {
    private final Set<UUID> detectingPlayers = new HashSet<>();


    public MindsEyeAbility(AbilityContext context) {
        super(context);
    }

    @Override
    public @NotNull AbilityType getType() {
        return AbilityType.MINDSEYE;
    }

    @Override
    protected void onReset() {
        Player player = getPlayer();
        if (player == null) return;

        for (UUID uuid : new HashSet<>(detectingPlayers)) {
            Player trackingPlayer = Bukkit.getPlayer(uuid);
            if (trackingPlayer == null) continue;
            removeDetectingPlayer(trackingPlayer);
        }
        detectingPlayers.clear();
    }

    @Override
    protected void onTick() {
        Player player = getPlayer();
        if (player == null) return;

        Set<UUID> oldDetectedPlayers = new HashSet<>(detectingPlayers);
        detectingPlayers.clear();
        for (UUID uuid : oldDetectedPlayers) {
            Player detectedPlayer = Bukkit.getPlayer(uuid);
            if (detectedPlayer == null) continue;

            if (detectedPlayer.getLocation().distance(player.getLocation()) > 16.0) {
                removeDetectingPlayer(detectedPlayer);
            } else {
                detectingPlayers.add(uuid);
            }
        }
        if (context.game().isStarted() && context.game().getPhase() == GamePhase.PHASE0) return;
        if (player.getGameMode() == GameMode.SPECTATOR) return;
        if (isErasing()) return;
        for (Player nearPlayer : player.getLocation().getNearbyPlayers(16.0)) {
            if (context.game().isTeammate(player, nearPlayer)) continue;
            if (detectingPlayers.contains(nearPlayer.getUniqueId())) continue;
            if (nearPlayer.getGameMode() == GameMode.SPECTATOR) continue;
            double distance = nearPlayer.getLocation().distance(player.getLocation());
            if (distance > 16.0) continue;

            detectingPlayers.add(nearPlayer.getUniqueId());
            player.playSound(player, Sound.ENTITY_ALLAY_ITEM_THROWN, 1.0f, 1.0f);
            context.glowManager().setGlowColor(player, nearPlayer, NamedTextColor.RED);
            context.glowManager().addGlow(player, nearPlayer);
        }
    }

    private void removeDetectingPlayer(@NotNull Player detectingPlayer) {
        Player player = getPlayer();
        if (player == null) return;

        detectingPlayers.remove(detectingPlayer.getUniqueId());
        context.glowManager().setGlowColor(player, detectingPlayer, NamedTextColor.WHITE);
        context.glowManager().removeGlow(player, detectingPlayer);
    }
}
