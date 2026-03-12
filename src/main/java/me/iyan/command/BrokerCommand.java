package me.iyan.command;

import me.iyan.Broker;
import me.iyan.data.PlayerData;
import me.iyan.map.MapChartManager;
import me.iyan.nindyapi.command.NindyCommand;
import me.iyan.nindyapi.hologram.HologramManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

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
    public String getName() { return "broker"; }

    @Override
    public String getDescription() { return "Main broker trading command"; }

    @Override
    public String getUsage() { return "/broker [args]"; }

    @Override
    public List<String> getAliases() { return Arrays.asList("market", "trading"); }

    @Override
    public String getPermission() { return "broker.use"; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player player)) { plugin.getMessageManager().send(sender, "errors.player-only"); return true; }
            if (!sender.hasPermission("broker.use")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return true; }
            if (!plugin.getSecurityManager().canOpenGUI(player.getUniqueId())) {
                player.sendMessage(plugin.getMessageManager().colorize("&#FF4444Please wait before opening the menu again!"));
                return true;
            }
            plugin.getSecurityManager().recordGUIOpen(player.getUniqueId());
            plugin.getGuiManager().openGUI(player, "mainmenu");
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "reload" -> {
                if (!sender.hasPermission("broker.admin")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return true; }
                plugin.reload();
                sender.sendMessage(plugin.getMessageManager().colorize("&#3FB950✔ Broker reloaded successfully!"));
            }
            case "help" -> {
                plugin.getMessageManager().getMessageList("commands.help").forEach(sender::sendMessage);
            }
            case "balance", "bal" -> {
                if (!(sender instanceof Player player)) { plugin.getMessageManager().send(sender, "errors.player-only"); return true; }
                PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
                player.sendMessage(plugin.getMessageManager().colorize("&#58A6FF&l━━━━━━━━━━━━━━━━━━━━"));
                player.sendMessage(plugin.getMessageManager().colorize("&#58A6FF  Account Balance"));
                player.sendMessage(plugin.getMessageManager().colorize("&#58A6FF&l━━━━━━━━━━━━━━━━━━━━"));
                player.sendMessage(plugin.getMessageManager().colorize("&#AAAAAA Available: &#3FB950$" + String.format("%.2f", data.getBalance())));
                player.sendMessage(plugin.getMessageManager().colorize("&#AAAAAA Net Profit: " + (data.getNetProfit() >= 0 ? "&#3FB950" : "&#F85149") + "$" + String.format("%.2f", data.getNetProfit())));
                player.sendMessage(plugin.getMessageManager().colorize("&#AAAAAA Total Trades: &#58A6FF" + data.getTotalTrades()));
                player.sendMessage(plugin.getMessageManager().colorize("&#AAAAAA Positions: &#58A6FF" + data.getPositions().size()));
                player.sendMessage(plugin.getMessageManager().colorize("&#58A6FF&l━━━━━━━━━━━━━━━━━━━━"));
            }
            case "market" -> {
                if (!(sender instanceof Player player)) { plugin.getMessageManager().send(sender, "errors.player-only"); return true; }
                plugin.getGuiManager().openGUI(player, "market");
            }
            case "portfolio" -> {
                if (!(sender instanceof Player player)) { plugin.getMessageManager().send(sender, "errors.player-only"); return true; }
                plugin.getGuiManager().openGUI(player, "portfolio");
            }
            case "leaderboard", "top" -> {
                if (!(sender instanceof Player player)) { plugin.getMessageManager().send(sender, "errors.player-only"); return true; }
                plugin.getGuiManager().openGUI(player, "leaderboard");
            }
            case "history", "logs" -> {
                if (!(sender instanceof Player player)) { plugin.getMessageManager().send(sender, "errors.player-only"); return true; }
                plugin.getGuiManager().openGUI(player, "transactions");
            }
            case "admin" -> {
                if (!sender.hasPermission("broker.admin")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return true; }
                if (!(sender instanceof Player player)) { plugin.getMessageManager().send(sender, "errors.player-only"); return true; }
                plugin.getGuiManager().openGUI(player, "admin");
            }
            case "hologram", "holo" -> {
                handleHologram(sender, args);
            }
            case "map" -> {
                handleMap(sender, args);
            }
            case "addons" -> {
                if (!sender.hasPermission("broker.admin")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return true; }
                int count = plugin.getNindyAPI().getAddonManager().getAllAddons().size();
                sender.sendMessage(plugin.getMessageManager().colorize("&#58A6FF Loaded Addons: &#FFFFFF" + count));
                plugin.getNindyAPI().getAddonManager().getAllAddons().forEach(a ->
                    sender.sendMessage(plugin.getMessageManager().colorize("&#888888 • &#FFFFFF" + a.getName() + " &#888888v" + a.getVersion() + " &#666666[" + a.getId() + "]"))
                );
            }
            case "ban" -> {
                if (!sender.hasPermission("broker.admin")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return true; }
                if (args.length < 2) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Usage: /broker ban <player> [reason]")); return true; }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Player not found!")); return true; }
                String reason = args.length > 2 ? String.join(" ", Arrays.copyOfRange(args, 2, args.length)) : "No reason specified";
                plugin.getAccountManager().banAccount(target.getUniqueId(), reason, 0);
                sender.sendMessage(plugin.getMessageManager().colorize("&#3FB950✔ Banned &#FFFFFF" + target.getName() + " &#888888(" + reason + ")"));
            }
            case "unban" -> {
                if (!sender.hasPermission("broker.admin")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return true; }
                if (args.length < 2) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Usage: /broker unban <player>")); return true; }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Player not found!")); return true; }
                plugin.getAccountManager().unbanAccount(target.getUniqueId());
                sender.sendMessage(plugin.getMessageManager().colorize("&#3FB950✔ Unbanned &#FFFFFF" + target.getName()));
            }
            case "lock" -> {
                if (!sender.hasPermission("broker.admin")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return true; }
                if (args.length < 2) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Usage: /broker lock <player>")); return true; }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Player not found!")); return true; }
                plugin.getAccountManager().lockAccount(target.getUniqueId());
                sender.sendMessage(plugin.getMessageManager().colorize("&#FFA500✔ Locked &#FFFFFF" + target.getName() + "'s trading account."));
            }
            case "unlock" -> {
                if (!sender.hasPermission("broker.admin")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return true; }
                if (args.length < 2) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Usage: /broker unlock <player>")); return true; }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Player not found!")); return true; }
                plugin.getAccountManager().unlockAccount(target.getUniqueId());
                sender.sendMessage(plugin.getMessageManager().colorize("&#3FB950✔ Unlocked &#FFFFFF" + target.getName() + "'s trading account."));
            }
            case "reset" -> {
                if (!sender.hasPermission("broker.admin")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return true; }
                if (args.length < 2) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Usage: /broker reset <player>")); return true; }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Player not found!")); return true; }
                PlayerData data = plugin.getDataManager().getPlayerData(target.getUniqueId());
                data.resetStats();
                double startBal = plugin.getFileManager().getConfig("setting.yml").getDouble("economy.starting-balance", 10000.0);
                data.setBalance(startBal);
                sender.sendMessage(plugin.getMessageManager().colorize("&#3FB950✔ Reset &#FFFFFF" + target.getName() + "'s account."));
            }
            default -> plugin.getMessageManager().getMessageList("commands.help").forEach(sender::sendMessage);
        }
        return true;
    }

    private void handleHologram(CommandSender sender, String[] args) {
        if (!sender.hasPermission("broker.admin")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return; }
        if (!plugin.getHologramManager().isEnabled()) {
            sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444FancyHolograms is not installed!"));
            return;
        }

        if (args.length < 2) {
            sendHologramHelp(sender);
            return;
        }

        String holoCMD = args[1].toLowerCase();

        switch (holoCMD) {
            case "set", "create" -> {
                if (!(sender instanceof Player player)) { plugin.getMessageManager().send(sender, "errors.player-only"); return; }
                if (args.length < 4) {
                    sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Usage: /broker hologram set <name> <type> [assetId]"));
                    sender.sendMessage(plugin.getMessageManager().colorize("&#888888Types: LEADERBOARD_TRADERS, LEADERBOARD_PROFIT, ASSET_PRICE, MARKET_OVERVIEW"));
                    return;
                }
                String name = args[2];
                HologramManager.HologramType type = HologramManager.HologramType.fromString(args[3]);
                String assetId = args.length >= 5 ? args[4] : null;

                if (type == HologramManager.HologramType.ASSET_PRICE && assetId == null) {
                    sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444ASSET_PRICE requires an asset ID: /broker hologram set <name> ASSET_PRICE <assetId>"));
                    return;
                }
                if (type == HologramManager.HologramType.ASSET_PRICE && plugin.getTradingManager().getAsset(assetId) == null) {
                    sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Unknown asset: " + assetId));
                    return;
                }

                boolean interactive = args.length >= 6 && args[5].equalsIgnoreCase("interactive");
                org.bukkit.Location loc = player.getLocation().add(0, 1.5, 0);

                boolean success = plugin.getHologramManager().createHologram(name, type, assetId, loc, interactive);
                if (success) {
                    sender.sendMessage(plugin.getMessageManager().colorize("&#3FB950✔ Hologram &#FFFFFF'" + name + "' &#3FB950created at your location!"));
                    if (interactive) {
                        sender.sendMessage(plugin.getMessageManager().colorize("&#FFD700  Interactive mode enabled — players can right-click to interact."));
                    }
                } else {
                    sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Failed to create hologram. Check console for details."));
                }
            }
            case "remove", "delete" -> {
                if (args.length < 3) { sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Usage: /broker hologram remove <name>")); return; }
                String name = args[2];
                boolean removed = plugin.getHologramManager().removeHologram(name);
                if (removed) {
                    sender.sendMessage(plugin.getMessageManager().colorize("&#3FB950✔ Hologram &#FFFFFF'" + name + "' &#3FB950removed."));
                } else {
                    sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Hologram '" + name + "' not found."));
                }
            }
            case "list" -> {
                List<String> names = plugin.getHologramManager().getHologramNames();
                if (names.isEmpty()) {
                    sender.sendMessage(plugin.getMessageManager().colorize("&#888888No holograms registered. Use /broker hologram set to create one."));
                    return;
                }
                sender.sendMessage(plugin.getMessageManager().colorize("&#58A6FF Registered Holograms (" + names.size() + "):"));
                for (String name : names) {
                    HologramManager.HologramData data = plugin.getHologramManager().getRegisteredHolograms().get(name);
                    String typeStr = data != null ? data.getType().name() : "?";
                    String interactive = data != null && data.isInteractive() ? " &#FFD700[interactive]" : "";
                    sender.sendMessage(plugin.getMessageManager().colorize("&#888888 • &#FFFFFF" + name + " &#666666(" + typeStr + ")" + interactive));
                }
            }
            case "reload" -> {
                plugin.getHologramManager().removeAll();
                plugin.getFileManager().reloadConfig("holograms.yml");
                plugin.getHologramManager().spawnAll();
                sender.sendMessage(plugin.getMessageManager().colorize("&#3FB950✔ Holograms reloaded."));
            }
            default -> sendHologramHelp(sender);
        }
    }

    private void handleMap(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) { plugin.getMessageManager().send(sender, "errors.player-only"); return; }
        if (!player.hasPermission("broker.use")) { plugin.getMessageManager().send(sender, "errors.no-permission"); return; }

        if (args.length < 2) {
            sender.sendMessage(plugin.getMessageManager().colorize("&#58A6FF Available assets:"));
            plugin.getTradingManager().getAllAssets().forEach(a ->
                sender.sendMessage(plugin.getMessageManager().colorize("&#888888 • &#FFFFFF" + a.getId() + " &#666666(" + a.getSymbol() + ")"))
            );
            sender.sendMessage(plugin.getMessageManager().colorize("&#888888Usage: /broker map <assetId>"));
            return;
        }

        String assetId = args[1].toLowerCase();
        if (plugin.getTradingManager().getAsset(assetId) == null) {
            sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Unknown asset: " + assetId));
            return;
        }

        ItemStack mapItem = plugin.getMapChartManager().createChartMap(player, assetId);
        if (mapItem == null) {
            sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Failed to create chart map."));
            return;
        }

        if (player.getInventory().firstEmpty() == -1) {
            sender.sendMessage(plugin.getMessageManager().colorize("&#FF4444Your inventory is full!"));
            return;
        }

        player.getInventory().addItem(mapItem);
        player.sendMessage(plugin.getMessageManager().colorize("&#3FB950✔ Chart map for &#FFFFFF" + assetId.toUpperCase() + " &#3FB950added to your inventory!"));
    }

    private void sendHologramHelp(CommandSender sender) {
        sender.sendMessage(plugin.getMessageManager().colorize("&#58A6FF&l━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        sender.sendMessage(plugin.getMessageManager().colorize("&#58A6FF  Hologram Commands"));
        sender.sendMessage(plugin.getMessageManager().colorize("&#58A6FF&l━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        sender.sendMessage(plugin.getMessageManager().colorize("&#AAAAAA/broker hologram set <name> <type> [assetId] [interactive]"));
        sender.sendMessage(plugin.getMessageManager().colorize("&#AAAAAA/broker hologram remove <name>"));
        sender.sendMessage(plugin.getMessageManager().colorize("&#AAAAAA/broker hologram list"));
        sender.sendMessage(plugin.getMessageManager().colorize("&#AAAAAA/broker hologram reload"));
        sender.sendMessage(plugin.getMessageManager().colorize("&#888888Types: LEADERBOARD_TRADERS, LEADERBOARD_PROFIT, ASSET_PRICE, MARKET_OVERVIEW"));
        sender.sendMessage(plugin.getMessageManager().colorize("&#58A6FF&l━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            List<String> subs = new ArrayList<>(Arrays.asList("help", "balance", "market", "portfolio", "leaderboard", "history", "map"));
            if (sender.hasPermission("broker.admin")) {
                subs.addAll(Arrays.asList("reload", "admin", "ban", "unban", "lock", "unlock", "reset", "hologram", "addons"));
            }
            return subs.stream().filter(s -> s.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }

        if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (Arrays.asList("ban", "unban", "lock", "unlock", "reset").contains(sub) && sender.hasPermission("broker.admin")) {
                return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
            }
            if (sub.equals("hologram") || sub.equals("holo")) {
                return Arrays.asList("set", "remove", "list", "reload").stream()
                    .filter(s -> s.startsWith(args[1].toLowerCase())).collect(Collectors.toList());
            }
            if (sub.equals("map")) {
                return plugin.getTradingManager().getAllAssets().stream()
                    .map(a -> a.getId())
                    .filter(id -> id.startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
            }
        }

        if (args.length == 3 && (args[0].equalsIgnoreCase("hologram") || args[0].equalsIgnoreCase("holo"))) {
            String holoCMD = args[1].toLowerCase();
            if (holoCMD.equals("set") || holoCMD.equals("create")) {
                return completions;
            }
            if (holoCMD.equals("remove") || holoCMD.equals("delete")) {
                return plugin.getHologramManager().getHologramNames().stream()
                    .filter(n -> n.startsWith(args[2].toLowerCase()))
                    .collect(Collectors.toList());
            }
        }

        if (args.length == 4 && (args[0].equalsIgnoreCase("hologram") || args[0].equalsIgnoreCase("holo"))) {
            if (args[1].equalsIgnoreCase("set") || args[1].equalsIgnoreCase("create")) {
                return Arrays.asList("LEADERBOARD_TRADERS", "LEADERBOARD_PROFIT", "ASSET_PRICE", "MARKET_OVERVIEW").stream()
                    .filter(t -> t.startsWith(args[3].toUpperCase()))
                    .collect(Collectors.toList());
            }
        }

        if (args.length == 5 && (args[0].equalsIgnoreCase("hologram") || args[0].equalsIgnoreCase("holo"))) {
            if ((args[1].equalsIgnoreCase("set") || args[1].equalsIgnoreCase("create")) && args[3].equalsIgnoreCase("ASSET_PRICE")) {
                return plugin.getTradingManager().getAllAssets().stream()
                    .map(a -> a.getId())
                    .filter(id -> id.startsWith(args[4].toLowerCase()))
                    .collect(Collectors.toList());
            }
        }

        return completions;
    }
}