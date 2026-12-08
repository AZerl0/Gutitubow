package com.azerl0.gutitubow.damage;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DamageSource {
    private final GutitubowDamageType damageType;
    private final Player directPlayer;
    private final Entity entity;
    private final @Nullable Location damageLocation;
    private final double distance;

    public DamageSource(final @NotNull GutitubowDamageType damageType, Player directPlayer, Entity entity, @Nullable Location damageLocation, double distance) {
        this.damageType = damageType;
        this.directPlayer = directPlayer;
        this.entity = entity;
        this.damageLocation = damageLocation;
        this.distance = distance;
    }

    public static class DamageSourceBuilder {
        private final GutitubowDamageType damageType;
        private Player directPlayer;
        private Entity entity;
        private Location damageLocation;
        private double distance;

        public DamageSourceBuilder(@NotNull GutitubowDamageType damageType) {
            this.damageType = damageType;
        }

        public DamageSourceBuilder directPlayer(@Nullable final Player directPlayer) {
            this.directPlayer = directPlayer;
            return this;
        }

        public DamageSourceBuilder entity(@Nullable final Entity entity) {
            this.entity = entity;
            return this;
        }

        public DamageSourceBuilder damageLocation(final Location damageLocation) {
            this.damageLocation = damageLocation;
            return this;
        }

        public DamageSourceBuilder distance(final double distance) {
            this.distance = distance;
            return this;
        }

        public DamageSource build() {
            return new DamageSource(damageType, directPlayer, entity, damageLocation, distance);
        }

    }

    public static DamageSourceBuilder builder(GutitubowDamageType damageType) {
        return new DamageSourceBuilder(damageType);
    }

    public @NotNull GutitubowDamageType getDamageType() {
        return damageType;
    }

    public @Nullable Location getDamageLocation() {
        return damageLocation;
    }

    public double getDistance() {
        return distance;
    }

    public @Nullable Player getDirectPlayer() {
        return directPlayer;
    }

    public @Nullable Entity getEntity() {
        return entity;
    }
}
