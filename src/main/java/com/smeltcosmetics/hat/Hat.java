package com.smeltcosmetics.hat;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;

import java.util.List;
import java.util.Locale;

public final class Hat {

    public enum DisplayType { BOB, SPIN, PULSE }

    private final String id;
    private final String name;
    private final Material material;
    private final NamespacedKey itemModel;
    private final List<NamespacedKey> frames;
    private final int frameInterval;
    private final boolean flipbook;
    private final boolean displayMode;
    private final DisplayType displayType;

    public Hat(String id, String name, Material material, NamespacedKey itemModel,
               List<NamespacedKey> frames, int frameInterval,
               boolean flipbook, boolean displayMode, String displayType) {
        this.id = id;
        this.name = name;
        this.material = material;
        this.itemModel = itemModel;
        this.frames = frames;
        this.frameInterval = Math.max(1, frameInterval);
        this.flipbook = flipbook && !frames.isEmpty();
        this.displayMode = displayMode;
        this.displayType = parseDisplayType(displayType);
    }

    private static DisplayType parseDisplayType(String raw) {
        if (raw == null) {
            return DisplayType.BOB;
        }
        try {
            return DisplayType.valueOf(raw.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return DisplayType.BOB;
        }
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Material getMaterial() {
        return material;
    }

    /** Статичная модель — также первый кадр, если flipbook выключен. */
    public NamespacedKey getItemModel() {
        return itemModel;
    }

    public List<NamespacedKey> getFrames() {
        return frames;
    }

    public int getFrameInterval() {
        return frameInterval;
    }

    public boolean isFlipbook() {
        return flipbook;
    }

    public boolean isDisplayMode() {
        return displayMode;
    }

    public DisplayType getDisplayType() {
        return displayType;
    }

    /** Модель, которую нужно показать в данном кадре flipbook. */
    public NamespacedKey modelForFrame(int frameIndex) {
        if (!flipbook) {
            return itemModel;
        }
        return frames.get(Math.floorMod(frameIndex, frames.size()));
    }
}
