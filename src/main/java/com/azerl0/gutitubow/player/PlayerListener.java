package com.azerl0.gutitubow.player;

import com.azerl0.gutitubow.util.PlayerUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (PlayerUtil.isBedrockPlayer(player)) {
            PlayerUtil.addBedrockPlayer(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (PlayerUtil.isBedrockPlayer(player)) {
            PlayerUtil.removeBedrockPlayer(player);
        }
    }
}
