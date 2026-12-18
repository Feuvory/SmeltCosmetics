package com.smeltcosmetics;

import com.smeltcosmetics.animation.AnimationManager;
import com.smeltcosmetics.command.ScosCommand;
import com.smeltcosmetics.hat.HatManager;
import com.smeltcosmetics.listener.PlayerListener;
import com.smeltcosmetics.manager.PlayerDataManager;
import com.smeltcosmetics.pack.PackTemplateGenerator;
import com.smeltcosmetics.papi.SmeltExpansion;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class SmeltCosmetics extends JavaPlugin {

    private NamespacedKey hatIdKey;
    private NamespacedKey displayOwnerKey;

    private HatManager hatManager;
    private PlayerDataManager playerDataManager;
    private AnimationManager animationManager;
    private PackTemplateGenerator packTemplateGenerator;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResourceIfAbsent("cosmetics.yml");

        this.hatIdKey = new NamespacedKey(this, "hat_id");
        this.displayOwnerKey = new NamespacedKey(this, "display_owner");

        this.playerDataManager = new PlayerDataManager(this);
        this.playerDataManager.load();

        this.hatManager = new HatManager(this);
        this.hatManager.loadHats();

        this.animationManager = new AnimationManager(this);
        this.animationManager.start();

        this.packTemplateGenerator = new PackTemplateGenerator(this);

        PluginCommand command = getCommand("scos");
        if (command != null) {
            ScosCommand executor = new ScosCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

        long autosave = getConfig().getLong("settings.autosave-interval-ticks", 6000L);
        getServer().getScheduler().runTaskTimer(this,
                () -> playerDataManager.saveIfDirty(), autosave, autosave);

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new SmeltExpansion(this).register();
            getLogger().info("PlaceholderAPI hooked.");
        } else {
            getLogger().warning("PlaceholderAPI not found — placeholders disabled.");
        }

        getLogger().info("SmeltCosmetics enabled. Hats loaded: " + hatManager.getHats().size());
    }

    @Override
    public void onDisable() {
        if (animationManager != null) {
            animationManager.shutdown();
        }
        if (playerDataManager != null) {
            playerDataManager.saveBlocking();
        }
    }

    public void reloadAll() {
        reloadConfig();
        hatManager.loadHats();
    }

    private void saveResourceIfAbsent(String name) {
        if (!new java.io.File(getDataFolder(), name).exists()) {
            saveResource(name, false);
        }
    }

    public NamespacedKey getHatIdKey() {
        return hatIdKey;
    }

    public NamespacedKey getDisplayOwnerKey() {
        return displayOwnerKey;
    }

    public HatManager getHatManager() {
        return hatManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public AnimationManager getAnimationManager() {
        return animationManager;
    }

    public PackTemplateGenerator getPackTemplateGenerator() {
        return packTemplateGenerator;
    }
}
