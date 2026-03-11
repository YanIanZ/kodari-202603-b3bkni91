package com.nindy.broker.api.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;

public abstract class NindyCommand implements CommandExecutor, TabCompleter {
    
    public abstract String getName();
    
    public abstract String getDescription();
    
    public abstract String getUsage();
    
    public abstract List<String> getAliases();
    
    public abstract String getPermission();
    
    @Override
    public abstract boolean onCommand(CommandSender sender, Command command, String label, String[] args);
    
    @Override
    public abstract List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args);
}