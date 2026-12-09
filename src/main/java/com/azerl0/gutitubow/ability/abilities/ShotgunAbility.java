package com.azerl0.gutitubow.ability.abilities;

import com.azerl0.gutitubow.ability.Ability;
import com.azerl0.gutitubow.ability.AbilityContext;
import com.azerl0.gutitubow.ability.AbilityType;
import com.azerl0.gutitubow.event.gameplayer.GamePlayerPreDamageEvent;
import com.azerl0.gutitubow.event.gameplayer.GamePlayerShootEvent;
import com.azerl0.gutitubow.util.ArrowUtil;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public class ShotgunAbility extends Ability {
    private final String SHOTGUN_ARROW_TAG = "gutitubow.shotgun_ability.arrow";

    public ShotgunAbility(AbilityContext context) {
        super(context);
    }

    @Override
    public @NotNull AbilityType getType() {
        return AbilityType.SHOTGUN;
    }

    @Override
    public void onGamePlayerShoot(GamePlayerShootEvent event) {
        if (event.isCancelled()) return;
        if (event.getShootReason() != GamePlayerShootEvent.ShootReason.DEFAULT) return;
        if (isErasing()) {
            erasureEffect();
            return;
        }
        Vector baseV = event.getDirection();
        double diff = 15;
        Player player = event.getPlayer();
        Arrow origin = null;
        Projectile projectile = event.getProjectile();
        if (projectile instanceof Arrow arrowProjectile) origin = arrowProjectile;

        for (int i = -2; i < 3; i++) {
            if (i == 0) continue;
            Vector v = baseV.clone().rotateAroundY(Math.toRadians(diff * i));

            Arrow arrow = player.getWorld().spawn(player.getEyeLocation(), Arrow.class);
            arrow.setShooter(player);
            arrow.setVelocity(v);
            arrow.addScoreboardTag(SHOTGUN_ARROW_TAG);
            if (origin != null) arrow.setCritical(origin.isCritical());
            ArrowUtil.setFixRotation(arrow, v);

            boolean result = getGamePlayer().shoot(GamePlayerShootEvent.ShootReason.SHOTGUN, arrow.getLocation(), v, event.getForce(), arrow);
            if (!result) return;
        }
    }

    @Override
    public void onDealDamage(GamePlayerPreDamageEvent event) {
        Entity entity = event.getDamageSource().getEntity();
        if (entity == null) return;

        if (entity.getScoreboardTags().contains(SHOTGUN_ARROW_TAG)) event.setAmount(event.getAmount() / 2);
    }
}
