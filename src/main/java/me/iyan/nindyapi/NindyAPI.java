package me.iyan.nindyapi;

import lombok.Getter;
import me.iyan.Broker;
import me.iyan.addon.AddonManager;
import me.iyan.nindyapi.announcement.AnnouncementManager;
import me.iyan.nindyapi.permission.PermissionManager;

@Getter
public class NindyAPI {

    private final Broker plugin;
    private final PermissionManager permissionManager;
    private final AnnouncementManager announcementManager;
    private final AddonManager addonManager;

    public NindyAPI(Broker plugin) {
        this.plugin = plugin;
        this.permissionManager = new PermissionManager();
        this.announcementManager = new AnnouncementManager(plugin);
        this.addonManager = new AddonManager(plugin);
    }
}