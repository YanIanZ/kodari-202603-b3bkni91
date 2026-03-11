package com.nindy.broker.api.command;

import com.nindy.broker.Broker;
import com.nindy.broker.command.BrokerCommand;
import lombok.Getter;
import org.bukkit.command.CommandMap;
import org.bukkit.command.PluginCommand;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

@Getter
public class CommandManager {
    
    private final Broker plugin;
    private final Map<String, NindyCommand> commands;
    
    public CommandManager(Broker plugin) {
        this.plugin = plugin;
        this.commands = new HashMap<>();
    }
    
    public void registerCommands() {
        registerCommand(new BrokerCommand(plugin));
    }
    
    public void registerCommand(NindyCommand command) {
        try {
            Constructor<PluginCommand> constructor = PluginCommand.class.getDeclaredConstructor(String.class, org.bukkit.plugin.Plugin.class);
            constructor.setAccessible(true);
            
            PluginCommand pluginCommand = constructor.newInstance(command.getName(), plugin);
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
            
            if (command.getAliases() != null && !command.getAliases().isEmpty()) {
                pluginCommand.setAliases(command.getAliases());
            }
            
            if (command.getDescription() != null) {
                pluginCommand.setDescription(command.getDescription());
            }
            
            if (command.getUsage() != null) {
                pluginCommand.setUsage(command.getUsage());
            }
            
            Field commandMapField = plugin.getServer().getClass().getDeclaredField("commandMap");
            commandMapField.setAccessible(true);
            CommandMap commandMap = (CommandMap) commandMapField.get(plugin.getServer());
            commandMap.register(plugin.getName().toLowerCase(), pluginCommand);
            
            commands.put(command.getName().toLowerCase(), command);
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to register command: " + command.getName());
            e.printStackTrace();
        }
    }
    
    public NindyCommand getCommand(String name) {
        return commands.get(name.toLowerCase());
    }
}