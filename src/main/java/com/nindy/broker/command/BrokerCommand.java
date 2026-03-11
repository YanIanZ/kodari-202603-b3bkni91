package com.nindy.broker.command;

import com.nindy.broker.Broker;
import com.nindy.broker.api.command.NindyCommand;
import com.nindy.broker.market.Asset;
import com.nindy.broker.market.TradeResult;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BrokerCommand extends NindyCommand {
    
    private final Broker plugin;
    
    public BrokerCommand(Broker plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public String getName() {
        return "broker";
    }
    
    @Override
    public String getDescription() {
        return "Main broker trading command";
    }
    
    @Override
    public String getUsage() {
        return "/broker <menu|buy|sell|portfolio|market|reload>";
    }
    
    @Override
    public List<String> getAliases() {
        return Arrays.asList("trade", "trading", "br");
    }
    
    @Override
    public String getPermission() {
        return "broker.use";
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(plugin.getMessageManager().colorize("&cOnly players can use this command."));
            return true;
        }
        
        Player player = (Player) sender;
        
        if (!player.hasPermission("broker.use")) {
            player.sendMessage(plugin.getMessageManager().colorize("&cYou don't have permission to use this command."));
            return true;
        }
        
        if (args.length == 0) {
            plugin.getGuiManager().openGUI(player, "mainmenu");
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "menu":
                plugin.getGuiManager().openGUI(player, "mainmenu");
                break;
            case "market":
                plugin.getGuiManager().openGUI(player, "market");
                break;
            case "portfolio":
                if (!player.hasPermission("broker.portfolio")) {
                    player.sendMessage(plugin.getMessageManager().colorize("&cNo permission."));
                    return true;
                }
                plugin.getGuiManager().openGUI(player, "portfolio");
                break;
            case "buy":
                handleBuy(player, args);
                break;
            case "sell":
                handleSell(player, args);
                break;
            case "price":
                handlePrice(player, args);
                break;
            case "reload":
                if (!player.hasPermission("broker.admin")) {
                    player.sendMessage(plugin.getMessageManager().colorize("&cNo permission."));
                    return true;
                }
                plugin.reload();
                player.sendMessage(plugin.getMessageManager().colorize("&aPlugin reloaded successfully!"));
                break;
            default:
                player.sendMessage(plugin.getMessageManager().colorize("&cUnknown subcommand. Use /broker for the menu."));
        }
        
        return true;
    }
    
    private void handleBuy(Player player, String[] args) {
        if (!player.hasPermission("broker.trade")) {
            player.sendMessage(plugin.getMessageManager().colorize("&cNo permission to trade."));
            return;
        }
        if (args.length < 3) {
            player.sendMessage(plugin.getMessageManager().colorize("&cUsage: /broker buy <asset> <amount>"));
            return;
        }
        
        String assetId = args[1];
        double amount;
        try {
            amount = Double.parseDouble(args[2]);
        } catch (NumberFormatException e) {
            player.sendMessage(plugin.getMessageManager().colorize("&cInvalid amount."));
            return;
        }
        
        if (amount <= 0) {
            player.sendMessage(plugin.getMessageManager().colorize("&cAmount must be positive."));
            return;
        }
        
        TradeResult result = plugin.getTradingManager().buyAsset(player.getUniqueId(), assetId, amount);
        String color = result.isSuccess() ? "&a" : "&c";
        player.sendMessage(plugin.getMessageManager().colorize(color + result.getMessage()));
    }
    
    private void handleSell(Player player, String[] args) {
        if (!player.hasPermission("broker.trade")) {
            player.sendMessage(plugin.getMessageManager().colorize("&cNo permission to trade."));
            return;
        }
        if (args.length < 3) {
            player.sendMessage(plugin.getMessageManager().colorize("&cUsage: /broker sell <asset> <amount>"));
            return;
        }
        
        String assetId = args[1];
        double amount;
        try {
            amount = Double.parseDouble(args[2]);
        } catch (NumberFormatException e) {
            player.sendMessage(plugin.getMessageManager().colorize("&cInvalid amount."));
            return;
        }
        
        if (amount <= 0) {
            player.sendMessage(plugin.getMessageManager().colorize("&cAmount must be positive."));
            return;
        }
        
        TradeResult result = plugin.getTradingManager().sellAsset(player.getUniqueId(), assetId, amount);
        String color = result.isSuccess() ? "&a" : "&c";
        player.sendMessage(plugin.getMessageManager().colorize(color + result.getMessage()));
    }
    
    private void handlePrice(Player player, String[] args) {
        if (args.length < 2) {
            for (Asset asset : plugin.getTradingManager().getAllAssets()) {
                String change = asset.getPriceChangePercent() >= 0 ? "&a+" : "&c";
                player.sendMessage(plugin.getMessageManager().colorize(
                    "&e" + asset.getDisplayName() + "&7: &f" + String.format("%.2f", asset.getPrice()) +
                    " (" + change + String.format("%.2f", asset.getPriceChangePercent()) + "%&7)"
                ));
            }
            return;
        }
        
        Asset asset = plugin.getTradingManager().getAsset(args[1]);
        if (asset == null) {
            player.sendMessage(plugin.getMessageManager().colorize("&cAsset not found: " + args[1]));
            return;
        }
        
        String change = asset.getPriceChangePercent() >= 0 ? "&a+" : "&c";
        player.sendMessage(plugin.getMessageManager().colorize(
            "&e" + asset.getDisplayName() + "&7: &f" + String.format("%.2f", asset.getPrice()) +
            " (" + change + String.format("%.2f", asset.getPriceChangePercent()) + "%&7)"
        ));
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            List<String> subs = Arrays.asList("menu", "market", "portfolio", "buy", "sell", "price", "reload");
            for (String sub : subs) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    completions.add(sub);
                }
            }
        } else if (args.length == 2 && (args[0].equalsIgnoreCase("buy") || args[0].equalsIgnoreCase("sell") || args[0].equalsIgnoreCase("price"))) {
            completions.addAll(plugin.getTradingManager().getAllAssets().stream()
                .map(Asset::getId)
                .filter(id -> id.startsWith(args[1].toLowerCase()))
                .collect(Collectors.toList()));
        } else if (args.length == 3 && (args[0].equalsIgnoreCase("buy") || args[0].equalsIgnoreCase("sell"))) {
            completions.addAll(Arrays.asList("1", "5", "10", "50", "100"));
        }
        
        return completions;
    }
}