package com.azerl0.gutitubow.ability.abilities;

import com.azerl0.gutitubow.ability.Ability;
import com.azerl0.gutitubow.ability.AbilityContext;
import com.azerl0.gutitubow.ability.AbilityType;
import com.azerl0.gutitubow.event.gameplayer.GamePlayerPreDamageEvent;
import com.azerl0.gutitubow.packet.EntityBaseFlag;
import com.azerl0.gutitubow.packet.FlagState;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CamouflageAbility extends Ability {
    private double camouflageDistance = 32.0;
    private final Set<UUID> hidingPlayers = new HashSet<>();

    public CamouflageAbility(AbilityContext context) {
        super(context);
    }

    @Override
    public @NotNull AbilityType getType() {
        return AbilityType.CAMOUFLAGE;
    }

    @Override
    protected void onReset() {
        resetHidedPlayers(hidingPlayers);
    }

    @Override
    public void onDealDamage(GamePlayerPreDamageEvent event) {
        camouflageDistance = Math.max(camouflageDistance - 1, 6.0);
    }

    @Override
    protected void onTick() {
        Player player = getPlayer();
        if (player == null) return;

        Component actionBar = Component.text("迷彩範囲: " + camouflageDistance + "m").color(NamedTextColor.GREEN);
        player.sendActionBar(actionBar);
        Set<UUID> hidedPlayers = new HashSet<>(hidingPlayers);
        hidingPlayers.clear();

        for (Player anyPlayer : Bukkit.getOnlinePlayers()) {
            if (context.game().isTeammate(player, anyPlayer)) continue;
            if (anyPlayer.getGameMode() == GameMode.SPECTATOR) continue;

            double distance = anyPlayer.getLocation().distance(player.getLocation());
            if (distance < camouflageDistance) continue;

            UUID uuid = anyPlayer.getUniqueId();
            if (hidedPlayers.contains(uuid)) {
                hidedPlayers.remove(uuid);
            } else {
                context.getGutitubowManagers().entityFlagManager().setFlagState(anyPlayer, player, EntityBaseFlag.INVISIBLE, FlagState.FORCE_ADDED);
                Particle.CLOUD.builder()
                        .receivers(anyPlayer)
                        .location(player.getLocation())
                        .offset(0.05, 1.25, 0.05)
                        .speed(0.1)
                        .count(10)
                        .force(true)
                        .spawn();
            }
            hidingPlayers.add(uuid);
        }
        resetHidedPlayers(hidedPlayers);
    }

    private void resetHidedPlayers(Set<UUID> players) {
        Player player = getPlayer();
        if (player == null) return;

        for (UUID uuid : players) {
            Player hidingPlayer = Bukkit.getPlayer(uuid);
            if (hidingPlayer == null) continue;
            context.getGutitubowManagers().entityFlagManager().setFlagState(hidingPlayer, player, EntityBaseFlag.INVISIBLE, FlagState.DEFAULT);
        }
    }
}
