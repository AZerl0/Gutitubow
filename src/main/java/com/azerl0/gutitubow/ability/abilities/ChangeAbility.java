package com.azerl0.gutitubow.ability.abilities;

import com.azerl0.gutitubow.ability.*;
import com.azerl0.gutitubow.data.item.GutitubowItem;
import com.azerl0.gutitubow.event.ability.copy.UseCopiedAbilityEvent;
import com.azerl0.gutitubow.event.entity.mannequin.MannequinGameDamageEvent;
import com.azerl0.gutitubow.event.gameevent.control.AdvanceProjectileSetControlEvent;
import com.azerl0.gutitubow.event.gameplayer.*;
import com.azerl0.gutitubow.event.gutitubowentity.GutitubowEntityRemoveEvent;
import com.azerl0.gutitubow.event.gutitubowentity.shield.ShieldBreakEvent;
import com.azerl0.gutitubow.event.gutitubowentity.shield.ShieldLowerEvent;
import com.azerl0.gutitubow.event.gutitubowentity.shield.ShieldRaiseEvent;
import com.azerl0.gutitubow.event.gutitubowentity.shield.ShieldRaisingEvent;
import com.azerl0.gutitubow.util.AdvancementUtil;
import com.azerl0.gutitubow.util.ItemUtil;
import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import io.papermc.paper.event.entity.EntityLandEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class ChangeAbility extends Ability {
    private @Nullable Ability currentAbility;
    private BukkitTask changeAbilityTask;

    public ChangeAbility(AbilityContext context) {
        super(context);
    }

    @Override
    public @NotNull AbilityType getType() {
        return AbilityType.CHANGE;
    }

    @Override
    protected void onInit(Player player) {

        changeAbilityTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (player.getGameMode() != GameMode.SPECTATOR) changeAbility();
            }
        }.runTaskTimer(context.gutitubow(), 3 * 20L, 60 * 20L);

    }

    @Override
    protected void onReset() {
        if (currentAbility != null) currentAbility.reset();
        changeAbilityTask.cancel();
        Player player = getPlayer();
        if (player == null) return;
        player.getInventory().setItem(13, GutitubowItem.INVALID_SLOT_BLACK);
    }

    private void changeAbility() {
        Player player = getPlayer();
        if (player == null) return;

        if (currentAbility != null) currentAbility.reset();
        Set<AbilityType> disabledAbilities = new HashSet<>(context.game().getGameSetting().getDisabledAbilities());
        disabledAbilities.add(AbilityType.CHANGE);
        AbilitySelector abilitySelector = new AbilitySelector(disabledAbilities);
        AbilityType nextAbilityType = abilitySelector.nextAbility();

        if (currentAbility != null && currentAbility.getType() == nextAbilityType) AdvancementUtil.grantAdvancement(player, "gutitubow:ability/extend/change_same_ability");
        ItemStack displayItem = nextAbilityType.getDisplayItem(player);
        ItemUtil.setCantMove(displayItem, true);
        ItemUtil.setCantDrop(displayItem, true);
        player.getInventory().setItem(22, displayItem);

        currentAbility = context.getAbilityManager().createAbility(nextAbilityType);
        currentAbility.init(player);

        Title title = Title.title(
                Component.empty(),
                Component.text("♻ 「").append(nextAbilityType.getName().append(Component.text("」に変化した ♻"))).color(NamedTextColor.LIGHT_PURPLE),
                Title.Times.times(
                        java.time.Duration.ofMillis(100),
                        java.time.Duration.ofSeconds(1),
                        java.time.Duration.ofMillis(500)
                )
        );
        player.showTitle(title);
        World world = player.getWorld();
        Location location = player.getLocation();
        world.playSound(location, Sound.BLOCK_BREWING_STAND_BREW, 1.0f, 1.0f);
        Random random = new Random();
        for (int i = 0; i < 15; i++) {
            world.spawnParticle(
                    Particle.ENTITY_EFFECT,
                    location,
                    1,
                    0.75, 0.75, 0.75,
                    0,
                    Color.fromRGB(random.nextInt(0, 16777216))
            );
        }
    }

    @Override
    protected void onTick() {
        if (currentAbility != null) currentAbility.tick();
    }

    @Override
    public void onArrowHit(ProjectileHitEvent event) {
        if (currentAbility != null) currentAbility.onArrowHit(event);
    }

    @Override
    public void onAnyProjectileHit(ProjectileHitEvent event) {
        if (currentAbility != null) currentAbility.onAnyProjectileHit(event);
    }

    @Override
    public void onLeftClick(PlayerFixLeftClickEvent event) {
        if (currentAbility != null) currentAbility.onLeftClick(event);
    }

    @Override
    public void onPlayerRightClickBow(PlayerInteractEvent event) {
        if (currentAbility != null) currentAbility.onPlayerRightClickBow(event);
    }

    @Override
    public void onPlayerLeftClickBow(PlayerInteractEvent event) {
        if (currentAbility != null) currentAbility.onPlayerLeftClickBow(event);
    }

    @Override
    public void onMove(PlayerMoveEvent event) {
        if (currentAbility != null) currentAbility.onMove(event);
    }

    @Override
    public void onSneaking(GamePlayerSneakingEvent event) {
        if (currentAbility != null) currentAbility.onSneaking(event);
    }

    @Override
    public void onToggleSneak(PlayerToggleSneakEvent event) {
        if (currentAbility != null) currentAbility.onToggleSneak(event);
    }

    @Override
    public void onToggleSprint(PlayerToggleSprintEvent event) {
        if (currentAbility != null) currentAbility.onToggleSprint(event);
    }

    @Override
    public void onToggleFlight(PlayerToggleFlightEvent event) {
        if (currentAbility != null) currentAbility.onToggleFlight(event);
    }

    @Override
    public void onJump(PlayerJumpEvent event) {
        if (currentAbility != null) currentAbility.onJump(event);
    }

    @Override
    public void onPressJumpKey(PlayerInputEvent event) {
        if (currentAbility != null) currentAbility.onPressJumpKey(event);
    }

    @Override
    public void onInteract(PlayerInteractEvent event) {
        if (currentAbility != null) currentAbility.onInteract(event);
    }

    @Override
    public void onAttack(EntityDamageByEntityEvent event) {
        if (currentAbility != null) currentAbility.onAttack(event);
    }

    @Override
    public void onAnyPlayerDamage(GamePlayerPreDamageEvent event) {
        if (currentAbility != null) currentAbility.onAnyPlayerDamage(event);
    }

    @Override
    public void onDamage(GamePlayerPreDamageEvent event) {
        if (currentAbility != null) currentAbility.onDamage(event);
    }

    @Override
    public void onDealDamage(GamePlayerPreDamageEvent event) {
        if (currentAbility != null) currentAbility.onDealDamage(event);
    }

    @Override
    public void onKill(GamePlayerKillEvent event) {
        if (currentAbility != null) currentAbility.onKill(event);
    }

    @Override
    public void onDeath(GamePlayerDeathEvent event) {
        if (currentAbility != null) currentAbility.onDeath(event);
    }

    @Override
    public void onClick(InventoryClickEvent event) {
        if (currentAbility != null) currentAbility.onClick(event);
    }

    @Override
    public void onWin(GamePlayerWinEvent event) {
        if (currentAbility != null) currentAbility.onWin(event);
    }

    @Override
    public void onShieldRaise(ShieldRaiseEvent event) {
        if (currentAbility != null) currentAbility.onShieldRaise(event);
    }

    @Override
    public void onShieldRaising(ShieldRaisingEvent event) {
        if (currentAbility != null) currentAbility.onShieldRaising(event);
    }

    @Override
    public void onShieldLower(ShieldLowerEvent event) {
        if (currentAbility != null) currentAbility.onShieldLower(event);
    }

    @Override
    public void onShieldBreak(ShieldBreakEvent event) {
        if (currentAbility != null) currentAbility.onShieldBreak(event);
    }

    @Override
    public void onUseCopiedAbility(UseCopiedAbilityEvent event) {
        if (currentAbility != null) currentAbility.onUseCopiedAbility(event);
    }

    @Override
    public void onSwapItem(PlayerSwapHandItemsEvent event) {
        if (currentAbility != null) currentAbility.onSwapItem(event);
    }

    @Override
    public void onAbilityErasure(GamePlayerOnAbilityErasureEvent event) {
        if (currentAbility != null) currentAbility.onAbilityErasure(event);
    }

    @Override
    public void onGutitubowEntityRemove(GutitubowEntityRemoveEvent event) {
        if (currentAbility != null) currentAbility.onGutitubowEntityRemove(event);
    }

    @Override
    public void onGamePlayerShoot(GamePlayerShootEvent event) {
        if (currentAbility != null) currentAbility.onGamePlayerShoot(event);
    }

    @Override
    public void onAdvanceProjectileSetControl(AdvanceProjectileSetControlEvent event) {
        if (currentAbility != null) currentAbility.onAdvanceProjectileSetControl(event);
    }

    @Override
    public void onAnyMannequinGameDamage(MannequinGameDamageEvent event) {
        if (currentAbility != null) currentAbility.onAnyMannequinGameDamage(event);
    }

    @Override
    public void onLand(EntityLandEvent event) {
        if (currentAbility != null) currentAbility.onLand(event);
    }
}
