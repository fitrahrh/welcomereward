package com.harukiyu;

import org.bukkit.plugin.java.JavaPlugin;

public class WelcomeReward extends JavaPlugin {

    private static WelcomeReward instance;
    private WelcomeListener welcomeListener;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        welcomeListener = new WelcomeListener(this);
        getServer().getPluginManager().registerEvents(welcomeListener, this);

        WelcomeCommand cmd = new WelcomeCommand(this);
        getCommand("welcomereward").setExecutor(cmd);
        getCommand("welcomereward").setTabCompleter(cmd);

        getLogger().info("-----------------------------------------");
        getLogger().info(" WelcomeReward v" + getDescription().getVersion() + " enabled!");
        getLogger().info(" Reward the first players who welcome newcomers!");
        getLogger().info("");
        getLogger().info("Author: Harukiyu");
        getLogger().info("-----------------------------------------");
    }

    @Override
    public void onDisable() {
        if (welcomeListener != null) {
            welcomeListener.clearSessions();
        }
        getLogger().info("WelcomeReward disabled!");
    }

    public static WelcomeReward getInstance() {
        return instance;
    }

    public WelcomeListener getWelcomeListener() {
        return welcomeListener;
    }
}