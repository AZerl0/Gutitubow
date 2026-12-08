package com.azerl0.gutitubow.ability.abilities;

import com.azerl0.gutitubow.ability.Ability;
import com.azerl0.gutitubow.ability.AbilityContext;
import com.azerl0.gutitubow.ability.AbilityType;
import com.azerl0.gutitubow.damage.GutitubowDamageType;
import com.azerl0.gutitubow.event.gameplayer.GamePlayerPreDamageEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;


public class EscapeAbility extends Ability {
    private boolean isEscaping = false;
    private final int ESCAPE_FINISH_GRACE = 10;
    private int escapeFinishGraceTick = 0;

    public EscapeAbility(AbilityContext context) {
        super(context);
    }

    @Override
    public @NotNull AbilityType getType() {
        return AbilityType.ESCAPE;
    }

    @Override
    protected void onInit(Player player) {
        resetEscape();
    }

    @Override
    protected void onReset() {
        resetEscape();
    }

    @Override
    public void onDamage(GamePlayerPreDamageEvent event) {
        Player player = getPlayer();
        if (player == null) return;
        GutitubowDamageType type = event.getDamageSource().getDamageType();
        if (!(type == GutitubowDamageType.ARROW_SHOT ||
                type == GutitubowDamageType.BOMB_BLAST ||
                type == GutitubowDamageType.RICOCHET_BLAST)) return;
        if (!player.isSneaking()) return;
        if (isErasing()) {
            onErasureEffect();
            return;
        }
        escape();

    }

    @Override
    protected void onTick() {
        if (isEscaping) {
            Player player = getPlayer();
            if (player == null) return;

            if (escapeFinishGraceTick > 0) {
                escapeFinishGraceTick--;
                player.setGliding(true);
            } else {

                if (!player.isGliding()) {
                    resetEscape();
                }
            }
        }
    }

    private void escape() {
        Player player = getPlayer();
        if (player == null) return;

        isEscaping = true;
        escapeFinishGraceTick = ESCAPE_FINISH_GRACE;
        Location location = player.getLocation();
        World world = player.getWorld();

        ItemStack elytra = ItemStack.of(Material.ELYTRA);
        ItemMeta meta = elytra.getItemMeta();
        meta.addEnchant(Enchantment.BINDING_CURSE, 1, true);
        meta.setUnbreakable(true);
        elytra.setItemMeta(meta);
        player.getInventory().setChestplate(elytra);

        player.setVelocity(new Vector(0.0, 4.0, 0.0));

        Title title = Title.title(
                Component.text("⚠").color(NamedTextColor.YELLOW)
                        .append(Component.text(" 緊急脱出 ").color(NamedTextColor.RED)
                                .append(Component.text("⚠").color(NamedTextColor.YELLOW)
                                )),
                Component.empty(),
                Title.Times.times(
                        java.time.Duration.ofMillis(100),
                        java.time.Duration.ofSeconds(1),
                        java.time.Duration.ofMillis(500)
                )
        );
        player.showTitle(title);
        world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.0f);
        world.playSound(player, Sound.ENTITY_GENERIC_EXPLODE, 0.8f, 1.0f);

        world.spawnParticle(
                Particle.EXPLOSION,
                location,
                1
        );
    }


    private void resetEscape() {
        isEscaping = false;

        Player player = getPlayer();
        if (player == null) return;

        player.getInventory().setChestplate(ItemStack.of(Material.AIR));
    }
}
