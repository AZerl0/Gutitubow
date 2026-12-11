package com.azerl0.gutitubow.ability.abilities;

import com.azerl0.gutitubow.ability.Ability;
import com.azerl0.gutitubow.ability.AbilityContext;
import com.azerl0.gutitubow.ability.AbilityType;
import com.azerl0.gutitubow.game.GamePhase;
import com.azerl0.gutitubow.gameplayer.GamePlayer;
import com.azerl0.gutitubow.util.MathUtil;
import io.papermc.paper.event.entity.EntityLandEvent;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public class CrashAbility extends Ability {
    private final int COOLDOWN = 7 * 20;

    public CrashAbility(AbilityContext context) {
        super(context);
    }

    @Override
    public @NotNull AbilityType getType() {
        return AbilityType.CRASH;
    }

    @Override
    public void onLand(EntityLandEvent event) {
        if (hasCompassCooldown()) return;
        if (event.getFallDistance() < 4) return;
        if (context.game().isStarted() && context.game().getPhase() == GamePhase.PHASE0) return;
        if (isErasing()) {
            erasureEffect();
            return;
        }

        double r = MathUtil.getLerp(event.getFallDistance(), 4.0, 15.0, 2.0, 8.0);
        int duration = (int) MathUtil.getLerp(event.getFallDistance(), 4.0, 15.0, 50, 110);

        Location location = event.getEntity().getLocation();
        for (Player nearPlayer : location.getNearbyPlayers(r)) {
            if (nearPlayer.getGameMode() == GameMode.SPECTATOR) continue;
            if (context.game().isTeammate(nearPlayer.getUniqueId(), playerUUID)) continue;
            GamePlayer gamePlayer = context.game().getGamePlayer(nearPlayer);
            gamePlayer.setStunTick(duration);
            Vector knockback = nearPlayer.getLocation().toVector()
                    .subtract(location.clone().add(0.0, -0.2, 0.0).toVector())
                    .normalize()
                    .multiply(1.5);
            nearPlayer.setVelocity(knockback);
        }
        event.getEntity().getWorld().playSound(location, Sound.BLOCK_ANVIL_LAND, 0.75f, 0.5f);
        Particle.EXPLOSION_EMITTER.builder()
                .location(location)
                .spawn();
        Block landBlock = location.clone().add(0.0, -0.5, 0.0).getBlock();
        Particle.BLOCK.builder()
                .location(location)
                .data(landBlock.getBlockData())
                .offset(0.5, 0.0, 0.0)
                .spawn();
        setCompassCooldown(COOLDOWN);
        startCompassCooldownTask();
    }
}
