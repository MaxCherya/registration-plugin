package com.auth.registrationplugin;

import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AuthGuard implements Listener {
    private static final Set<UUID> authed = ConcurrentHashMap.newKeySet();
    private final RegistrationPlugin plugin;

    public AuthGuard(RegistrationPlugin plugin) {
        this.plugin = plugin;
    }

    public static void markAuthed(UUID uuid) {
        authed.add(uuid);
    }

    public static void markLoggedOut(UUID uuid) {
        authed.remove(uuid);
    }

    public static boolean isAuthed(UUID uuid) {
        return authed.contains(uuid);
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        markLoggedOut(id);

        if (plugin.isRegistered(id)) {
            e.getPlayer().sendMessage("Welcome back! Please /login <password>.");
        } else {
            e.getPlayer().sendMessage("Please /register <key> <email> (once) then /login <password>.");
        }
    }

    // Movement lock
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onMove(PlayerMoveEvent e) {
        if (!isAuthed(e.getPlayer().getUniqueId())
                && e.getTo() != null
                && e.getFrom().distanceSquared(e.getTo()) > 0) {
            e.setTo(e.getFrom());
        }
    }

    // Chat lock
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onChat(AsyncPlayerChatEvent e) {
        if (!isAuthed(e.getPlayer().getUniqueId()))
            e.setCancelled(true);
    }

    // Command lock (allow only /login and /register)
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onCmd(PlayerCommandPreprocessEvent e) {
        if (isAuthed(e.getPlayer().getUniqueId()))
            return;
        final String msg = e.getMessage().toLowerCase(Locale.ROOT);
        if (msg.startsWith("/login") || msg.startsWith("/register"))
            return;
        e.setCancelled(true);
    }

    // Inventory lock
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onInventoryOpen(InventoryOpenEvent e) {
        if (e.getPlayer() instanceof Player p && !isAuthed(p.getUniqueId()))
            e.setCancelled(true);
    }

    // Block item clicks in inventory
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onInventoryClick(InventoryClickEvent e) {
        if (e.getWhoClicked() instanceof Player p && !isAuthed(p.getUniqueId())) {
            e.setCancelled(true);
        }
    }

    // Block drag in inventory
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onInventoryDrag(InventoryDragEvent e) {
        if (e.getWhoClicked() instanceof Player p && !isAuthed(p.getUniqueId())) {
            e.setCancelled(true);
        }
    }

    // Interact lock (doors/buttons/chests/etc.)
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onInteract(PlayerInteractEvent e) {
        if (!isAuthed(e.getPlayer().getUniqueId()))
            e.setCancelled(true);
    }

    // Block place/break lock
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onBlockPlace(BlockPlaceEvent e) {
        if (!isAuthed(e.getPlayer().getUniqueId()))
            e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onBlockBreak(BlockBreakEvent e) {
        if (!isAuthed(e.getPlayer().getUniqueId()))
            e.setCancelled(true);
    }

    // Item drop & pickup lock
    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onDrop(PlayerDropItemEvent e) {
        if (!isAuthed(e.getPlayer().getUniqueId()))
            e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    public void onPickup(EntityPickupItemEvent e) {
        if (e.getEntity() instanceof Player p && !isAuthed(p.getUniqueId()))
            e.setCancelled(true);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        markLoggedOut(e.getPlayer().getUniqueId());
    }
}