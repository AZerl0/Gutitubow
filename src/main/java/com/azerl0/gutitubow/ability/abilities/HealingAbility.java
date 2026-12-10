package com.azerl0.gutitubow.ability.abilities;

import com.azerl0.gutitubow.ability.Ability;
import com.azerl0.gutitubow.ability.AbilityContext;
import com.azerl0.gutitubow.ability.AbilityType;
import com.azerl0.gutitubow.event.gameplayer.GamePlayerPreDamageEvent;
import com.azerl0.gutitubow.event.gameplayer.GamePlayerSneakingEvent;
import com.azerl0.gutitubow.game.GutitubowGameMode;
import com.azerl0.gutitubow.gameplayer.GamePlayer;
import com.azerl0.gutitubow.team.GameTeam;
import com.azerl0.gutitubow.util.ComponentUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class HealingAbility extends Ability {
    private boolean isHealing = false;
    private int healingProgress = 0;

    public HealingAbility(AbilityContext context) {
        super(context);
    }

    @Override
    public @NotNull AbilityType getType() {
        return AbilityType.HEALING;
    }

    @Override
    public void onToggleSneak(PlayerToggleSneakEvent event) {
        if (event.isSneaking()) {
            Player player = getPlayer();
            if (player == null) return;
            double maxHp = Objects.requireNonNull(player.getAttribute(Attribute.MAX_HEALTH)).getValue();
            if (player.getHealth() < maxHp) isHealing = true;
        } else {
            isHealing = false;
            healingProgress = 0;
        }
    }

    @Override
    public void onSneaking(GamePlayerSneakingEvent event) {
        if (isHealing) {
            Player player = event.getPlayer();
            healingProgress++;
            if (healingProgress >= 10 * 20) {
                heal(player);
                healingProgress = 0;
            } else {
                Component subtitle = ComponentUtil.getGaugeComponent(
                        Component.text("治癒中... ").color(NamedTextColor.GREEN),
                        healingProgress,
                        10 * 20,
                        NamedTextColor.GREEN,
                        NamedTextColor.GRAY
                );
                    Title title = Title.title(Component.empty(),
                            subtitle,
                            Title.Times.times(
                                    java.time.Duration.ofMillis(0),
                                    java.time.Duration.ofSeconds(1),
                                    java.time.Duration.ofMillis(500)
                            ));
                player.showTitle(title);
                Location location = player.getLocation();
                Particle.WAX_OFF.builder()
                        .location(location)
                        .count(3)
                        .speed(0)
                        .offset(1.25, 1.0, 1.25)
                        .spawn();
                if (player.getWorld().getGameTime() % 3 == 0) {
                    Particle.END_ROD.builder()
                            .location(location)
                            .count(1)
                            .speed(0)
                            .offset(1.25, 1.0, 1.25)
                            .spawn();
                }
            }
        }
    }

    @Override
    public void onDamage(GamePlayerPreDamageEvent event) {
        if (event.isCancelled()) return;
        if (!isHealing) return;

        Player player = event.getPlayer();

        Title title = Title.title(Component.empty(),
                Component.text("治癒が中断された").color(NamedTextColor.RED),
                Title.Times.times(
                        java.time.Duration.ofMillis(0),
                        java.time.Duration.ofSeconds(1),
                        java.time.Duration.ofMillis(500)
                ));
        player.showTitle(title);
        player.playSound(player, Sound.BLOCK_AMETHYST_BLOCK_STEP, 1.0f, 0.5f);
    }

    private void heal(Player player) {
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 2.0f);
        Particle.HEART.builder()
                .location(player.getEyeLocation().clone().add(0.0, 1.0, 0.0))
                .count(10)
                .offset(0.3, 0.3, 0.3)
                .spawn();
        Title title = Title.title(Component.empty(),
                Component.text("治癒完了").color(NamedTextColor.GREEN),
                Title.Times.times(
                        java.time.Duration.ofMillis(0),
                        java.time.Duration.ofSeconds(1),
                        java.time.Duration.ofMillis(500)
                ));
        player.showTitle(title);
        getGamePlayer().healOneHeart();

        GutitubowGameMode gameMode = context.game().getGameSetting().getGameMode();
        if (gameMode.isTeamMode()) {
            GameTeam team = context.game().getGameTeam(player);
            if (team != null) {
                for (GamePlayer teammateGamePlayer : team.getPlayersWithout(playerUUID)) {
                    Player teammate = teammateGamePlayer.getPlayer();
                    if (teammate == null) continue;
                    double distance = teammate.getLocation().distance(player.getLocation());
                    if (distance <= 5) {
                        teammateGamePlayer.healOneHeart();
                    }
                }
            }
        }
    }
}
