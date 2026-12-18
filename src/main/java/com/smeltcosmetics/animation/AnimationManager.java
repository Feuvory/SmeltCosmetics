package com.smeltcosmetics.animation;

import com.smeltcosmetics.SmeltCosmetics;
import com.smeltcosmetics.hat.Hat;
import org.bukkit.Location;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Единый тикающий менеджер:
 *  - flipbook: смена item_model по кадрам;
 *  - ItemDisplay-оверлей: bob / spin / pulse над головой.
 */
public final class AnimationManager {

    private static final float DISPLAY_SCALE = 0.6f;
    private static final double BASE_HEIGHT = 2.45;

    private final SmeltCosmetics plugin;
    private final Map<UUID, ItemDisplay> displays = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> flipTicks = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> lastFrame = new ConcurrentHashMap<>();
    private BukkitTask task;

    public AnimationManager(SmeltCosmetics plugin) {
        this.plugin = plugin;
    }

    public void start() {
        task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 1L, 1L);
    }

    public void shutdown() {
        if (task != null) {
            task.cancel();
        }
        for (ItemDisplay display : displays.values()) {
            if (display.isValid()) {
                display.remove();
            }
        }
        displays.clear();
        flipTicks.clear();
        lastFrame.clear();
    }

    public void resetFlipbook(UUID uuid) {
        flipTicks.remove(uuid);
        lastFrame.remove(uuid);
    }

    /** Удалить оверлей игрока (выход/смерть/снятие шапки). */
    public void removeDisplay(Player player) {
        ItemDisplay display = displays.remove(player.getUniqueId());
        if (display != null && display.isValid()) {
            display.remove();
        }
    }

    private void tick() {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            Hat hat = plugin.getHatManager().getEquippedHat(player);
            if (hat == null) {
                lastFrame.remove(player.getUniqueId());
                removeDisplay(player);
                continue;
            }
            tickFlipbook(player, hat);
            tickDisplay(player, hat);
        }
        cleanupStaleDisplays();
    }

    // ── Flipbook ─────────────────────────────────────────────

    private void tickFlipbook(Player player, Hat hat) {
        if (!hat.isFlipbook()) {
            return;
        }
        UUID uuid = player.getUniqueId();
        int tick = flipTicks.merge(uuid, 1, Integer::sum);
        if (tick % hat.getFrameInterval() != 0) {
            return;
        }
        int frame = tick / hat.getFrameInterval();
        if (lastFrame.getOrDefault(uuid, -1) == frame) {
            return;
        }
        lastFrame.put(uuid, frame);
        plugin.getHatManager().applyFrame(player, hat.modelForFrame(frame));
    }

    // ── ItemDisplay-оверлей ──────────────────────────────────

    private void tickDisplay(Player player, Hat hat) {
        if (!hat.isDisplayMode()) {
            removeDisplay(player);
            return;
        }
        UUID uuid = player.getUniqueId();
        ItemDisplay display = displays.get(uuid);
        if (display == null || !display.isValid()) {
            display = spawnDisplay(player, hat);
            if (display == null) {
                return;
            }
        }
        updateTransform(player, display, hat, flipTicks.getOrDefault(uuid, 0));
    }

    private ItemDisplay spawnDisplay(Player player, Hat hat) {
        Location loc = player.getLocation();
        ItemDisplay display = player.getWorld().spawn(loc, ItemDisplay.class);
        ItemStack view = plugin.getHatManager().buildHatItem(hat);
        display.setItemStack(view);
        display.setPersistent(false);
        display.setInvulnerable(true);
        display.setGravity(false);
        display.setSilent(true);
        display.setViewRange(48.0f);
        display.getPersistentDataContainer().set(
                plugin.getDisplayOwnerKey(), PersistentDataType.STRING, player.getUniqueId().toString());
        displays.put(player.getUniqueId(), display);
        return display;
    }

    private void updateTransform(Player owner, ItemDisplay display, Hat hat, int tick) {
        float t = tick;
        Vector3f translation;
        Quaternionf leftRotation;
        Vector3f scale = new Vector3f(DISPLAY_SCALE);

        switch (hat.getDisplayType()) {
            case SPIN -> {
                translation = new Vector3f(0f, (float) BASE_HEIGHT, 0f);
                leftRotation = new Quaternionf().rotateY(t * 0.08f);
            }
            case PULSE -> {
                translation = new Vector3f(0f, (float) BASE_HEIGHT, 0f);
                leftRotation = new Quaternionf().rotateY(t * 0.03f);
                float k = 1.0f + 0.15f * (float) Math.sin(t * 0.2f);
                scale.mul(k);
            }
            default -> { // BOB
                float bob = 0.08f * (float) Math.sin(t * 0.12f);
                translation = new Vector3f(0f, (float) BASE_HEIGHT + bob, 0f);
                leftRotation = new Quaternionf().rotateY(t * 0.02f);
            }
        }

        display.setTransformation(new Transformation(translation, leftRotation, scale, new Quaternionf()));
        display.teleport(owner.getLocation());
    }

    /** Подстраховка: удалить мёртвые дисплеи из карты. */
    private void cleanupStaleDisplays() {
        Iterator<Map.Entry<UUID, ItemDisplay>> it = displays.entrySet().iterator();
        while (it.hasNext()) {
            if (!it.next().getValue().isValid()) {
                it.remove();
            }
        }
    }
}
