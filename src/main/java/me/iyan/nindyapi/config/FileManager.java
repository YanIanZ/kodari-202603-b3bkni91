package me.iyan.nindyapi.config;

import lombok.Getter;
import me.iyan.Broker;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

@Getter
public class FileManager {
    
    private final Broker plugin;
    private final Map<String, FileConfiguration> configs;
    private final Map<String, File> files;
    
    public FileManager(Broker plugin) {
        this.plugin = plugin;
        this.configs = new HashMap<>();
        this.files = new HashMap<>();
    }
    
    public void loadFiles() {
        loadFile("setting.yml");
        loadFile("assets.yml");
        loadFile("messages.yml");
        loadFile("holograms.yml");
        loadFile("guis/mainmenu.yml");
        loadFile("guis/trading.yml");
        loadFile("guis/portfolio.yml");
        loadFile("guis/market.yml");
        loadFile("guis/transactions.yml");
        loadFile("guis/leaderboard.yml");
        loadFile("guis/admin.yml");
    }
    
    public void loadFile(String fileName) {
        File file = new File(plugin.getDataFolder(), fileName);
        
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try (InputStream in = plugin.getResource(fileName)) {
                if (in != null) {
                    Files.copy(in, file.toPath());
                } else {
                    file.createNewFile();
                }
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create file: " + fileName);
                e.printStackTrace();
            }
        }
        
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        configs.put(fileName, config);
        files.put(fileName, file);
    }
    
    public FileConfiguration getConfig(String fileName) {
        return configs.get(fileName);
    }
    
    public void saveConfig(String fileName) {
        FileConfiguration config = configs.get(fileName);
        File file = files.get(fileName);
        
        if (config != null && file != null) {
            try {
                config.save(file);
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to save file: " + fileName);
                e.printStackTrace();
            }
        }
    }
    
    public void reloadConfig(String fileName) {
        File file = files.get(fileName);
        if (file != null) {
            FileConfiguration config = YamlConfiguration.loadConfiguration(file);
            configs.put(fileName, config);
        }
    }
    
    public void reloadAll() {
        configs.keySet().forEach(this::reloadConfig);
    }
}