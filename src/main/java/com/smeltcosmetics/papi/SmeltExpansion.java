package com.smeltcosmetics.papi;

import com.smeltcosmetics.SmeltCosmetics;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Плейсхолдеры:
 *  %smeltcosmetics_hat%           — id надетой шапки или none
 *  %smeltcosmetics_hat_name%      — название надетой шапки
 *  %smeltcosmetics_has_<id>%      — true/false
 *  %smeltcosmetics_wearing_<id>%  — true/false
 */
public final class SmeltExpansion extends PlaceholderExpansion {

    private final SmeltCosmetics plugin;

    public SmeltExpansion(SmeltCosmetics plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "smeltcosmetics";
    }

    @Override
    public @NotNull String getAuthor() {
        return "SmeltCosmetics";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) {
            return "none";
        }
        String equippedId = plugin.getHatManager().getHatIdFromItem(player.getInventory().getHelmet());

        if (params.equalsIgnoreCase("hat")) {
            return equippedId == null ? "none" : equippedId;
        }
        if (params.equalsIgnoreCase("hat_name")) {
            if (equippedId == null) {
                return "none";
            }
            var hat = plugin.getHatManager().getHat(equippedId);
            return hat == null ? "none"
                    : net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
                            .plainText().serialize(plugin.getHatManager().colorize(hat.getName()));
        }
        if (params.regionMatches(true, 0, "has_", 0, 4)) {
            String id = params.substring(4);
            return String.valueOf(plugin.getHatManager().owns(player, id));
        }
        if (params.regionMatches(true, 0, "wearing_", 0, 8)) {
            String id = params.substring(8);
            return String.valueOf(id.equalsIgnoreCase(equippedId == null ? "" : equippedId));
        }
        return null;
    }
}
