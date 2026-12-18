package com.smeltcosmetics.manager;

import com.smeltcosmetics.SmeltCosmetics;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Простое YAML-хранилище данных игроков (players.yml) с асинхронным сохранением.
 * В памяти — ConcurrentHashMap; запись в файл выполняется в асинхронном потоке.
 */
public final class PlayerDataManager {

    private final SmeltCosmetics plugin;
    private final File file;

    private final Map<UUID, Set<String>> owned = new ConcurrentHashMap<>();
    private final Map<UUID, String> equipped = new ConcurrentHashMap<>();

    private volatile boolean dirty = false;
    private volatile boolean saving = false;

    public PlayerDataManager(SmeltCosmetics plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "players.yml");
    }

    public void load() {
        owned.clear();
        equipped.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        var section = yaml.getConfigurationSection("players");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            UUID uuid;
            try {
                uuid = UUID.fromString(key);
            } catch (IllegalArgumentException e) {
                continue;
            }
            owned.put(uuid, ConcurrentHashMap.newKeySet());
            owned.get(uuid).addAll(section.getStringList(key + ".owned"));
            String eq = section.getString(key + ".equipped");
            if (eq != null && !eq.isEmpty()) {
                equipped.put(uuid, eq);
            }
        }
    }

    // ── Доступ к данным ──────────────────────────────────────

    public Set<String> getOwned(UUID uuid) {
        return owned.computeIfAbsent(uuid, k -> ConcurrentHashMap.newKeySet());
    }

    public String getEquipped(UUID uuid) {
        return equipped.get(uuid);
    }

    public void setEquipped(UUID uuid, String hatId) {
        if (hatId == null) {
            equipped.remove(uuid);
        } else {
            equipped.put(uuid, hatId);
        }
        markDirty();
    }

    public void give(UUID uuid, String hatId) {
        getOwned(uuid).add(hatId);
        markDirty();
    }

    public void take(UUID uuid, String hatId) {
        getOwned(uuid).remove(hatId);
        if (hatId.equalsIgnoreCase(equipped.getOrDefault(uuid, ""))) {
            equipped.remove(uuid);
        }
        markDirty();
    }

    // ── Сохранение ───────────────────────────────────────────

    private void markDirty() {
        dirty = true;
    }

    /** Плановое сохранение (вызывается из таймера на главном потоке). */
    public void saveIfDirty() {
        if (!dirty) {
            return;
        }
        YamlConfiguration snapshot = snapshot();
        dirty = false;
        runAsyncSave(snapshot);
    }

    /** Синхронное сохранение при выключении плагина. */
    public void saveBlocking() {
        YamlConfiguration snapshot = snapshot();
        dirty = false;
        write(snapshot);
    }

    /** Снимок данных в YamlConfiguration (потокобезопасно по отношению к картам). */
    private YamlConfiguration snapshot() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<UUID, Set<String>> entry : owned.entrySet()) {
            String base = "players." + entry.getKey();
            yaml.set(base + ".owned", new HashSet<>(entry.getValue()));
            String eq = equipped.get(entry.getKey());
            if (eq != null) {
                yaml.set(base + ".equipped", eq);
            }
        }
        return yaml;
    }

    private void runAsyncSave(YamlConfiguration snapshot) {
        if (saving) {
            return; // не копим очередь записей
        }
        saving = true;
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            try {
                write(snapshot);
            } finally {
                saving = false;
            }
        });
    }

    private void write(YamlConfiguration yaml) {
        try {
            yaml.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Не удалось сохранить players.yml: " + e.getMessage());
        }
    }

    /** Сохранить данные одного игрока при выходе. */
    public void handleQuit(Player player) {
        // Данные уже в памяти — просто помечаем на сохранение.
        markDirty();
        saveIfDirty();
    }
}
