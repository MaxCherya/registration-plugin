package com.auth.registrationplugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class RegistrationPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("RegistrationPlugin enabled on " + getServer().getBukkitVersion());
    }

    @Override
    public void onDisable() {
        getLogger().info("RegistrationPlugin disabled!");
    }

    // quick test: /register
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("register")) {
            sender.sendMessage("Registration command works ✅ (1.20.1)");
            return true;
        }
        return false;
    }
}