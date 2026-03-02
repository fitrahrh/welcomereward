package com.harukiyu;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class WelcomeCommand implements CommandExecutor, TabCompleter {

    private final WelcomeReward plugin;

    public WelcomeCommand(WelcomeReward plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload" -> {
                if (!sender.hasPermission("welcomereward.reload")) {
                    sender.sendMessage(colorize("&c✗ You don't have permission to do this!"));
                    return true;
                }
                plugin.reloadConfig();
                sender.sendMessage(colorize("&a✓ WelcomeReward configuration reloaded successfully!"));
                sender.sendMessage(colorize("&7  Regex: &f" + plugin.getConfig().getString("settings.welcome-regex")));
                sender.sendMessage(colorize("&7  Max Winners: &f" + plugin.getConfig().getInt("settings.max-winners")));
                sender.sendMessage(colorize("&7  Max Chars: &f" + plugin.getConfig().getInt("settings.max-characters")));
            }
            case "status" -> {
                if (!sender.hasPermission("welcomereward.admin")) {
                    sender.sendMessage(colorize("&c✗ You don't have permission to do this!"));
                    return true;
                }
                int sessions = plugin.getWelcomeListener().getActiveSessionCount();
                sender.sendMessage(colorize("&6&lWelcomeReward Status"));
                sender.sendMessage(colorize("&7  Active sessions: &f" + sessions));
                sender.sendMessage(colorize("&7  Max Winners: &f" + plugin.getConfig().getInt("settings.max-winners")));
                sender.sendMessage(colorize("&7  Max Chars: &f" + plugin.getConfig().getInt("settings.max-characters")));
                sender.sendMessage(colorize("&7  Regex: &f" + plugin.getConfig().getString("settings.welcome-regex")));
            }
            default -> {
                sender.sendMessage(colorize("&c✗ Unknown command!"));
                sendHelp(sender);
            }
        }
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(colorize("&6&lWelcomeReward &7v" + plugin.getDescription().getVersion()));
        sender.sendMessage(colorize("&6  Reward the first players who welcome newcomers!"));
        sender.sendMessage(colorize(""));
        sender.sendMessage(colorize("&e  /wr reload  &7- Reload configuration"));
        sender.sendMessage(colorize("&e  /wr status  &7- View plugin status"));
        sender.sendMessage(colorize(""));
        sender.sendMessage(colorize("&eAuthor &7- &fHarukiyu"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            if ("reload".startsWith(input) && sender.hasPermission("welcomereward.reload")) {
                completions.add("reload");
            }
            if ("status".startsWith(input) && sender.hasPermission("welcomereward.admin")) {
                completions.add("status");
            }
        }
        return completions;
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}