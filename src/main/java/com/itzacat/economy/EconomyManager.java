package com.itzacat.economy;

import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EconomyManager {
    private Map<UUID, Double> balances = new HashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;
    private double startingBalance;
    
    public EconomyManager(File dataFolder, double startingBalance) {
        this.startingBalance = startingBalance;
        this.dataFile = new File(dataFolder, "balances.yml");
        
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        this.dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        loadBalances();
    }
    
    private void loadBalances() {
        if (dataConfig.contains("balances")) {
            for (String uuidString : dataConfig.getConfigurationSection("balances").getKeys(false)) {
                UUID uuid = UUID.fromString(uuidString);
                double balance = dataConfig.getDouble("balances." + uuidString);
                balances.put(uuid, balance);
            }
        }
    }
    
    public void saveBalances() {
        for (Map.Entry<UUID, Double> entry : balances.entrySet()) {
            dataConfig.set("balances." + entry.getKey().toString(), entry.getValue());
        }
        
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public double getBalance(OfflinePlayer player) {
        return balances.getOrDefault(player.getUniqueId(), startingBalance);
    }
    
    public boolean hasAccount(OfflinePlayer player) {
        return balances.containsKey(player.getUniqueId());
    }
    
    public boolean createAccount(OfflinePlayer player) {
        if (hasAccount(player)) {
            return false;
        }
        balances.put(player.getUniqueId(), startingBalance);
        saveBalances();
        return true;
    }
    
    public boolean has(OfflinePlayer player, double amount) {
        return getBalance(player) >= amount;
    }
    
    public boolean deposit(OfflinePlayer player, double amount) {
        if (amount < 0) {
            return false;
        }
        
        if (!hasAccount(player)) {
            createAccount(player);
        }
        
        double newBalance = getBalance(player) + amount;
        balances.put(player.getUniqueId(), newBalance);
        saveBalances();
        return true;
    }
    
    public boolean withdraw(OfflinePlayer player, double amount) {
        if (amount < 0) {
            return false;
        }
        
        if (!hasAccount(player)) {
            createAccount(player);
        }
        
        if (!has(player, amount)) {
            return false;
        }
        
        double newBalance = getBalance(player) - amount;
        balances.put(player.getUniqueId(), newBalance);
        saveBalances();
        return true;
    }
    
    public boolean setBalance(OfflinePlayer player, double amount) {
        if (amount < 0) {
            return false;
        }
        
        if (!hasAccount(player)) {
            createAccount(player);
        }
        
        balances.put(player.getUniqueId(), amount);
        saveBalances();
        return true;
    }
    
    public String format(double amount) {
        return String.format("$%.2f", amount);
    }
}
