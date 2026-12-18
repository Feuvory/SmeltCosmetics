package com.smeltcosmetics.pack;

import com.smeltcosmetics.SmeltCosmetics;
import com.smeltcosmetics.hat.Hat;
import org.bukkit.NamespacedKey;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Создаёт шаблон ресурспака в plugins/SmeltCosmetics/pack-template/:
 *   pack.mcmeta
 *   assets/smeltcosmetics/items/<id>.json        — item model definition (1.21.4+)
 *   assets/smeltcosmetics/models/item/<id>.json  — сюда кладутся Blockbench-экспорты
 *   assets/smeltcosmetics/textures/item/<id>.png — заглушки, заменить своими текстурами
 */
public final class PackTemplateGenerator {

    /** 16x16 плейсхолдер-текстура (одноцветный PNG). */
    private static final String PLACEHOLDER_PNG_BASE64 =
            "iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAYAAAAf8/9hAAAAGklEQVR4nGM4YXPnPyWYYdSAUQNGDRguBgAAsPzfH3qvxQ8AAAAASUVORK5CYII=";

    private final SmeltCosmetics plugin;

    public PackTemplateGenerator(SmeltCosmetics plugin) {
        this.plugin = plugin;
    }

    public String generate() {
        Path base = plugin.getDataFolder().toPath().resolve("pack-template");
        int packFormat = plugin.getConfig().getInt("pack.format", 46);
        String description = plugin.getConfig().getString("pack.description", "SmeltCosmetics hats");

        try {
            Files.createDirectories(base.resolve("assets/smeltcosmetics/items"));
            Files.createDirectories(base.resolve("assets/smeltcosmetics/models/item"));
            Files.createDirectories(base.resolve("assets/smeltcosmetics/textures/item"));

            write(base.resolve("pack.mcmeta"), """
                    {
                      "pack": {
                        "pack_format": %d,
                        "description": "%s"
                      }
                    }
                    """.formatted(packFormat, description));

            Set<String> writtenModels = new LinkedHashSet<>();
            for (Hat hat : plugin.getHatManager().getHats()) {
                writeModelFiles(base, hat.getItemModel(), writtenModels);
                for (NamespacedKey frame : hat.getFrames()) {
                    writeModelFiles(base, frame, writtenModels);
                }
            }
            return base.toString();
        } catch (IOException e) {
            plugin.getLogger().severe("Не удалось создать шаблон ресурспака: " + e.getMessage());
            return base + " (ошибка: " + e.getMessage() + ")";
        }
    }

    private void writeModelFiles(Path base, NamespacedKey modelKey, Set<String> writtenModels) throws IOException {
        if (!"smeltcosmetics".equals(modelKey.getNamespace()) || !writtenModels.add(modelKey.getKey())) {
            return; // пишем только свои ключи и без дубликатов
        }
        String id = modelKey.getKey();

        // assets/<ns>/items/<id>.json — 1.21.4 item model definition
        write(base.resolve("assets/smeltcosmetics/items/" + id + ".json"), """
                {
                  "model": {
                    "type": "minecraft:model",
                    "model": "smeltcosmetics:item/%s"
                  }
                }
                """.formatted(id));

        // assets/<ns>/models/item/<id>.json — заглушка; замените экспортом из Blockbench
        write(base.resolve("assets/smeltcosmetics/models/item/" + id + ".json"), """
                {
                  "parent": "minecraft:item/generated",
                  "textures": {
                    "layer0": "smeltcosmetics:item/%s"
                  }
                }
                """.formatted(id));

        // assets/<ns>/textures/item/<id>.png — заглушка 16x16
        byte[] png = Base64.getMimeDecoder().decode(PLACEHOLDER_PNG_BASE64);
        Files.write(base.resolve("assets/smeltcosmetics/textures/item/" + id + ".png"), png);
    }

    private void write(Path path, String content) throws IOException {
        Files.writeString(path, content);
    }
}
