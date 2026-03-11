package com.nindy.broker.api.message;

import com.nindy.broker.Broker;
import lombok.Getter;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Getter
public class MessageManager {
    
    private final Broker plugin;
    private final Map<String, String> messages;
    private final Pattern hexPattern = Pattern.compile("&#([A-Fa-f0-9]{6})");
    
    public MessageManager(Broker plugin) {
        this.plugin = plugin;
        this.messages = new HashMap<>();
    }
    
    public void load() {
        FileConfiguration config = plugin.getFileManager().getConfig("messages.yml");
        if (config != null) {
            loadMessages(config, "");
        }
    }
    
    private void loadMessages(ConfigurationSection config, String path) {
        for (String key : config.getKeys(false)) {
            String fullPath = path.isEmpty() ? key : path + "." + key;
            
            if (config.isConfigurationSection(key)) {
                loadMessages(config.getConfigurationSection(key), fullPath);
            } else {
                String value = config.getString(key);
                if (value != null) {
                    messages.put(fullPath, colorize(value));
                }
            }
        }
    }
    
    public String getMessage(String key) {
        return messages.getOrDefault(key, "&cMessage not found: " + key);
    }
    
    public String getMessage(String key, Map<String, String> placeholders) {
        String message = getMessage(key);
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            message = message.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return message;
    }
    
    public List<String> getMessageList(String key) {
        FileConfiguration config = plugin.getFileManager().getConfig("messages.yml");
        return config.getStringList(key).stream()
            .map(this::colorize)
            .collect(Collectors.toList());
    }
    
    public void send(CommandSender sender, String key) {
        sender.sendMessage(getMessage(key));
    }
    
    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(getMessage(key, placeholders));
    }
    
    public void broadcast(String key) {
        plugin.getServer().broadcastMessage(getMessage(key));
    }
    
    public void broadcast(String key, Map<String, String> placeholders) {
        plugin.getServer().broadcastMessage(getMessage(key, placeholders));
    }
    
    public String colorize(String text) {
        if (text == null) return "";
        
        Matcher matcher = hexPattern.matcher(text);
        StringBuffer buffer = new StringBuffer();
        
        while (matcher.find()) {
            String hexCode = matcher.group(1);
            matcher.appendReplacement(buffer, ChatColor.of("#" + hexCode).toString());
        }
        matcher.appendTail(buffer);
        
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }
}