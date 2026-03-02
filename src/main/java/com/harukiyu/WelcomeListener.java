package com.harukiyu;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class WelcomeListener implements Listener {

    private final WelcomeReward plugin;

    private final Map<UUID, WelcomeSession> activeSessions = new ConcurrentHashMap<>();

    public WelcomeListener(WelcomeReward plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player newcomer = event.getPlayer();

        if (!newcomer.hasPlayedBefore()) {
            WelcomeSession session = new WelcomeSession(
                    newcomer.getUniqueId(),
                    newcomer.getName(),
                    System.currentTimeMillis()
            );
            activeSessions.put(newcomer.getUniqueId(), session);

            int maxWinners = plugin.getConfig().getInt("settings.max-winners", 4);
            int sessionDuration = plugin.getConfig().getInt("settings.session-duration", 60);
            boolean broadcastsEnabled = plugin.getConfig().getBoolean("settings.enable-broadcasts", true);

            if (broadcastsEnabled) {
                String joinMsg = plugin.getConfig().getString("messages.newcomer-join",
                        "&e&l✦ &6New player &f%player% &6has joined! &eWelcome them! &7(%max% fastest get rewards)");
                joinMsg = joinMsg.replace("%player%", newcomer.getName())
                                 .replace("%max%", String.valueOf(maxWinners));
                broadcastColorizedExcept(joinMsg, newcomer);
            }

            plugin.getLogger().info("Welcome session created for " + newcomer.getName()
                    + " (duration: " + sessionDuration + " seconds)");

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                WelcomeSession s = activeSessions.remove(newcomer.getUniqueId());
                if (s != null) {
                    int count = s.getWelcomerCount();
                    if (count == 0) {
                        plugin.getLogger().info("Session for " + newcomer.getName()
                                + " ended. No one welcomed.");
                    } else {
                        plugin.getLogger().info("Session for " + newcomer.getName()
                                + " ended. Total welcomers: " + count);
                    }
                }
            }, sessionDuration * 20L);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerChat(AsyncChatEvent event) {
        Player sender = event.getPlayer();

        String message = PlainTextComponentSerializer.plainText().serialize(event.message());

        int maxChars = plugin.getConfig().getInt("settings.max-characters", 32);
        if (message.length() > maxChars) {
            return;
        }

        String welcomeRegex = plugin.getConfig().getString("settings.welcome-regex",
                "^(?i)(welcome|selamat datang|met gabung|wilujeng|halo|hi).*");

        try {
            if (!Pattern.matches(welcomeRegex, message)) {
                return;
            }
        } catch (PatternSyntaxException e) {
            plugin.getLogger().warning("Invalid regex in config: " + welcomeRegex);
            plugin.getLogger().warning("Error: " + e.getMessage());
            return;
        }

        if (activeSessions.isEmpty()) {
            return;
        }

        int maxWinners = plugin.getConfig().getInt("settings.max-winners", 4);
        boolean broadcastsEnabled = plugin.getConfig().getBoolean("settings.enable-broadcasts", true);

        for (Map.Entry<UUID, WelcomeSession> entry : activeSessions.entrySet()) {
            WelcomeSession session = entry.getValue();

            if (entry.getKey().equals(sender.getUniqueId())) {
                continue;
            }

            if (session.hasWelcomed(sender.getUniqueId())) {
                continue;
            }

            int currentCount = session.getWelcomerCount();

            if (currentCount < maxWinners) {
                int position = session.addWelcomer(sender.getUniqueId());

                if (position == -1) {
                    continue;
                }

                String newcomerName = session.getNewcomerName();

                String rewardMsg = plugin.getConfig().getString("messages.reward-received",
                        "&a✓ Thanks for welcoming! You are the &e%pos% &ato welcome &f%newcomer%&a.");
                rewardMsg = rewardMsg.replace("%pos%", String.valueOf(position))
                                     .replace("%player%", sender.getName())
                                     .replace("%newcomer%", newcomerName)
                                     .replace("%max%", String.valueOf(maxWinners));
                sender.sendMessage(colorize(rewardMsg));

                if (broadcastsEnabled) {
                    String broadcastMsg = plugin.getConfig().getString("messages.welcome-broadcast",
                            "&a✓ &f%player% &awelcomed &f%newcomer% &a(#%pos%/%max%)");
                    broadcastMsg = broadcastMsg.replace("%player%", sender.getName())
                                               .replace("%newcomer%", newcomerName)
                                               .replace("%pos%", String.valueOf(position))
                                               .replace("%max%", String.valueOf(maxWinners));
                    String finalBroadcast = broadcastMsg;

                    Bukkit.getScheduler().runTask(plugin, () -> {
                        broadcastColorized(finalBroadcast);

                        List<String> commands = plugin.getConfig().getStringList("rewards.commands");
                        for (String cmd : commands) {
                            String finalCmd = cmd
                                    .replace("%player%", sender.getName())
                                    .replace("%newcomer%", newcomerName)
                                    .replace("%pos%", String.valueOf(position));
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd);
                        }
                    });
                } else {
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        List<String> commands = plugin.getConfig().getStringList("rewards.commands");
                        for (String cmd : commands) {
                            String finalCmd = cmd
                                    .replace("%player%", sender.getName())
                                    .replace("%newcomer%", newcomerName)
                                    .replace("%pos%", String.valueOf(position));
                            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), finalCmd);
                        }
                    });
                }

                plugin.getLogger().info(sender.getName() + " welcomed " + newcomerName
                        + " (position #" + position + "/" + maxWinners + ")");

            } else {
                String lateMsg = plugin.getConfig().getString("messages.too-late",
                        "&c✗ Too bad, %max% people already welcomed %newcomer% before you!");
                lateMsg = lateMsg.replace("%max%", String.valueOf(maxWinners))
                                 .replace("%player%", sender.getName())
                                 .replace("%newcomer%", session.getNewcomerName());
                sender.sendMessage(colorize(lateMsg));
            }
        }
    }

    public void clearSessions() {
        activeSessions.clear();
    }

    public int getActiveSessionCount() {
        return activeSessions.size();
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private void broadcastColorized(String text) {
        Bukkit.broadcastMessage(colorize(text));
    }

    private void broadcastColorizedExcept(String text, Player except) {
        String colorized = colorize(text);
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.getUniqueId().equals(except.getUniqueId())) {
                player.sendMessage(colorized);
            }
        }
    }
}