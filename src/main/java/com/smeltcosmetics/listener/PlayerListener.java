package com.smeltcosmetics.listener;

import com.smeltcosmetics.SmeltCosmetics;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public final class PlayerListener implements Listener {

    private final SmeltCosmetics plugin;

    public PlayerListener(SmeltCosmetics plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String saved = plugin.getPlayerDataManager().getEquipped(player.getUniqueId());

        String helmetHatId = plugin.getHatManager().getHatIdFromItem(player.getInventory().getHelmet());
        if (helmetHatId == null && saved != null
                && plugin.getHatManager().getHat(saved) != null
                && plugin.getHatManager().owns(player, saved)) {
            // Возвращаем шапку после перезахода (слот головы пуст).
            plugin.getHatManager().equip(player, saved);
        }
        // Если шапка изъята, а игрок всё ещё в ней — снимаем.
        if (helmetHatId != null && saved == null) {
            plugin.getPlayerDataManager().setEquipped(player.getUniqueId(), helmetHatId);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.getAnimationManager().removeDisplay(player);
        plugin.getPlayerDataManager().handleQuit(player);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        // Оверлей не должен остаться «висеть»; после респавна он пересоздастся тикером.
        plugin.getAnimationManager().removeDisplay(event.getEntity());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        plugin.getAnimationManager().resetFlipbook(event.getPlayer().getUniqueId());
    }
}
