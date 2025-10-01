package com.auth.registrationplugin;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RegistrationPlugin extends JavaPlugin {

    private static final String VALID_EMAIL = "correct@gmail.com";
    private static final String VALID_KEY = "123";
    private static final String VALID_PASSWORD = "12345";

    // In-memory state
    private final Map<UUID, String> emailByUuid = new ConcurrentHashMap<>();
    private final Set<UUID> hasValidKey = ConcurrentHashMap.newKeySet();

    @Override
    public void onEnable() {
        // ⬇️ pass the plugin instance to the guard
        getServer().getPluginManager().registerEvents(new AuthGuard(this), this);
    }

    @Override
    public void onDisable() {
        emailByUuid.clear();
        hasValidKey.clear();
    }

    /** Expose a simple “is registered” check for listeners */
    public boolean isRegistered(UUID uuid) {
        return hasValidKey.contains(uuid) && emailByUuid.containsKey(uuid);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player player))
            return true;

        if (cmd.getName().equalsIgnoreCase("register")) {
            if (args.length < 2) {
                player.sendMessage("Usage: /register <key> <email>");
                return true;
            }
            String key = args[0];
            String email = args[1];

            if (email.equalsIgnoreCase(VALID_EMAIL) && key.equals(VALID_KEY)) {
                emailByUuid.put(player.getUniqueId(), email.toLowerCase(Locale.ROOT));
                hasValidKey.add(player.getUniqueId());
                player.sendMessage("✅ Registration success (mock). Now run /login <password>.");
            } else {
                player.sendMessage("❌ Registration failed (mock). Bad email or key.");
            }
            return true;
        }

        if (cmd.getName().equalsIgnoreCase("login")) {
            if (args.length < 1) {
                player.sendMessage("Usage: /login <password>");
                return true;
            }
            String password = String.join(" ", args);

            if (!isRegistered(player.getUniqueId())) {
                player.sendMessage("❌ You must /register first (mock).");
                return true;
            }

            if (password.equals(VALID_PASSWORD)) {
                AuthGuard.markAuthed(player.getUniqueId());
                player.sendMessage("✅ Logged in (mock). Enjoy!");
            } else {
                player.sendMessage("❌ Login failed (mock). Wrong password.");
            }
            return true;
        }

        return false;
    }
}