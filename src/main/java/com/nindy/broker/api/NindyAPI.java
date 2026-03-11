package com.nindy.broker.api;

import com.nindy.broker.Broker;
import com.nindy.broker.api.announcement.AnnouncementManager;
import com.nindy.broker.api.permission.PermissionManager;
import lombok.Getter;

@Getter
public class NindyAPI {
    
    private final Broker plugin;
    private final PermissionManager permissionManager;
    private final AnnouncementManager announcementManager;
    
    public NindyAPI(Broker plugin) {
        this.plugin = plugin;
        this.permissionManager = new PermissionManager();
        this.announcementManager = new AnnouncementManager(plugin);
    }
}