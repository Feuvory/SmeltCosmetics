package com.smeltcosmetics.command;

import com.smeltcosmetics.SmeltCosmetics;
import com.smeltcosmetics.hat.Hat;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class ScosCommand implements CommandExecutor, TabCompleter {

    private final SmeltCosmetics plugin;

    public ScosCommand(SmeltCosmetics plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "equip" -> handleEquip(sender, args, false);
            case "unequip" -> handleUnequip(sender, args);
            case "toggle" -> handleEquip(sender, args, true);
            case "give" -> handleGive(sender, args);
            case "take" -> handleTake(sender, args);
            case "reload" -> handleReload(sender);
            case "pack" -> handlePack(sender);
            case "list" -> handleList(sender);
            default -> sendHelp(sender);
        }
        return true;
    }

    // ── Подкоманды ───────────────────────────────────────────

    private void handleEquip(CommandSender sender, String[] args, boolean toggle) {
        if (!checkArgs(sender, args, 3)) {
            return;
        }
        Player target = target(sender, args[1]);
        if (target == null) {
            return;
        }
        Hat hat = plugin.getHatManager().getHat(args[2]);
        if (hat == null) {
            plugin.getHatManager().sendMessage(target, "hat-not-found", Map.of("id", args[2]));
            return;
        }
        boolean wearingThis = hat.getId().equalsIgnoreCase(
                plugin.getHatManager().getHatIdFromItem(target.getInventory().getHelmet()));
        if (toggle && wearingThis) {
            plugin.getHatManager().unequip(target);
            plugin.getHatManager().sendMessage(target, "unequipped");
            return;
        }
        if (!plugin.getHatManager().owns(target, hat.getId())) {
            plugin.getHatManager().sendMessage(target, "not-owned",
                    Map.of("id", hat.getId(), "player", target.getName()));
            return;
        }
        if (wearingThis) {
            return; // уже надета
        }
        if (plugin.getHatManager().equip(target, hat.getId())) {
            plugin.getHatManager().sendMessage(target, "equipped", Map.of("name", hat.getName()));
        } else {
            plugin.getHatManager().sendMessage(target, "slot-busy");
        }
    }

    private void handleUnequip(CommandSender sender, String[] args) {
        if (!checkArgs(sender, args, 2)) {
            return;
        }
        Player target = target(sender, args[1]);
        if (target == null) {
            return;
        }
        plugin.getHatManager().unequip(target);
        plugin.getHatManager().sendMessage(target, "unequipped");
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (!checkAdmin(sender) || !checkArgs(sender, args, 3)) {
            return;
        }
        Player target = target(sender, args[1]);
        if (target == null) {
            return;
        }
        Hat hat = plugin.getHatManager().getHat(args[2]);
        if (hat == null) {
            plugin.getHatManager().sendMessage(target, "hat-not-found", Map.of("id", args[2]));
            return;
        }
        plugin.getPlayerDataManager().give(target.getUniqueId(), hat.getId());
        plugin.getHatManager().sendMessage(target, "gave",
                Map.of("player", target.getName(), "id", hat.getId()));
    }

    private void handleTake(CommandSender sender, String[] args) {
        if (!checkAdmin(sender) || !checkArgs(sender, args, 3)) {
            return;
        }
        Player target = target(sender, args[1]);
        if (target == null) {
            return;
        }
        Hat hat = plugin.getHatManager().getHat(args[2]);
        if (hat == null) {
            plugin.getHatManager().sendMessage(target, "hat-not-found", Map.of("id", args[2]));
            return;
        }
        plugin.getPlayerDataManager().take(target.getUniqueId(), hat.getId());
        String equippedId = plugin.getHatManager().getHatIdFromItem(target.getInventory().getHelmet());
        if (hat.getId().equalsIgnoreCase(equippedId)) {
            plugin.getHatManager().unequip(target);
        }
        plugin.getHatManager().sendMessage(target, "took",
                Map.of("player", target.getName(), "id", hat.getId()));
    }

    private void handleReload(CommandSender sender) {
        if (!checkAdmin(sender)) {
            return;
        }
        plugin.reloadAll();
        if (sender instanceof Player player) {
            plugin.getHatManager().sendMessage(player, "reloaded");
        } else {
            sender.sendMessage("SmeltCosmetics: configs reloaded.");
        }
    }

    private void handlePack(CommandSender sender) {
        if (!checkAdmin(sender)) {
            return;
        }
        String path = plugin.getPackTemplateGenerator().generate();
        if (sender instanceof Player player) {
            plugin.getHatManager().sendMessage(player, "pack-generated", Map.of("path", path));
        } else {
            sender.sendMessage("Pack template generated: " + path);
        }
    }

    private void handleList(CommandSender sender) {
        StringBuilder sb = new StringBuilder("Hats: ");
        for (Hat hat : plugin.getHatManager().getHats()) {
            sb.append(hat.getId()).append(" (").append(hat.getName()).append("), ");
        }
        sender.sendMessage(sb.toString());
    }

    // ── Утилиты ──────────────────────────────────────────────

    private Player target(CommandSender sender, String name) {
        Player player = plugin.getHatManager().resolvePlayer(name);
        if (player == null) {
            if (sender instanceof Player p) {
                plugin.getHatManager().sendMessage(p, "player-not-found", Map.of("player", name));
            } else {
                sender.sendMessage("Player not found: " + name);
            }
        }
        return player;
    }

    private boolean checkArgs(CommandSender sender, String[] args, int needed) {
        if (args.length >= needed) {
            return true;
        }
        sendHelp(sender);
        return false;
    }

    private boolean checkAdmin(CommandSender sender) {
        if (sender.hasPermission("smeltcosmetics.admin")) {
            return true;
        }
        sender.sendMessage("No permission.");
        return false;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("""
                §6/scos equip <player> <id> §7- надеть шапку
                §6/scos unequip <player> §7- снять шапку
                §6/scos toggle <player> <id> §7- переключить шапку
                §6/scos give <player> <id> §7- выдать шапку (донат/кейсы)
                §6/scos take <player> <id> §7- изъять шапку
                §6/scos reload §7- перезагрузить конфиги
                §6/scos pack §7- создать шаблон ресурспака
                §6/scos list §7- список шапок""");
    }

    // ── TabComplete ──────────────────────────────────────────

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("equip", "unequip", "toggle", "give", "take", "reload", "pack", "list"), args[0]);
        }
        if (args.length == 2 && List.of("equip", "unequip", "toggle", "give", "take").contains(args[0].toLowerCase())) {
            List<String> names = new ArrayList<>();
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                names.add(player.getName());
            }
            return filter(names, args[1]);
        }
        if (args.length == 3 && List.of("equip", "toggle", "give", "take").contains(args[0].toLowerCase())) {
            List<String> ids = new ArrayList<>();
            for (Hat hat : plugin.getHatManager().getHats()) {
                ids.add(hat.getId());
            }
            return filter(ids, args[2]);
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String prefix) {
        String lower = prefix.toLowerCase();
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase().startsWith(lower)) {
                result.add(option);
            }
        }
        return result;
    }
}
