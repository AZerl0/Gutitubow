package com.azerl0.gutitubow.gui.guis;

import com.azerl0.gutitubow.data.item.GutitubowItem;
import com.azerl0.gutitubow.game.setting.HealthController;
import com.azerl0.gutitubow.gui.AbstractGUI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;
import java.util.UUID;

public class HealthControllerGUI extends AbstractGUI {
    private final HealthController healthController;

    public HealthControllerGUI(HealthController healthController) {
        super(54, Component.text("体力設定"));
        this.healthController = healthController;
        updateGUI();
    }

    @Override
    public void updateGUI() {
        clear();
        updateDefaultHealthButton();
        updateBedrockHealthButton();
        for (int i = 2; i < 9; i++) {
            addButton(i, GutitubowItem.INVALID_SLOT_BLACK, _ -> {});
        }
        for (UUID uuid : healthController.healthOffsetMap().keySet()) {
            if (!hasEmptySlot()) return;
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) continue;
            addPlayerOffsetButton(player);
        }
        if (hasEmptySlot()) {
            ItemStack itemStack = ItemStack.of(Material.BIRCH_BUTTON);
            ItemMeta meta = itemStack.getItemMeta();
            meta.displayName(Component.text("[クリック] 体力のオフセットを追加するプレイヤーを追加").decoration(TextDecoration.ITALIC, false).color(NamedTextColor.WHITE));
            itemStack.setItemMeta(meta);
            addButton(getEmptySlot(), itemStack, event -> {
                if (!(event.getWhoClicked() instanceof Player clicker)) return;
                PlayerSelectorGUI playerSelectorGUI = new PlayerSelectorGUI(select -> {
                    if (!healthController.healthOffsetMap().containsKey(select.getUniqueId())) {
                        healthController.setPlayerOffset(select, 0.0);
                    }
                    updateGUI();
                    this.open(clicker);
                });
                playerSelectorGUI.open(clicker);
            });
        }
    }

    private void updateDefaultHealthButton() {
        ItemStack itemStack = getAbstractSimpleButtonItem(Material.APPLE, Component.text("デフォルトの体力"));
        double health = healthController.getDefaultHealth();
        ItemMeta meta = itemStack.getItemMeta();
        meta.lore(List.of(
                Component.text("§r§7現在の体力 - §c♥§7x" + (int) health / 2),
                Component.text("§r§7[左クリック] デフォルトの体力を §c♥§7x1 増やす"),
                Component.text("§r§7[右クリック] デフォルトの体力を §c♥§7x1 減らす")
        ));
        itemStack.setAmount((int) health / 2);
        itemStack.setItemMeta(meta);

        addButton(0, itemStack, this::clickDefaultHealthButton);
    }

    private void clickDefaultHealthButton(InventoryClickEvent event) {
        double currentHealth = healthController.getDefaultHealth();
        double add = event.getClick() == ClickType.LEFT ? 2 : -2;
        double newHealth = Math.max(2, currentHealth + add);
        healthController.setDefaultHealth(newHealth);
        updateDefaultHealthButton();
    }

    private void updateBedrockHealthButton() {
        ItemStack itemStack = getAbstractSimpleButtonItem(Material.BEDROCK, Component.text("統合版の追加の体力"));
        double health = healthController.getBedrockOffset();
        ItemMeta meta = itemStack.getItemMeta();
        meta.lore(List.of(
                Component.text("§r§7現在の体力 - §c♥§7x" + (int) health / 2),
                Component.text("§r§7[左クリック] 統合版の追加の体力を §c♥§7x1 増やす"),
                Component.text("§r§7[右クリック] 統合版の追加の体力を §c♥§7x1 減らす")
        ));
        itemStack.setAmount(Math.max((int) health / 2, 1));
        itemStack.setItemMeta(meta);

        addButton(1, itemStack, this::clickBedrockHealthButton);
    }

    private void clickBedrockHealthButton(InventoryClickEvent event) {
        double currentHealth = healthController.getBedrockOffset();
        double add = event.getClick() == ClickType.LEFT ? 2 : -2;
        double newHealth = currentHealth + add;
        healthController.setBedrockOffset(newHealth);
        updateBedrockHealthButton();
    }

    private void addPlayerOffsetButton(Player player) {
        ItemStack itemStack = ItemStack.of(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) itemStack.getItemMeta();
        meta.setOwningPlayer(player);
        meta.displayName(player.displayName().append(Component.text("の追加の体力").color(NamedTextColor.WHITE).decoration(TextDecoration.ITALIC, false)));
        double health = healthController.getHealthOffset(player);
        meta.lore(List.of(
                Component.text("§r§7現在の追加の体力 - §c♥§7x" + (int) health / 2),
                Component.text("§r§7[左クリック] このプレイヤーの追加の体力を §c♥§7x1 増やす"),
                Component.text("§r§7[右クリック] このプレイヤーの追加の体力を §c♥§7x1 減らす"),
                Component.text("§r§7[SHIFT+クリック] このプレイヤーの追加の体力を削除")
        ));
        itemStack.setItemMeta(meta);
        addButton(getEmptySlot(), itemStack, event -> clickPlayerOffsetButton(event, player));
    }

    private void clickPlayerOffsetButton(InventoryClickEvent event, Player player) {
        if (event.getClick().isShiftClick()) {
            healthController.resetPlayerOffset(player);
            updateGUI();
        } else {
            double currentHealth = healthController.getHealthOffset(player);
            double add = event.getClick() == ClickType.LEFT ? 2 : -2;
            double newHealth = currentHealth + add;

            healthController.setPlayerOffset(player, newHealth);
            updateGUI();
        }
    }
}
