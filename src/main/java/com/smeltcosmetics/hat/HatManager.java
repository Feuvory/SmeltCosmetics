package com.smeltcosmetics.hat;

import com.smeltcosmetics.SmeltCosmetics;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public final class HatManager {

    private final SmeltCosmetics plugin;
    private final Map<String, Hat> hats = new LinkedHashMap<>();
    private FileConfiguration cosmeticsConfig;

    public HatManager(SmeltCosmetics plugin) {
        this.plugin = plugin;
    }

    public void loadHats() {
        File file = new File(plugin.getDataFolder(), "cosmetics.yml");
        if (!file.exists()) {
            plugin.saveResource("cosmetics.yml", false);
        }
        cosmeticsConfig = YamlConfiguration.loadConfiguration(file);
        hats.clear();

        ConfigurationSection section = cosmeticsConfig.getConfigurationSection("hats");
        if (section == null) {
            plugin.getLogger().warning("cosmetics.yml: секция 'hats' не найдена.");
            return;
        }

        for (String id : section.getKeys(false)) {
            ConfigurationSection hatSection = section.getConfigurationSection(id);
            if (hatSection == null) {
                continue;
            }
            try {
                hats.put(id.toLowerCase(Locale.ROOT), parseHat(id.toLowerCase(Locale.ROOT), hatSection));
            } catch (Exception e) {
                plugin.getLogger().warning("cosmetics.yml: ошибка в шапке '" + id + "': " + e.getMessage());
            }
        }
        plugin.getLogger().info("Загружено шапок: " + hats.size());
    }

    private Hat parseHat(String id, ConfigurationSection s) {
        String name = s.getString("name", id);
        Material material = Material.matchMaterial(s.getString("material", "PAPER"));
        if (material == null) {
            throw new IllegalArgumentException("неизвестный material: " + s.getString("material"));
        }

        NamespacedKey itemModel = parseKey(s.getString("item-model"), "item-model");
        List<NamespacedKey> frames = s.getStringList("frames").stream()
                .map(str -> parseKey(str, "frames"))
                .collect(Collectors.toList());
        int interval = s.getInt("frame-interval", 10);

        ConfigurationSection anim = s.getConfigurationSection("animation");
        boolean flipbook = anim != null && anim.getBoolean("flipbook", false);
        boolean displayMode = anim != null && anim.getBoolean("display-mode", false);
        String displayType = anim != null ? anim.getString("display-type", "bob") : "bob";

        return new Hat(id, name, material, itemModel, frames, interval, flipbook, displayMode, displayType);
    }

    private NamespacedKey parseKey(String raw, String field) {
        if (raw == null) {
            throw new IllegalArgumentException("поле '" + field + "' обязательно");
        }
        NamespacedKey key = NamespacedKey.fromString(raw);
        if (key == null) {
            throw new IllegalArgumentException("некорректный NamespacedKey '" + raw + "' в поле '" + field + "'");
        }
        return key;
    }

    public Hat getHat(String id) {
        return id == null ? null : hats.get(id.toLowerCase(Locale.ROOT));
    }

    public Collection<Hat> getHats() {
        return Collections.unmodifiableCollection(hats.values());
    }

    /** Собирает предмет шапки с PDC-пометкой и item_model. */
    public ItemStack buildHatItem(Hat hat) {
        ItemStack item = new ItemStack(hat.getMaterial());
        ItemMeta meta = item.getItemMeta();
        meta.displayName(LegacyComponentSerializer.legacyAmpersand().deserialize(hat.getName()));
        meta.getPersistentDataContainer().set(plugin.getHatIdKey(), PersistentDataType.STRING, hat.getId());
        meta.setItemModel(hat.modelForFrame(0));
        meta.setMaxStackSize(1);
        item.setItemMeta(meta);
        return item;
    }

    /** Возвращает id шапки из PDC предмета, или null. */
    public String getHatIdFromItem(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().get(plugin.getHatIdKey(), PersistentDataType.STRING);
    }

    /** Шапка ли это (помеченный предмет). */
    public boolean isHatItem(ItemStack item) {
        return getHatIdFromItem(item) != null;
    }

    /**
     * Надевает шапку в слот головы. Проверка слота отсутствует:
     * если там был обычный шлем, он возвращается в инвентарь
     * (при нехватке места — дропается рядом с игроком).
     *
     * @return true при успехе
     */
    public boolean equip(Player player, String hatId) {
        Hat hat = getHat(hatId);
        if (hat == null) {
            return false;
        }
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet != null && !isHatItem(helmet)) {
            var leftover = player.getInventory().addItem(helmet);
            leftover.values().forEach(item ->
                    player.getWorld().dropItemNaturally(player.getLocation(), item));
        }
        player.getInventory().setHelmet(buildHatItem(hat));
        plugin.getPlayerDataManager().setEquipped(player.getUniqueId(), hat.getId());
        plugin.getAnimationManager().resetFlipbook(player.getUniqueId());
        return true;
    }

    /** Снимает шапку (если надета). */
    public void unequip(Player player) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet != null && isHatItem(helmet)) {
            player.getInventory().setHelmet(null);
        }
        plugin.getPlayerDataManager().setEquipped(player.getUniqueId(), null);
        plugin.getAnimationManager().resetFlipbook(player.getUniqueId());
    }

    /** Текущая надетая шапка игрока (по предмету в слоте головы). */
    public Hat getEquippedHat(Player player) {
        String id = getHatIdFromItem(player.getInventory().getHelmet());
        return id == null ? null : getHat(id);
    }

    /** Есть ли у игрока право/выдача на шапку. */
    public boolean owns(Player player, String hatId) {
        Hat hat = getHat(hatId);
        if (hat == null) {
            return false;
        }
        return plugin.getPlayerDataManager().getOwned(player.getUniqueId()).contains(hat.getId())
                || player.hasPermission("smeltcosmetics.hat." + hat.getId())
                || player.hasPermission("smeltcosmetics.hat.*");
    }

    /**
     * Применяет кадр flipbook к надетому предмету.
     * Важно: getHelmet() возвращает копию, поэтому предмет
     * обязательно записывается обратно в инвентарь.
     */
    public void applyFrame(Player player, NamespacedKey model) {
        ItemStack helmet = player.getInventory().getHelmet();
        if (helmet == null || !isHatItem(helmet)) {
            return;
        }
        ItemMeta meta = helmet.getItemMeta();
        meta.setItemModel(model);
        helmet.setItemMeta(meta);
        player.getInventory().setHelmet(helmet);
    }

    public Component colorize(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }

    public void sendMessage(Player player, String key, Map<String, String> placeholders) {
        String raw = plugin.getConfig().getString("settings.messages." + key, key);
        String prefix = plugin.getConfig().getString("settings.messages.prefix", "");
        String combined = prefix + raw;
        for (Map.Entry<String, String> e : placeholders.entrySet()) {
            combined = combined.replace("%" + e.getKey() + "%", e.getValue());
        }
        player.sendMessage(colorize(combined));
    }

    public void sendMessage(Player player, String key) {
        sendMessage(player, key, Map.of());
    }

    public Player resolvePlayer(String name) {
        return Bukkit.getPlayerExact(name);
    }
}
