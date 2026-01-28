package com.itzacat.commands;

import com.itzacat.economy.EconomyManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PayCommand implements CommandExecutor {
    private EconomyManager economyManager;
    
    public PayCommand(EconomyManager economyManager) {
        this.economyManager = economyManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Only players can use this command!");
            return true;
        }
        
        if (args.length != 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /pay <player> <amount>");
            return true;
        }
        
        Player player = (Player) sender;
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        
        if (player.getUniqueId().equals(target.getUniqueId())) {
            sender.sendMessage(ChatColor.RED + "You cannot pay yourself!");
            return true;
        }
        
        double amount;
        try {
            amount = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid amount!");
            return true;
        }
        
        if (amount <= 0) {
            sender.sendMessage(ChatColor.RED + "Amount must be positive!");
            return true;
        }
        
        if (!economyManager.has(player, amount)) {
            sender.sendMessage(ChatColor.RED + "You don't have enough money!");
            return true;
        }
        
        economyManager.withdraw(player, amount);
        economyManager.deposit(target, amount);
        
        sender.sendMessage(ChatColor.GREEN + "You paid " + ChatColor.GOLD + economyManager.format(amount) + 
                          ChatColor.GREEN + " to " + ChatColor.YELLOW + target.getName());
        
        if (target.isOnline()) {
            target.getPlayer().sendMessage(ChatColor.GREEN + "You received " + ChatColor.GOLD + 
                                          economyManager.format(amount) + ChatColor.GREEN + " from " + 
                                          ChatColor.YELLOW + player.getName());
        }
        
        return true;
    }
}
