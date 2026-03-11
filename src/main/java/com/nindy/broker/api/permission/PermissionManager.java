package com.nindy.broker.api.permission;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PermissionManager {
    
    public boolean hasPermission(CommandSender sender, String permission) {
        if (permission == null || permission.isEmpty()) {
            return true;
        }
        return sender.hasPermission(permission);
    }
    
    public boolean hasPermission(Player player, String permission) {
        if (permission == null || permission.isEmpty()) {
            return true;
        }
        return player.hasPermission(permission);
    }
    
    public boolean isAdmin(CommandSender sender) {
        return hasPermission(sender, "broker.admin");
    }
}