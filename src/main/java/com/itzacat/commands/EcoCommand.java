package com.itzacat.commands;

import com.itzacat.economy.EconomyManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class EcoCommand implements CommandExecutor {
    private EconomyManager economyManager;
    
    public EcoCommand(EconomyManager economyManager) {
        this.economyManager = economyManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("skieseconomy.eco")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use this command!");
            return true;
        }
        
        if (args.length < 3) {
            sendHelp(sender);
            return true;
        }
        
        String action = args[0].toLowerCase();
        OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
        
        double amount;
        try {
            amount = Double.parseDouble(args[2]);
        } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid amount!");
            return true;
        }
        
        if (amount < 0) {
            sender.sendMessage(ChatColor.RED + "Amount must be positive!");
            return true;
        }
        
        switch (action) {
            case "give":
            case "add":
                economyManager.deposit(target, amount);
                sender.sendMessage(ChatColor.GREEN + "Added " + ChatColor.GOLD + economyManager.format(amount) + 
                                  ChatColor.GREEN + " to " + ChatColor.YELLOW + target.getName() + 
                                  ChatColor.GREEN + "'s account");
                break;
                
            case "take":
            case "remove":
                if (!economyManager.has(target, amount)) {
                    sender.sendMessage(ChatColor.RED + target.getName() + " doesn't have enough money!");
                    return true;
                }
                economyManager.withdraw(target, amount);
                sender.sendMessage(ChatColor.GREEN + "Removed " + ChatColor.GOLD + economyManager.format(amount) + 
                                  ChatColor.GREEN + " from " + ChatColor.YELLOW + target.getName() + 
                                  ChatColor.GREEN + "'s account");
                break;
                
            case "set":
                economyManager.setBalance(target, amount);
                sender.sendMessage(ChatColor.GREEN + "Set " + ChatColor.YELLOW + target.getName() + 
                                  ChatColor.GREEN + "'s balance to " + ChatColor.GOLD + economyManager.format(amount));
                break;
                
            default:
                sendHelp(sender);
                return true;
        }
        
        return true;
    }
    
    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.GOLD + "=== Economy Admin Commands ===");
        sender.sendMessage(ChatColor.YELLOW + "/eco give <player> <amount>" + ChatColor.WHITE + " - Give money");
        sender.sendMessage(ChatColor.YELLOW + "/eco take <player> <amount>" + ChatColor.WHITE + " - Take money");
        sender.sendMessage(ChatColor.YELLOW + "/eco set <player> <amount>" + ChatColor.WHITE + " - Set balance");
    }
}
